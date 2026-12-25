package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;

import dev.anomalyy.voyahlibui.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Discrete multi-span matrix container with real-time occupancy tracking,
 * ghost drop preview, automatic reflow, and spring rollback animations.
 */
public class VoyahMatrixLayout extends FrameLayout {

    public static class MatrixConfig {
        public final int cols;
        public final int rows;
        public final float[] colWidthsDp;
        public final float[] colGapsDp;
        public final float[] rowHeightsDp;
        public final float[] rowGapsDp;

        public MatrixConfig(int cols, int rows, float[] colWidthsDp, float[] colGapsDp,
                            float[] rowHeightsDp, float[] rowGapsDp) {
            if (cols <= 0 || rows <= 0) {
                throw new IllegalArgumentException("Matrix dimensions must be positive");
            }
            if (colWidthsDp.length != cols || colGapsDp.length != cols
                    || rowHeightsDp.length != rows || rowGapsDp.length != rows) {
                throw new IllegalArgumentException("Matrix dimension arrays must match cols/rows");
            }
            this.cols = cols;
            this.rows = rows;
            this.colWidthsDp = colWidthsDp.clone();
            this.colGapsDp = colGapsDp.clone();
            this.rowHeightsDp = rowHeightsDp.clone();
            this.rowGapsDp = rowGapsDp.clone();
        }

        public MatrixConfig(int cols, int rows, float[] colWidthsDp, float[] colGapsDp,
                            float rowHeightDp, float rowGapDp) {
            this(cols, rows, colWidthsDp, colGapsDp,
                    fillUniform(rows, rowHeightDp),
                    fillUniformLastZero(rows, rowGapDp));
        }

        private static float[] fillUniform(int count, float value) {
            float[] arr = new float[count];
            for (int i = 0; i < count; i++) arr[i] = value;
            return arr;
        }

        private static float[] fillUniformLastZero(int count, float value) {
            float[] arr = new float[count];
            for (int i = 0; i < count - 1; i++) arr[i] = value;
            if (count > 0) arr[count - 1] = 0f;
            return arr;
        }

        /** Uniform grid helper with equal cell dimensions and equal gaps. */
        public static MatrixConfig uniform(int cols, int rows, float cellWidthDp, float cellHeightDp, float gapDp) {
            return new MatrixConfig(
                    cols, rows,
                    fillUniform(cols, cellWidthDp),
                    fillUniformLastZero(cols, gapDp),
                    fillUniform(rows, cellHeightDp),
                    fillUniformLastZero(rows, gapDp)
            );
        }

        /** Canonical unified 5x4 curtain grid (248x120dp cells, 20dp uniform gaps = 1320x540dp). */
        public static MatrixConfig unified5x4() {
            return uniform(
                    VoyahOemTokens.COLS,
                    VoyahOemTokens.ROWS,
                    VoyahOemTokens.CELL_W_DP,
                    VoyahOemTokens.CELL_H_DP,
                    VoyahOemTokens.GAP_DP
            );
        }
    }

    /**
     * Generic item descriptor for widgets hosted inside {@link VoyahMatrixLayout}.
     */
    public static class MatrixItem {
        public final String id;
        public int col;
        public int row;
        public int colSpan;
        public int rowSpan;
        public int minColSpan;
        public int maxColSpan;
        public int minRowSpan;
        public int maxRowSpan;
        public boolean visible;
        public boolean pinned;

        public MatrixItem(String id, int col, int row, int colSpan, int rowSpan) {
            this(id, col, row, colSpan, rowSpan, 1, VoyahOemTokens.COLS, 1, VoyahOemTokens.ROWS, true, false);
        }

        public MatrixItem(String id, int col, int row, int colSpan, int rowSpan,
                          int minColSpan, int maxColSpan, int minRowSpan, int maxRowSpan,
                          boolean visible, boolean pinned) {
            this.id = id;
            this.col = col;
            this.row = row;
            this.colSpan = Math.max(1, colSpan);
            this.rowSpan = Math.max(1, rowSpan);
            this.minColSpan = Math.max(1, minColSpan);
            this.maxColSpan = Math.max(this.minColSpan, maxColSpan);
            this.minRowSpan = Math.max(1, minRowSpan);
            this.maxRowSpan = Math.max(this.minRowSpan, maxRowSpan);
            this.visible = visible;
            this.pinned = pinned;
        }
    }

