package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.anomalyy.voyahlibui.R;

/**
 * OEM settings / info list row with a primary title, optional multi-line muted description,
 * optional trailing chevron icon, and optional 1dp hairline bottom divider.
 */
public class VoyahOemSettingsRow extends LinearLayout {

    private static final int COLOR_DIVIDER = 0x1FFFFFFF;

    private ImageView iconView;
    private TextView titleView;
    private TextView descriptionView;
    private TextView valueView;
    private ImageView chevronView;
    private View dividerView;

    public VoyahOemSettingsRow(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemSettingsRow(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemSettingsRow(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOemSettingsRow(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        setOrientation(VERTICAL);
        setClickable(true);
        setFocusable(true);
        setBackground(createPressedBackground());

        Typeface regular = VoyahOemTokens.regularTypeface();
        int hPad = VoyahOemTokens.dp2px(context, 24);
        int vPad = VoyahOemTokens.dp2px(context, 18);

        LinearLayout contentRow = new LinearLayout(context);
        contentRow.setOrientation(HORIZONTAL);
        contentRow.setGravity(Gravity.CENTER_VERTICAL);
        contentRow.setMinimumHeight(VoyahOemTokens.dp2px(context, 72));
        contentRow.setPaddingRelative(hPad, vPad, hPad, vPad);

        iconView = new ImageView(context);
        iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iconView.setVisibility(View.GONE);
        int iconSize = VoyahOemTokens.dp2px(context, 28);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
        iconLp.setMarginEnd(VoyahOemTokens.dp2px(context, 16));

        LinearLayout textContainer = new LinearLayout(context);
        textContainer.setOrientation(VERTICAL);
        textContainer.setGravity(Gravity.CENTER_VERTICAL);

        titleView = new TextView(context);
        titleView.setTypeface(regular);
        titleView.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VoyahOemTokens.TEXT_SIZE_TITLE_SP);
        titleView.setIncludeFontPadding(false);

        descriptionView = new TextView(context);
        descriptionView.setTypeface(regular);
        descriptionView.setTextColor(VoyahOemTokens.COLOR_TEXT_STATUS);
        descriptionView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VoyahOemTokens.TEXT_SIZE_SUBTITLE_SP);
        descriptionView.setIncludeFontPadding(false);
        descriptionView.setLineSpacing(VoyahOemTokens.dp2px(context, 4), 1f);
        descriptionView.setVisibility(View.GONE);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        descLp.topMargin = VoyahOemTokens.dp2px(context, 6);

        textContainer.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        textContainer.addView(descriptionView, descLp);

        valueView = new TextView(context);
        valueView.setTypeface(regular);
        valueView.setTextColor(VoyahOemTokens.COLOR_TEXT_STATUS);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        valueView.setIncludeFontPadding(false);
        valueView.setMaxLines(1);
        valueView.setEllipsize(TextUtils.TruncateAt.END);
        valueView.setVisibility(View.GONE);
        LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        valueLp.setMarginStart(VoyahOemTokens.dp2px(context, 12));

        chevronView = new ImageView(context);
        chevronView.setImageResource(R.drawable.voyah_ic_chevron_right_oem);
        chevronView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        chevronView.setVisibility(View.VISIBLE);
        int chevronSize = VoyahOemTokens.dp2px(context, 24);
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(chevronSize, chevronSize);
        chevronLp.setMarginStart(VoyahOemTokens.dp2px(context, 16));

        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );
        contentRow.addView(iconView, iconLp);
        contentRow.addView(textContainer, textLp);
        contentRow.addView(valueView, valueLp);
        contentRow.addView(chevronView, chevronLp);

        addView(contentRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        dividerView = new View(context);
        dividerView.setBackgroundColor(COLOR_DIVIDER);
        dividerView.setVisibility(View.VISIBLE);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, VoyahOemTokens.dp2px(context, 1))
        );
        divLp.setMarginStart(hPad);
        divLp.setMarginEnd(hPad);
        addView(dividerView, divLp);
    }

    private StateListDrawable createPressedBackground() {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(0x14FFFFFF));
        states.addState(new int[]{}, new ColorDrawable(0x00000000));
        return states;
    }

    public void setIconDrawable(Drawable drawable) {
        if (iconView == null) {
            return;
        }
        if (drawable == null) {
            iconView.setImageDrawable(null);
            iconView.setVisibility(View.GONE);
        } else {
            iconView.setImageDrawable(drawable);
            iconView.setVisibility(View.VISIBLE);
        }
    }

    public void setIconRes(int resId) {
        if (iconView == null) {
            return;
        }
        if (resId == 0) {
            iconView.setImageDrawable(null);
            iconView.setVisibility(View.GONE);
        } else {
            iconView.setImageResource(resId);
            iconView.setVisibility(View.VISIBLE);
        }
    }

    public void setValueText(CharSequence text) {
        if (valueView == null) {
            return;
        }
        if (TextUtils.isEmpty(text)) {
            valueView.setText("");
            valueView.setVisibility(View.GONE);
        } else {
            valueView.setText(text);
            valueView.setVisibility(View.VISIBLE);
        }
    }

    public void setTitle(CharSequence title) {
        if (titleView != null) {
            titleView.setText(title == null ? "" : title);
        }
    }

    public void setDescription(CharSequence description) {
        if (descriptionView == null) {
            return;
        }
        if (TextUtils.isEmpty(description)) {
            descriptionView.setText("");
            descriptionView.setVisibility(View.GONE);
        } else {
            descriptionView.setText(description);
            descriptionView.setVisibility(View.VISIBLE);
        }
    }

    public void setShowChevron(boolean show) {
        if (chevronView != null) {
            chevronView.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    public void setShowDivider(boolean show) {
        if (dividerView != null) {
            dividerView.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setAlpha(enabled ? 1f : 0.45f);
        if (iconView != null) {
            iconView.setEnabled(enabled);
        }
        if (titleView != null) {
            titleView.setEnabled(enabled);
        }
        if (descriptionView != null) {
            descriptionView.setEnabled(enabled);
        }
        if (valueView != null) {
            valueView.setEnabled(enabled);
        }
        if (chevronView != null) {
            chevronView.setEnabled(enabled);
        }
    }
}
