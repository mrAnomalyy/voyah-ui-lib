package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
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
 * Left vertical navigation rail matching the VOYAH OEM full-screen settings UI.
 * Active items use a soft translucent slate-blue rounded card (zero border) with
 * #FF0088FF icon and text; inactive items are transparent with #FF878D9D tint.
 */
public class VoyahOemNavRail extends LinearLayout {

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

    private static final int COLOR_ACTIVE_BG = 0x268899AA;
    private static final int COLOR_ACTIVE_TINT = VoyahOemTokens.COLOR_TILE_ACTIVE;
    private static final int COLOR_INACTIVE_TINT = VoyahOemTokens.COLOR_TEXT_STATUS;

    private final List<NavItem> items = new ArrayList<>();
    private final List<ItemHolder> holders = new ArrayList<>();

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
        init();
    }

    public VoyahOemNavRail(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public VoyahOemNavRail(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP);
    }

    public void setItems(List<NavItem> newItems) {
        items.clear();
        holders.clear();
        removeAllViews();
        selectedIndex = -1;

        if (newItems == null || newItems.isEmpty()) {
            return;
        }

        Context ctx = getContext();
        int itemMarginH = VoyahOemTokens.dp2px(ctx, 8f);
        int itemMarginV = VoyahOemTokens.dp2px(ctx, 4f);
        int itemPadH = VoyahOemTokens.dp2px(ctx, 10f);
        int itemPadV = VoyahOemTokens.dp2px(ctx, 14f);
        int iconSize = VoyahOemTokens.dp2px(ctx, 34f);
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
            labelView.setTypeface(VoyahOemTokens.regularTypeface());
            labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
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

        updateSelectionVisuals();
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
        float activeRadius = VoyahOemTokens.dp2px(getContext(), 16f);
        for (int i = 0; i < holders.size(); i++) {
            ItemHolder holder = holders.get(i);
            boolean active = (i == selectedIndex);
            if (active) {
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.RECTANGLE);
                bg.setColor(COLOR_ACTIVE_BG);
                bg.setCornerRadius(activeRadius);
                holder.container.setBackground(bg);
                holder.iconView.setColorFilter(COLOR_ACTIVE_TINT);
                holder.labelView.setTextColor(COLOR_ACTIVE_TINT);
            } else {
                holder.container.setBackground(null);
                holder.iconView.setColorFilter(COLOR_INACTIVE_TINT);
                holder.labelView.setTextColor(COLOR_INACTIVE_TINT);
            }
        }
    }
}