    public static class PlacedItem {
        public final String id;
        public final View view;
        public final int col;
        public final int row;
        public final int colSpan;
        public final int rowSpan;
        public final boolean pinned;
        int animCol;
        int animRow;

        PlacedItem(String id, View view, int col, int row, int colSpan, int rowSpan, boolean pinned) {
            this.id = id;
            this.view = view;
            this.col = col;
            this.row = row;
            this.colSpan = colSpan;
            this.rowSpan = rowSpan;
            this.pinned = pinned;
            this.animCol = col;
            this.animRow = row;
        }
    }

    private static final long REFLOW_ANIM_MS = 220L;
    private static final long ROLLBACK_ANIM_MS = 280L;

    private MatrixConfig config;
    private int[][] gridOccupancy;
    private String[][] tileOccupancy;

    private int[] colWidthsPx;
    private int[] colGapsPx;
    private int[] colXPx;
    private int[] rowHeightsPx;
    private int[] rowGapsPx;
    private int[] rowYPx;
    private int totalGridWidthPx;
    private int totalGridHeightPx;

    private final List<PlacedItem> placedItems = new ArrayList<>();
    private final Map<String, PlacedItem> placedItemMap = new LinkedHashMap<>();

    private View ghostPreviewView;
    private boolean ghostShowing = false;
    private boolean ghostLastValid = true;
    private int ghostLastCol = -1;
    private int ghostLastRow = -1;
    private int ghostLastColSpan = -1;
    private int ghostLastRowSpan = -1;

    private String activeDraggedTileId = null;

    public VoyahMatrixLayout(Context context) {
        super(context);
        initMatrix(context);
    }

