package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.util.AttributeSet;
import android.widget.LinearLayout;

/**
 * Pure Android OEM grouped card container (borderless, 20dp corners, #FF14171D fill)
 * with automatic 1dp hairline dividers between visible child rows.
 */
public class VoyahOemCard extends LinearLayout {

    public static final int DEFAULT_CARD_COLOR = 0xFF14171D;
    public static final float DEFAULT_CORNER_RADIUS_DP = 20f;
    public static final int DEFAULT_DIVIDER_COLOR = 0x1FFFFFFF;
    public static final float DEFAULT_DIVIDER_INSET_DP = 24f;

    private final GradientDrawable cardBackground = new GradientDrawable();
    private int cardColor = DEFAULT_CARD_COLOR;
    private float cornerRadiusDp = DEFAULT_CORNER_RADIUS_DP;
    private boolean showDividers = true;
    private float dividerInsetDp = DEFAULT_DIVIDER_INSET_DP;

    public VoyahOemCard(Context context) {
        this(context, null);
    }

    public VoyahOemCard(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VoyahOemCard(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setOrientation(VERTICAL);
        updateBackground();
        updateDivider();
    }

    public void setCardColor(int color) {
        this.cardColor = color;
        updateBackground();
    }

    public void setCornerRadiusDp(float dp) {
        this.cornerRadiusDp = Math.max(0f, dp);
        updateBackground();
    }

    public void setShowDividers(boolean show) {
        this.showDividers = show;
        updateDivider();
    }

    public void setDividerInsetDp(float insetDp) {
        this.dividerInsetDp = Math.max(0f, insetDp);
        updateDivider();
    }

    private void updateBackground() {
        cardBackground.setShape(GradientDrawable.RECTANGLE);
        cardBackground.setColor(cardColor);
        cardBackground.setCornerRadius(VoyahOemTokens.dp2px(getContext(), cornerRadiusDp));
        setBackground(cardBackground);
    }

    private void updateDivider() {
        if (!showDividers) {
            setShowDividers(SHOW_DIVIDER_NONE);
            setDividerDrawable(null);
            return;
        }
        GradientDrawable line = new GradientDrawable();
        line.setShape(GradientDrawable.RECTANGLE);
        line.setColor(DEFAULT_DIVIDER_COLOR);
        line.setSize(0, Math.max(1, VoyahOemTokens.dp2px(getContext(), 1f)));

        Drawable divider;
        if (dividerInsetDp > 0f) {
            int insetPx = VoyahOemTokens.dp2px(getContext(), dividerInsetDp);
            divider = new InsetDrawable(line, insetPx, 0, insetPx, 0);
        } else {
            divider = line;
        }
        setDividerDrawable(divider);
        setShowDividers(SHOW_DIVIDER_MIDDLE);
    }
}
