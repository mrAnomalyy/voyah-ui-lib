package dev.anomalyy.voyahlibui.oled;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import dev.anomalyy.voyahlibui.R;
import dev.anomalyy.voyahlibui.oem.VoyahOemTokens;

/**
 * Pure Android OLED grouped card container backed by {@code R.drawable.voyah_oled_card}
 * with automatic 1dp hairline dividers between visible child rows.
 */
public class VoyahOledCard extends LinearLayout {

    public static final int DEFAULT_DIVIDER_COLOR = 0x14FFFFFF;
    public static final float DEFAULT_DIVIDER_INSET_DP = 20f;

    private boolean showDividers = true;
    private float dividerInsetDp = DEFAULT_DIVIDER_INSET_DP;

    public VoyahOledCard(Context context) {
        this(context, null);
    }

    public VoyahOledCard(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VoyahOledCard(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setOrientation(VERTICAL);
        setBackgroundResource(R.drawable.voyah_oled_card);
        updateDivider();
    }

    public void setShowDividers(boolean show) {
        this.showDividers = show;
        updateDivider();
    }

    public void setDividerInsetDp(float insetDp) {
        this.dividerInsetDp = Math.max(0f, insetDp);
        updateDivider();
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