    public VoyahMatrixLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        initMatrix(context);
    }

    public VoyahMatrixLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initMatrix(context);
    }

    public VoyahMatrixLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initMatrix(context);
    }

    private void initMatrix(Context context) {
        setClipChildren(false);
        setClipToPadding(false);

        ghostPreviewView = new View(context);
        ghostPreviewView.setClickable(false);
        ghostPreviewView.setFocusable(false);
        ghostPreviewView.setVisibility(View.GONE);
        ghostPreviewView.setBackgroundResource(R.drawable.voyah_oem_ghost_valid);
        addView(ghostPreviewView, new LayoutParams(0, 0));

        setConfig(MatrixConfig.unified5x4());
    }

    private int dp2px(float dp) {
        return VoyahOemTokens.dp2px(getContext(), dp);
    }

    public void setConfig(MatrixConfig config) {
        if (config == null) return;
        this.config = config;
        this.gridOccupancy = new int[config.rows][config.cols];
        this.tileOccupancy = new String[config.rows][config.cols];
        recomputeMetrics();
        clearTiles();
        requestLayout();
    }

    public MatrixConfig getConfig() {
        return config;
    }

    private void recomputeMetrics() {
        colWidthsPx = new int[config.cols];
        colGapsPx = new int[config.cols];
        colXPx = new int[config.cols];
        int x = 0;
        for (int c = 0; c < config.cols; c++) {
            colXPx[c] = x;
            colWidthsPx[c] = dp2px(config.colWidthsDp[c]);
            colGapsPx[c] = dp2px(config.colGapsDp[c]);
            x += colWidthsPx[c] + colGapsPx[c];
        }
        totalGridWidthPx = (config.cols > 0)
                ? colXPx[config.cols - 1] + colWidthsPx[config.cols - 1]
                : 0;

        rowHeightsPx = new int[config.rows];
        rowGapsPx = new int[config.rows];
        rowYPx = new int[config.rows];
        int y = 0;
        for (int r = 0; r < config.rows; r++) {
            rowYPx[r] = y;
            rowHeightsPx[r] = dp2px(config.rowHeightsDp[r]);
            rowGapsPx[r] = dp2px(config.rowGapsDp[r]);
            y += rowHeightsPx[r] + rowGapsPx[r];
        }
        totalGridHeightPx = (config.rows > 0)
                ? rowYPx[config.rows - 1] + rowHeightsPx[config.rows - 1]
                : 0;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (config != null) {
            int desiredW = totalGridWidthPx + getPaddingLeft() + getPaddingRight();
            int desiredH = totalGridHeightPx + getPaddingTop() + getPaddingBottom();
            int w = resolveSize(desiredW, widthMeasureSpec);
            int h = resolveSize(desiredH, heightMeasureSpec);
            super.onMeasure(
                    MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY)
            );
        } else {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }

    public void clearTiles() {
        for (int i = getChildCount() - 1; i >= 0; i--) {
            View child = getChildAt(i);
            if (child != ghostPreviewView) {
                child.animate().cancel();
                removeViewAt(i);
            }
        }
        placedItems.clear();
        placedItemMap.clear();
        activeDraggedTileId = null;
        if (config != null) {
            for (int r = 0; r < config.rows; r++) {
                for (int c = 0; c < config.cols; c++) {
                    gridOccupancy[r][c] = 0;
                    tileOccupancy[r][c] = null;
                }
            }
        }
        hideGhostPreview();
    }

    public boolean isGhostView(View view) {
        return view == ghostPreviewView;
    }

    public PlacedItem getPlacedItem(String id) {
        return placedItemMap.get(id);
    }

    public List<PlacedItem> getPlacedItems() {
        return Collections.unmodifiableList(new ArrayList<>(placedItems));
    }

    public int[][] getGridOccupancyCopy() {
        int[][] copy = new int[config.rows][config.cols];
        for (int r = 0; r < config.rows; r++) {
            System.arraycopy(gridOccupancy[r], 0, copy[r], 0, config.cols);
        }
        return copy;
    }

    public String getTileOccupancyAt(int col, int row) {
        if (row < 0 || row >= config.rows || col < 0 || col >= config.cols) return null;
        return tileOccupancy[row][col];
    }

    public void setActiveDraggedTileId(String tileId) {
        this.activeDraggedTileId = tileId;
    }

    /**
     * Calculates exact pixel bounds for a (col, row, colSpan, rowSpan) slot,
     * including intermediate column and row gaps spanned across cells.
     */
    public Rect getCellRect(int col, int row, int colSpan, int rowSpan) {
        int safeCol = Math.max(0, Math.min(col, config.cols - 1));
        int safeRow = Math.max(0, Math.min(row, config.rows - 1));
        int safeColSpan = Math.max(1, colSpan);
        int safeRowSpan = Math.max(1, rowSpan);
        int endCol = Math.min(config.cols - 1, safeCol + safeColSpan - 1);
        int endRow = Math.min(config.rows - 1, safeRow + safeRowSpan - 1);

        int left = colXPx[safeCol] + getPaddingLeft();
        int top = rowYPx[safeRow] + getPaddingTop();
        int right = colXPx[endCol] + colWidthsPx[endCol] + getPaddingLeft();
        int bottom = rowYPx[endRow] + rowHeightsPx[endRow] + getPaddingTop();
        return new Rect(left, top, right, bottom);
    }

    public boolean addMatrixItem(View view, MatrixItem item) {
        if (view == null || item == null || !item.visible) return false;
        view.setTag(R.id.voyah_tag_matrix_item, item);
        return addTileView(view, item.id, item.col, item.row, item.colSpan, item.rowSpan, item.pinned);
    }

    public boolean addTileView(View view, String id, int col, int row, int colSpan, int rowSpan, boolean pinned) {
        if (!canPlace(col, row, colSpan, rowSpan, id)) {
            return false;
        }
        PlacedItem existing = placedItemMap.get(id);
        if (existing != null) {
            removeItemInternal(existing);
        }

        int occValue = pinned ? 2 : 1;
        for (int r = row; r < row + rowSpan; r++) {
            for (int c = col; c < col + colSpan; c++) {
                gridOccupancy[r][c] = occValue;
                tileOccupancy[r][c] = id;
            }
        }

        Rect rect = getCellRect(col, row, colSpan, rowSpan);
        LayoutParams lp = new LayoutParams(rect.width(), rect.height());
        lp.leftMargin = rect.left;
        lp.topMargin = rect.top;
        view.setTranslationX(0f);
        view.setTranslationY(0f);

        PlacedItem item = new PlacedItem(id, view, col, row, colSpan, rowSpan, pinned);
        placedItems.add(item);
        placedItemMap.put(id, item);

        int ghostIndex = indexOfChild(ghostPreviewView);
        if (ghostIndex >= 0) {
            addView(view, ghostIndex, lp);
        } else {
            addView(view, lp);
        }
        return true;
    }

    public boolean removeTile(String id) {
        PlacedItem existing = placedItemMap.get(id);
        if (existing == null) return false;
        removeItemInternal(existing);
        return true;
    }

    private void removeItemInternal(PlacedItem item) {
        for (int r = item.row; r < item.row + item.rowSpan; r++) {
            for (int c = item.col; c < item.col + item.colSpan; c++) {
                if (r >= 0 && r < config.rows && c >= 0 && c < config.cols) {
                    if (item.id.equals(tileOccupancy[r][c])) {
                        gridOccupancy[r][c] = 0;
                        tileOccupancy[r][c] = null;
                    }
                }
            }
        }
        placedItems.remove(item);
        placedItemMap.remove(item.id);
        removeView(item.view);
    }

    public boolean canPlace(int col, int row, int colSpan, int rowSpan, String ignoreTileId) {
        if (config == null) return false;
        if (col < 0 || row < 0 || colSpan < 1 || rowSpan < 1) return false;
        if (col + colSpan > config.cols || row + rowSpan > config.rows) return false;

        for (int r = row; r < row + rowSpan; r++) {
            for (int c = col; c < col + colSpan; c++) {
                if (gridOccupancy[r][c] > 0) {
                    String occupant = tileOccupancy[r][c];
                    if (ignoreTileId == null || !ignoreTileId.equals(occupant)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public int[] findFirstFreeSlot(int colSpan, int rowSpan) {
        if (config == null || colSpan < 1 || rowSpan < 1
                || colSpan > config.cols || rowSpan > config.rows) {
            return null;
        }
        for (int r = 0; r <= config.rows - rowSpan; r++) {
            for (int c = 0; c <= config.cols - colSpan; c++) {
                if (canPlace(c, r, colSpan, rowSpan, null)) {
                    return new int[]{c, r};
                }
            }
        }
        return null;
    }

    /**
     * Maps local pixel coordinates (x, y) to the closest discrete anchor (col, row)
     * for a tile of size (colSpan, rowSpan). May return an out-of-bounds cell when
     * the pointer is near the trailing edges or outside the grid so invalid drop
     * feedback can be rendered accurately.
     */
    public int[] pointToCell(float x, float y, int colSpan, int rowSpan) {
        float localX = x - getPaddingLeft();
        float localY = y - getPaddingTop();
        int safeColSpan = Math.max(1, colSpan);
        int safeRowSpan = Math.max(1, rowSpan);

        int col;
        if (localX < 0f) {
            col = -1;
        } else if (localX > totalGridWidthPx) {
            col = config.cols;
        } else {
            col = 0;
            float bestDist = Float.MAX_VALUE;
            int maxAnchorCol = Math.max(0, config.cols - safeColSpan);
            for (int c = 0; c <= maxAnchorCol; c++) {
                int endCol = Math.min(config.cols - 1, c + safeColSpan - 1);
                float spanCenter = (colXPx[c] + colXPx[endCol] + colWidthsPx[endCol]) * 0.5f;
                float dist = Math.abs(localX - spanCenter);
                if (dist < bestDist) {
                    bestDist = dist;
                    col = c;
                }
            }
        }

        int row;
        if (localY < 0f) {
            row = -1;
        } else if (localY > totalGridHeightPx) {
            row = config.rows;
        } else {
            row = 0;
            float bestDist = Float.MAX_VALUE;
            int maxAnchorRow = Math.max(0, config.rows - safeRowSpan);
            for (int r = 0; r <= maxAnchorRow; r++) {
                int endRow = Math.min(config.rows - 1, r + safeRowSpan - 1);
                float spanCenter = (rowYPx[r] + rowYPx[endRow] + rowHeightsPx[endRow]) * 0.5f;
                float dist = Math.abs(localY - spanCenter);
                if (dist < bestDist) {
                    bestDist = dist;
                    row = r;
                }
            }
        }

        return new int[]{col, row};
    }

    // =========================================================================
    // Ghost Preview
    // =========================================================================

    public void showGhostPreview(int col, int row, int colSpan, int rowSpan, boolean isValid) {
        int safeColSpan = Math.max(1, Math.min(colSpan, config.cols));
        int safeRowSpan = Math.max(1, Math.min(rowSpan, config.rows));
        int drawCol = Math.max(0, Math.min(col, config.cols - safeColSpan));
        int drawRow = Math.max(0, Math.min(row, config.rows - safeRowSpan));

        if (ghostShowing
                && ghostLastCol == drawCol
                && ghostLastRow == drawRow
                && ghostLastColSpan == safeColSpan
                && ghostLastRowSpan == safeRowSpan
                && ghostLastValid == isValid) {
            return;
        }

        ghostLastCol = drawCol;
        ghostLastRow = drawRow;
        ghostLastColSpan = safeColSpan;
        ghostLastRowSpan = safeRowSpan;
        ghostLastValid = isValid;

        Rect rect = getCellRect(drawCol, drawRow, safeColSpan, safeRowSpan);
        LayoutParams lp = (LayoutParams) ghostPreviewView.getLayoutParams();
        if (lp == null) {
            lp = new LayoutParams(rect.width(), rect.height());
        } else {
            lp.width = rect.width();
            lp.height = rect.height();
        }
        lp.leftMargin = rect.left;
        lp.topMargin = rect.top;
        ghostPreviewView.setLayoutParams(lp);
        ghostPreviewView.setBackgroundResource(
                isValid ? R.drawable.voyah_oem_ghost_valid : R.drawable.voyah_oem_ghost_invalid
        );
        ghostPreviewView.bringToFront();

        if (!ghostShowing) {
            ghostShowing = true;
            ghostPreviewView.animate().cancel();
            ghostPreviewView.setAlpha(0f);
            ghostPreviewView.setVisibility(View.VISIBLE);
            ghostPreviewView.animate().alpha(1f).setDuration(110L).start();
        } else {
            ghostPreviewView.setVisibility(View.VISIBLE);
        }
    }

    public void hideGhostPreview() {
        ghostShowing = false;
        ghostLastCol = -1;
        ghostLastRow = -1;
        ghostLastColSpan = -1;
        ghostLastRowSpan = -1;
        if (ghostPreviewView != null) {
            ghostPreviewView.animate().cancel();
            ghostPreviewView.setVisibility(View.GONE);
        }
    }

    // =========================================================================
    // Automatic Reflow & Animations
    // =========================================================================

    /**
     * Computes new (col, row) positions for any non-pinned tiles displaced by placing
     * a tile of size (colSpan, rowSpan) at (targetCol, targetRow).
     *
     * @return Map of tileId -> int[]{newCol, newRow} for moved tiles (empty if no displacement
     *         needed), or null if placement is invalid (out of bounds, overlaps pinned item, or
     *         insufficient free space).
     */
    public Map<String, int[]> computeReflow(String draggedTileId, int targetCol, int targetRow,
                                            int colSpan, int rowSpan) {
        if (config == null || colSpan < 1 || rowSpan < 1) return null;
        if (targetCol < 0 || targetRow < 0
                || targetCol + colSpan > config.cols
                || targetRow + rowSpan > config.rows) {
            return null;
        }

        for (PlacedItem item : placedItems) {
            if (item.pinned && rectsOverlap(targetCol, targetRow, colSpan, rowSpan,
                    item.col, item.row, item.colSpan, item.rowSpan)) {
                return null;
            }
        }

        PlacedItem draggedItem = (draggedTileId != null) ? placedItemMap.get(draggedTileId) : null;
        if (draggedItem != null && draggedItem.pinned) {
            return null;
        }

        List<PlacedItem> otherItems = new ArrayList<>();
        List<PlacedItem> displaced = new ArrayList<>();
        boolean allNonPinnedAre1x1 = (colSpan == 1 && rowSpan == 1);

        for (PlacedItem item : placedItems) {
            if (item.pinned) continue;
            if (draggedTileId != null && draggedTileId.equals(item.id)) continue;
            if (item.colSpan != 1 || item.rowSpan != 1) {
                allNonPinnedAre1x1 = false;
            }
            otherItems.add(item);
            if (rectsOverlap(targetCol, targetRow, colSpan, rowSpan,
                    item.col, item.row, item.colSpan, item.rowSpan)) {
                displaced.add(item);
            }
        }

        if (displaced.isEmpty()) {
            return new HashMap<>();
        }

        if (allNonPinnedAre1x1) {
            Map<String, int[]> cascadeResult = try1x1CascadeReflow(
                    draggedItem, targetCol, targetRow, otherItems);
            if (cascadeResult != null) {
                return cascadeResult;
            }
        }

        boolean[][] tempOccupied = new boolean[config.rows][config.cols];
        markPinnedAndTarget(tempOccupied, targetCol, targetRow, colSpan, rowSpan);

        for (PlacedItem item : otherItems) {
            if (!displaced.contains(item)) {
                markOccupied(tempOccupied, item.col, item.row, item.colSpan, item.rowSpan);
            }
        }

        Collections.sort(displaced, (a, b) -> {
            int areaCmp = Integer.compare(b.colSpan * b.rowSpan, a.colSpan * a.rowSpan);
            if (areaCmp != 0) return areaCmp;
            int rowCmp = Integer.compare(a.row, b.row);
            if (rowCmp != 0) return rowCmp;
            return Integer.compare(a.col, b.col);
        });

        Map<String, int[]> result = new LinkedHashMap<>();
        boolean allPlaced = true;
        for (PlacedItem item : displaced) {
            int[] free = findNearestFreeSlot(tempOccupied, item.col, item.row, item.colSpan, item.rowSpan);
            if (free == null) {
                allPlaced = false;
                break;
            }
            markOccupied(tempOccupied, free[0], free[1], item.colSpan, item.rowSpan);
            if (free[0] != item.col || free[1] != item.row) {
                result.put(item.id, free);
            }
        }
        if (allPlaced) {
            return result;
        }

        boolean[][] repackGrid = new boolean[config.rows][config.cols];
        markPinnedAndTarget(repackGrid, targetCol, targetRow, colSpan, rowSpan);

        List<PlacedItem> allToPack = new ArrayList<>(otherItems);
        Collections.sort(allToPack, (a, b) -> {
            int areaCmp = Integer.compare(b.colSpan * b.rowSpan, a.colSpan * a.rowSpan);
            if (areaCmp != 0) return areaCmp;
            int rowCmp = Integer.compare(a.row, b.row);
            if (rowCmp != 0) return rowCmp;
            return Integer.compare(a.col, b.col);
        });

        Map<String, int[]> repackResult = new LinkedHashMap<>();
        for (PlacedItem item : allToPack) {
            int[] free = findNearestFreeSlot(repackGrid, item.col, item.row, item.colSpan, item.rowSpan);
            if (free == null) {
                return null;
            }
            markOccupied(repackGrid, free[0], free[1], item.colSpan, item.rowSpan);
            if (free[0] != item.col || free[1] != item.row) {
                repackResult.put(item.id, free);
            }
        }
        return repackResult;
    }

    private Map<String, int[]> try1x1CascadeReflow(PlacedItem draggedItem, int targetCol, int targetRow,
                                                   List<PlacedItem> otherItems) {
        List<int[]> cells = new ArrayList<>();
        int targetIdx = -1;
        int origIdx = -1;

        for (int r = 0; r < config.rows; r++) {
            for (int c = 0; c < config.cols; c++) {
                if (isPinnedAt(c, r)) continue;
                int idx = cells.size();
                cells.add(new int[]{c, r});
                if (c == targetCol && r == targetRow) targetIdx = idx;
                if (draggedItem != null && c == draggedItem.col && r == draggedItem.row) origIdx = idx;
            }
        }
        if (targetIdx == -1) return null;

        PlacedItem[] slots = new PlacedItem[cells.size()];
        for (PlacedItem item : otherItems) {
            for (int i = 0; i < cells.size(); i++) {
                int[] cell = cells.get(i);
                if (cell[0] == item.col && cell[1] == item.row) {
                    slots[i] = item;
                    break;
                }
            }
        }

        if (slots[targetIdx] == null) {
            return new HashMap<>();
        }

        Map<String, int[]> result = new LinkedHashMap<>();
        if (origIdx != -1) {
            int step = (origIdx < targetIdx) ? -1 : 1;
            int freeIdx = -1;
            for (int i = targetIdx; (step < 0 ? i >= origIdx : i <= origIdx); i += step) {
                if (slots[i] == null) {
                    freeIdx = i;
                    break;
                }
            }
            if (freeIdx == -1) {
                return null;
            }
            for (int i = targetIdx; i != freeIdx; i += step) {
                PlacedItem item = slots[i];
                if (item != null) {
                    int[] destCell = cells.get(i + step);
                    result.put(item.id, new int[]{destCell[0], destCell[1]});
                }
            }
            return result;
        } else {
            int forwardFree = -1;
            for (int i = targetIdx + 1; i < slots.length; i++) {
                if (slots[i] == null) {
                    forwardFree = i;
                    break;
                }
            }
            int backwardFree = -1;
            for (int i = targetIdx - 1; i >= 0; i--) {
                if (slots[i] == null) {
                    backwardFree = i;
                    break;
                }
            }
            if (forwardFree == -1 && backwardFree == -1) {
                return null;
            }
            int chosenFree;
            int step;
            if (forwardFree != -1 && backwardFree != -1) {
                int fDist = forwardFree - targetIdx;
                int bDist = targetIdx - backwardFree;
                if (fDist <= bDist) {
                    chosenFree = forwardFree;
                    step = 1;
                } else {
                    chosenFree = backwardFree;
                    step = -1;
                }
            } else if (forwardFree != -1) {
                chosenFree = forwardFree;
                step = 1;
            } else {
                chosenFree = backwardFree;
                step = -1;
            }

            for (int i = targetIdx; i != chosenFree; i += step) {
                PlacedItem item = slots[i];
                if (item != null) {
                    int[] destCell = cells.get(i + step);
                    result.put(item.id, new int[]{destCell[0], destCell[1]});
                }
            }
            return result;
        }
    }

    private boolean isPinnedAt(int col, int row) {
        for (PlacedItem item : placedItems) {
            if (item.pinned
                    && col >= item.col && col < item.col + item.colSpan
                    && row >= item.row && row < item.row + item.rowSpan) {
                return true;
            }
        }
        return false;
    }

    private void markPinnedAndTarget(boolean[][] grid, int targetCol, int targetRow, int colSpan, int rowSpan) {
        for (PlacedItem item : placedItems) {
            if (item.pinned) {
                markOccupied(grid, item.col, item.row, item.colSpan, item.rowSpan);
            }
        }
        markOccupied(grid, targetCol, targetRow, colSpan, rowSpan);
    }

    private void markOccupied(boolean[][] grid, int col, int row, int colSpan, int rowSpan) {
        for (int r = row; r < row + rowSpan; r++) {
            for (int c = col; c < col + colSpan; c++) {
                if (r >= 0 && r < config.rows && c >= 0 && c < config.cols) {
                    grid[r][c] = true;
                }
            }
        }
    }

    private int[] findNearestFreeSlot(boolean[][] grid, int originCol, int originRow,
                                      int colSpan, int rowSpan) {
        int bestCol = -1;
        int bestRow = -1;
        int bestManhattan = Integer.MAX_VALUE;
        int bestSqDist = Integer.MAX_VALUE;

        for (int r = 0; r <= config.rows - rowSpan; r++) {
            for (int c = 0; c <= config.cols - colSpan; c++) {
                if (!canFitInBoolGrid(grid, c, r, colSpan, rowSpan)) continue;
                int dc = c - originCol;
                int dr = r - originRow;
                int manhattan = Math.abs(dc) + Math.abs(dr);
                int sqDist = dc * dc + dr * dr;
                if (manhattan < bestManhattan
                        || (manhattan == bestManhattan && sqDist < bestSqDist)
                        || (manhattan == bestManhattan && sqDist == bestSqDist
                            && (r < bestRow || (r == bestRow && c < bestCol)))) {
                    bestManhattan = manhattan;
                    bestSqDist = sqDist;
                    bestCol = c;
                    bestRow = r;
                }
            }
        }
        return (bestCol >= 0) ? new int[]{bestCol, bestRow} : null;
    }

    private boolean canFitInBoolGrid(boolean[][] grid, int col, int row, int colSpan, int rowSpan) {
        if (col < 0 || row < 0 || col + colSpan > config.cols || row + rowSpan > config.rows) {
            return false;
        }
        for (int r = row; r < row + rowSpan; r++) {
            for (int c = col; c < col + colSpan; c++) {
                if (grid[r][c]) return false;
            }
        }
        return true;
    }

    private static boolean rectsOverlap(int c1, int r1, int cs1, int rs1,
                                        int c2, int r2, int cs2, int rs2) {
        return c1 < c2 + cs2 && c1 + cs1 > c2
                && r1 < r2 + rs2 && r1 + rs1 > r2;
    }

    public void animateReflow(Map<String, int[]> reflowedPositions) {
        for (PlacedItem item : placedItems) {
            if (item.pinned) continue;
            if (activeDraggedTileId != null && activeDraggedTileId.equals(item.id)) continue;

            int destCol = item.col;
            int destRow = item.row;
            if (reflowedPositions != null && reflowedPositions.containsKey(item.id)) {
                int[] dest = reflowedPositions.get(item.id);
                if (dest != null && dest.length >= 2) {
                    destCol = dest[0];
                    destRow = dest[1];
                }
            }

            if (destCol == item.animCol && destRow == item.animRow) {
                continue;
            }
            item.animCol = destCol;
            item.animRow = destRow;

            Rect origRect = getCellRect(item.col, item.row, item.colSpan, item.rowSpan);
            Rect destRect = getCellRect(destCol, destRow, item.colSpan, item.rowSpan);
            float dx = destRect.left - origRect.left;
            float dy = destRect.top - origRect.top;

            item.view.animate()
                    .translationX(dx)
                    .translationY(dy)
                    .setDuration(REFLOW_ANIM_MS)
                    .setInterpolator(new DecelerateInterpolator(1.5f))
                    .start();
        }
    }

    public void rollbackWithSpring() {
        rollbackWithSpring(null);
    }

    public void rollbackWithSpring(View draggedView) {
        hideGhostPreview();
        activeDraggedTileId = null;

        for (PlacedItem item : placedItems) {
            item.animCol = item.col;
            item.animRow = item.row;
            if (item.view.getTranslationX() != 0f
                    || item.view.getTranslationY() != 0f
                    || item.view.getAlpha() < 1f
                    || item.view == draggedView) {
                item.view.animate()
                        .translationX(0f)
                        .translationY(0f)
                        .alpha(1f)
                        .setDuration(ROLLBACK_ANIM_MS)
                        .setInterpolator(new OvershootInterpolator(0.9f))
                        .start();
            }
        }

        if (draggedView != null && draggedView.getParent() != this) {
            draggedView.animate()
                    .translationX(0f)
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(ROLLBACK_ANIM_MS)
                    .setInterpolator(new OvershootInterpolator(0.9f))
                    .start();
        }
    }

    public void resetDisplacementsImmediate() {
        hideGhostPreview();
        activeDraggedTileId = null;
        for (PlacedItem item : placedItems) {
            item.animCol = item.col;
            item.animRow = item.row;
            item.view.animate().cancel();
            item.view.setTranslationX(0f);
            item.view.setTranslationY(0f);
            item.view.setAlpha(1f);
        }
    }

    public void cancelActiveAnimations() {
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).animate().cancel();
        }
        if (ghostPreviewView != null) {
            ghostPreviewView.animate().cancel();
        }
        for (PlacedItem item : placedItems) {
            item.view.animate().cancel();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelActiveAnimations();
        super.onDetachedFromWindow();
    }
}
