package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Horizontal proportional OEM stacked bar chart with clipped rounded outer ends
 * (zero stroke) and a multi-column legend below matching the VOYAH energy stats screen.
 */
public class VoyahOemStackedBarView extends LinearLayout {

    private static final float DEFAULT_BAR_HEIGHT_DP = 16f;
    private static final int DEFAULT_LEGEND_COLUMNS = 2;

    public static final class Segment {
        public final String label;
        public final String valueText;
        public final float value;
        public final int color;

        public Segment(String label, String valueText, float value, int color) {
            this.label = (label != null) ? label : "";
            this.valueText = (valueText != null) ? valueText : "";
            this.value = Math.max(0f, value);
            this.color = color;
        }
    }

    private final List<Segment> segments = new ArrayList<>();
    private BarCanvasView barView;
    private LinearLayout legendContainer;
    private float barHeightDp = DEFAULT_BAR_HEIGHT_DP;
    private int legendColumns = DEFAULT_LEGEND_COLUMNS;

    public VoyahOemStackedBarView(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemStackedBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemStackedBarView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOemStackedBarView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        setOrientation(VERTICAL);

        barView = new BarCanvasView(context);
        int barH = VoyahOemTokens.dp2px(context, barHeightDp);
        addView(barView, new LayoutParams(LayoutParams.MATCH_PARENT, barH));

        legendContainer = new LinearLayout(context);
        legendContainer.setOrientation(VERTICAL);
        LayoutParams llp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        llp.topMargin = VoyahOemTokens.dp2px(context, 18f);
        addView(legendContainer, llp);
    }

    public void setSegments(List<Segment> newSegments) {
        segments.clear();
        if (newSegments != null) {
            for (Segment segment : newSegments) {
                if (segment != null) {
                    segments.add(segment);
                }
            }
        }
        barView.invalidate();
        rebuildLegend();
    }

    public void setBarHeightDp(float heightDp) {
        float clamped = Math.max(2f, heightDp);
        if (Float.compare(this.barHeightDp, clamped) == 0) {
            return;
        }
        this.barHeightDp = clamped;
        LayoutParams lp = (LayoutParams) barView.getLayoutParams();
        if (lp != null) {
            lp.height = VoyahOemTokens.dp2px(getContext(), clamped);
            barView.setLayoutParams(lp);
        }
        barView.invalidate();
    }

    public void setLegendColumns(int columns) {
        int clamped = Math.max(1, columns);
        if (this.legendColumns == clamped) {
            return;
        }
        this.legendColumns = clamped;
        rebuildLegend();
    }

    private void rebuildLegend() {
        legendContainer.removeAllViews();
        if (segments.isEmpty()) {
            legendContainer.setVisibility(GONE);
            return;
        }
        legendContainer.setVisibility(VISIBLE);

        Context context = getContext();
        int swatchSize = VoyahOemTokens.dp2px(context, 12f);
        int swatchRadius = VoyahOemTokens.dp2px(context, 3f);
        int swatchEndMargin = VoyahOemTokens.dp2px(context, 10f);
        int itemEndPadding = VoyahOemTokens.dp2px(context, 12f);
        int rowBottomMargin = VoyahOemTokens.dp2px(context, 10f);

        int count = segments.size();
        int rows = (count + legendColumns - 1) / legendColumns;

        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);

            for (int c = 0; c < legendColumns; c++) {
                int idx = r * legendColumns + c;
                if (idx >= count) {
                    row.addView(new View(context), new LayoutParams(0, 0, 1f));
                    continue;
                }

                Segment segment = segments.get(idx);
                LinearLayout item = new LinearLayout(context);
                item.setOrientation(HORIZONTAL);
                item.setGravity(Gravity.CENTER_VERTICAL);
                if (c < legendColumns - 1) {
                    item.setPadding(0, 0, itemEndPadding, 0);
                }

                View swatch = new View(context);
                GradientDrawable swatchBg = new GradientDrawable();
                swatchBg.setShape(GradientDrawable.RECTANGLE);
                swatchBg.setColor(segment.color);
                swatchBg.setCornerRadius(swatchRadius);
                swatch.setBackground(swatchBg);
                LayoutParams slp = new LayoutParams(swatchSize, swatchSize);
                slp.setMarginEnd(swatchEndMargin);
                item.addView(swatch, slp);

                TextView textView = new TextView(context);
                textView.setText(formatLegendText(segment));
                textView.setTextColor(VoyahOemTokens.COLOR_TEXT_BODY);
                textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VoyahOemTokens.TEXT_SIZE_SUBTITLE_SP);
                textView.setTypeface(VoyahOemTokens.regularTypeface());
                textView.setIncludeFontPadding(false);
                textView.setMaxLines(1);
                textView.setEllipsize(TextUtils.TruncateAt.END);
                item.addView(textView, new LayoutParams(
                        LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

                row.addView(item, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            }

            LayoutParams rlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            if (r < rows - 1) {
                rlp.bottomMargin = rowBottomMargin;
            }
            legendContainer.addView(row, rlp);
        }
    }

    private static String formatLegendText(Segment segment) {
        if (segment.label.isEmpty()) {
            return segment.valueText;
        }
        if (segment.valueText.isEmpty()) {
            return segment.label;
        }
        return segment.label + ": " + segment.valueText;
    }

    private final class BarCanvasView extends View {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clipPath = new Path();
        private final RectF barRect = new RectF();

        BarCanvasView(Context context) {
            super(context);
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }

            float radius = height / 2f;
            barRect.set(0f, 0f, width, height);
            clipPath.reset();
            clipPath.addRoundRect(barRect, radius, radius, Path.Direction.CW);

            int save = canvas.save();
            canvas.clipPath(clipPath);

            // Empty / fallback track fill
            paint.setColor(VoyahOemTokens.COLOR_TILE_BG);
            canvas.drawRect(barRect, paint);

            float total = 0f;
            int lastPositiveIndex = -1;
            for (int i = 0; i < segments.size(); i++) {
                float v = segments.get(i).value;
                if (v > 0f) {
                    total += v;
                    lastPositiveIndex = i;
                }
            }

            if (total > 0f) {
                float x = 0f;
                for (int i = 0; i < segments.size(); i++) {
                    Segment segment = segments.get(i);
                    if (segment.value <= 0f) {
                        continue;
                    }
                    float right = (i == lastPositiveIndex)
                            ? width
                            : x + (segment.value / total) * width;
                    paint.setColor(segment.color);
                    canvas.drawRect(x, 0f, right, height, paint);
                    x = right;
                }
            }

            canvas.restoreToCount(save);
        }
    }
}
