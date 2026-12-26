package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.SoundEffectConstants;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Dual-mode left vertical navigation rail matching the VOYAH OEM full-screen settings UI.
 * Supports {@link #STYLE_SIDEBAR} (default, 1:1 com.voyah.car horizontal icon + label with
 * left-rounded 6dp active pill flush against a 1dp hairline right divider) and
 * {@link #STYLE_COMPACT_RAIL} (narrow vertical icon-over-label rail for compact windows).
 * Root background is transparent so it sits directly on #000000.
 */
public class VoyahOemNavRail extends LinearLayout {

    public static final int STYLE_SIDEBAR = 0;
    public static final int STYLE_COMPACT_RAIL = 1;

    public static final class NavItem {
        public final int id;
        public final int iconRes;
        public final String label;

        public NavItem(int id, int iconRes, String label) {
            this.id = id;
            this.iconRes = iconRes;
            this.label = (label != null) ? label : "";
        }
    }

    public interface OnItemSelectedListener {
        void onItemSelected(int index, NavItem item);
    }

    private static final int COLOR_ACTIVE_BG = 0x14FFFFFF;
    private static final int COLOR_ACTIVE_TINT = VoyahOemTokens.COLOR_NAV_ACTIVE;
    private static final int COLOR_INACTIVE_TINT = VoyahOemTokens.COLOR_NAV_INACTIVE;
    private static final int COLOR_DIVIDER = VoyahOemTokens.COLOR_DIVIDER_HAIRLINE;

    private final List<NavItem> items = new ArrayList<>();
    private final List<ItemHolder> holders = new ArrayList<>();

    private Paint dividerPaint;
    private int dividerWidthPx;
    private Typeface activeTypeface;
    private Typeface inactiveTypeface;

    private int style = STYLE_SIDEBAR;
    private boolean showRightDivider = true;
    private boolean hasExplicitRightDivider = false;
    private int selectedIndex = -1;
    private OnItemSelectedListener selectedListener;

    private static final class ItemHolder {
        final LinearLayout container;
        final ImageView iconView;
        final TextView labelView;

        ItemHolder(LinearLayout container, ImageView iconView, TextView labelView) {
            this.container = container;
            this.iconView = iconView;
            this.labelView = labelView;
        }
    }

    public VoyahOemNavRail(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemNavRail(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemNavRail(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(VERTICAL);
        setGravity(Gravity.TOP | Gravity.START);
        setBackgroundColor(Color.TRANSPARENT);
        setWillNotDraw(false);

        activeTypeface = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        inactiveTypeface = VoyahOemTokens.regularTypeface();

        dividerWidthPx = Math.max(1, VoyahOemTokens.dp2px(context, 1f));
        dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dividerPaint.setColor(COLOR_DIVIDER);
        dividerPaint.setStyle(Paint.Style.FILL);
    }

    public void setStyle(int style) {
        if (style != STYLE_SIDEBAR && style != STYLE_COMPACT_RAIL) {
            return;
        }
        if (this.style == style) {
            return;
        }
        this.style = style;
        if (!hasExplicitRightDivider) {
            this.showRightDivider = (style == STYLE_SIDEBAR);
        }
        rebuildItemsPreservingState();
        invalidate();
    }

    public int getStyle() {
        return style;
    }

    public void setShowRightDivider(boolean show) {
        this.hasExplicitRightDivider = true;
        if (this.showRightDivider != show) {
            this.showRightDivider = show;
            invalidate();
        }
    }

    private void rebuildItemsPreservingState() {
        List<NavItem> savedItems = new ArrayList<>(items);
        int savedSelected = selectedIndex;
        setItems(savedItems);
        if (savedSelected >= 0 && savedSelected < items.size()) {
            setSelectedIndex(savedSelected);
        }
    }

    public void setItems(List<NavItem> newItems) {
        items.clear();
        holders.clear();
        removeAllViews();
        selectedIndex = -1;

        if (newItems == null || newItems.isEmpty()) {
            return;
        }

        if (style == STYLE_COMPACT_RAIL) {
            buildCompactRailItems(newItems);
        } else {
            buildSidebarItems(newItems);
        }

        updateSelectionVisuals();
    }

    private void buildSidebarItems(List<NavItem> newItems) {
        setGravity(Gravity.TOP | Gravity.START);
        Context ctx = getContext();
        if (getPaddingTop() == 0) {
            setPaddingRelative(getPaddingStart(), VoyahOemTokens.dp2px(ctx, 24f), getPaddingEnd(), getPaddingBottom());
        }
        int itemHeight = VoyahOemTokens.dp2px(ctx, 80f);
        int itemMarginStart = VoyahOemTokens.dp2px(ctx, 10f);
        int itemGapBottom = VoyahOemTokens.dp2px(ctx, 20f);
        int itemPadStart = VoyahOemTokens.dp2px(ctx, 16f);
        int itemPadEnd = VoyahOemTokens.dp2px(ctx, 12f);
        int iconSize = VoyahOemTokens.dp2px(ctx, 28f);
        int labelMarginStart = VoyahOemTokens.dp2px(ctx, 16f);
        int count = newItems.size();

        for (int i = 0; i < count; i++) {
            final int index = i;
            final NavItem item = newItems.get(i);
            items.add(item);

            LinearLayout container = new LinearLayout(ctx);
            container.setOrientation(HORIZONTAL);
            container.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            container.setPaddingRelative(itemPadStart, 0, itemPadEnd, 0);
            container.setClickable(true);
            container.setFocusable(true);

            ImageView iconView = new ImageView(ctx);
            iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (item.iconRes != 0) {
                iconView.setImageResource(item.iconRes);
                iconView.setVisibility(View.VISIBLE);
            } else {
                iconView.setVisibility(View.GONE);
            }
            LayoutParams iconLp = new LayoutParams(iconSize, iconSize);
            iconLp.gravity = Gravity.CENTER_VERTICAL;
            container.addView(iconView, iconLp);

            TextView labelView = new TextView(ctx);
            labelView.setText(item.label);
            labelView.setTypeface(inactiveTypeface);
            labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
            labelView.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            labelView.setMaxLines(2);
            labelView.setEllipsize(TextUtils.TruncateAt.END);
            LayoutParams labelLp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1.0f);
            labelLp.gravity = Gravity.CENTER_VERTICAL;
            labelLp.setMarginStart((item.iconRes != 0) ? labelMarginStart : 0);
            container.addView(labelView, labelLp);

            container.setOnClickListener(v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                if (selectedIndex != index) {
                    setSelectedIndex(index);
                    if (selectedListener != null) {
                        selectedListener.onItemSelected(index, item);
                    }
                }
            });

            LayoutParams containerLp = new LayoutParams(LayoutParams.MATCH_PARENT, itemHeight);
            containerLp.setMarginStart(itemMarginStart);
            containerLp.setMarginEnd(0);
            containerLp.bottomMargin = (i < count - 1) ? itemGapBottom : 0;
            addView(container, containerLp);

            holders.add(new ItemHolder(container, iconView, labelView));
        }
    }

    private void buildCompactRailItems(List<NavItem> newItems) {
        setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        Context ctx = getContext();
        int itemMarginH = VoyahOemTokens.dp2px(ctx, 8f);
        int itemMarginV = VoyahOemTokens.dp2px(ctx, 4f);
        int itemPadH = VoyahOemTokens.dp2px(ctx, 8f);
        int itemPadV = VoyahOemTokens.dp2px(ctx, 12f);
        int iconSize = VoyahOemTokens.dp2px(ctx, 30f);
        int labelMarginTop = VoyahOemTokens.dp2px(ctx, 6f);

        for (int i = 0; i < newItems.size(); i++) {
            final int index = i;
            final NavItem item = newItems.get(i);
            items.add(item);

            LinearLayout container = new LinearLayout(ctx);
            container.setOrientation(VERTICAL);
            container.setGravity(Gravity.CENTER);
            container.setPadding(itemPadH, itemPadV, itemPadH, itemPadV);
            container.setClickable(true);
            container.setFocusable(true);

            ImageView iconView = new ImageView(ctx);
            iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (item.iconRes != 0) {
                iconView.setImageResource(item.iconRes);
                iconView.setVisibility(View.VISIBLE);
            } else {
                iconView.setVisibility(View.GONE);
            }
            LayoutParams iconLp = new LayoutParams(iconSize, iconSize);
            container.addView(iconView, iconLp);

            TextView labelView = new TextView(ctx);
            labelView.setText(item.label);
            labelView.setTypeface(inactiveTypeface);
            labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            labelView.setGravity(Gravity.CENTER_HORIZONTAL);
            labelView.setMaxLines(2);
            labelView.setEllipsize(TextUtils.TruncateAt.END);
            LayoutParams labelLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            labelLp.topMargin = (item.iconRes != 0) ? labelMarginTop : 0;
            container.addView(labelView, labelLp);

            container.setOnClickListener(v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                if (selectedIndex != index) {
                    setSelectedIndex(index);
                    if (selectedListener != null) {
                        selectedListener.onItemSelected(index, item);
                    }
                }
            });

            LayoutParams containerLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            containerLp.setMargins(itemMarginH, itemMarginV, itemMarginH, itemMarginV);
            addView(container, containerLp);

            holders.add(new ItemHolder(container, iconView, labelView));
        }
    }

    public void setSelectedIndex(int index) {
        if (index >= 0 && index < items.size()) {
            selectedIndex = index;
        } else {
            selectedIndex = -1;
        }
        updateSelectionVisuals();
    }

    public void setSelectedId(int id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id == id) {
                setSelectedIndex(i);
                return;
            }
        }
        setSelectedIndex(-1);
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setOnItemSelectedListener(OnItemSelectedListener listener) {
        this.selectedListener = listener;
    }

    private void updateSelectionVisuals() {
        Context ctx = getContext();
        float sidebarRadius = VoyahOemTokens.dp2px(ctx, 6f);
        float compactRadius = VoyahOemTokens.dp2px(ctx, 14f);
        for (int i = 0; i < holders.size(); i++) {
            ItemHolder holder = holders.get(i);
            boolean active = (i == selectedIndex);
            if (active) {
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.RECTANGLE);
                bg.setColor(COLOR_ACTIVE_BG);
                if (style == STYLE_COMPACT_RAIL) {
                    bg.setCornerRadius(compactRadius);
                } else {
                    bg.setCornerRadii(new float[]{
                            sidebarRadius, sidebarRadius,
                            0f, 0f,
                            0f, 0f,
                            sidebarRadius, sidebarRadius
                    });
                }
                holder.container.setBackground(bg);
                holder.iconView.setColorFilter(COLOR_ACTIVE_TINT);
                holder.labelView.setTextColor(COLOR_ACTIVE_TINT);
                holder.labelView.setTypeface(activeTypeface);
            } else {
                holder.container.setBackground(null);
                holder.iconView.setColorFilter(COLOR_INACTIVE_TINT);
                holder.labelView.setTextColor(COLOR_INACTIVE_TINT);
                holder.labelView.setTypeface(inactiveTypeface);
            }
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (showRightDivider) {
            float right = getWidth();
            canvas.drawRect(right - dividerWidthPx, 0f, right, getHeight(), dividerPaint);
        }
    }
}
