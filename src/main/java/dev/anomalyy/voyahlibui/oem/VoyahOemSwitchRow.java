package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import dev.anomalyy.voyahlibui.R;

/**
 * Zero-stroke OEM switch row supporting both {@link #SWITCH_START} (switch on left, label on
 * right) and {@link #SWITCH_END} (label on left, switch on right).
 *
 * <p>Uses the canonical OEM switch track and thumb drawables with no stroke borders. The entire
 * row is clickable to toggle the switch, and the view dims gracefully when disabled.
 */
public class VoyahOemSwitchRow extends LinearLayout {

    public static final int SWITCH_START = 0;
    public static final int SWITCH_END = 1;

    public interface OnCheckedChangeListener {
        void onCheckedChanged(VoyahOemSwitchRow row, boolean isChecked);
    }

    private Switch switchView;
    private LinearLayout textContainer;
    private TextView titleView;
    private TextView subtitleView;

    private int switchGravity = SWITCH_START;
    private boolean suppressListener = false;
    private OnCheckedChangeListener checkedChangeListener;

    public VoyahOemSwitchRow(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemSwitchRow(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemSwitchRow(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOemSwitchRow(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setMinimumHeight(VoyahOemTokens.dp2px(context, 72));
        int hPad = VoyahOemTokens.dp2px(context, 20);
        int vPad = VoyahOemTokens.dp2px(context, 14);
        setPaddingRelative(hPad, vPad, hPad, vPad);
        setClickable(true);
        setFocusable(true);
        setBackground(createPressedBackground());

        Typeface regular = VoyahOemTokens.regularTypeface();

        switchView = new Switch(context);
        switchView.setTrackResource(R.drawable.voyah_oem_switch_track);
        switchView.setThumbResource(R.drawable.voyah_oem_switch_thumb);
        switchView.setShowText(false);
        switchView.setText("");
        switchView.setMinWidth(0);
        switchView.setMinimumWidth(0);
        switchView.setSwitchMinWidth(VoyahOemTokens.dp2px(context, 72));
        switchView.setFocusable(false);
        switchView.setBackground(null);
        switchView.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!suppressListener && checkedChangeListener != null) {
                checkedChangeListener.onCheckedChanged(VoyahOemSwitchRow.this, isChecked);
            }
        });

        textContainer = new LinearLayout(context);
        textContainer.setOrientation(VERTICAL);
        textContainer.setGravity(Gravity.CENTER_VERTICAL);

        titleView = new TextView(context);
        titleView.setTypeface(regular);
        titleView.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VoyahOemTokens.TEXT_SIZE_TITLE_SP);
        titleView.setIncludeFontPadding(false);

        subtitleView = new TextView(context);
        subtitleView.setTypeface(regular);
        subtitleView.setTextColor(VoyahOemTokens.COLOR_TEXT_STATUS);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VoyahOemTokens.TEXT_SIZE_SUBTITLE_SP);
        subtitleView.setIncludeFontPadding(false);
        subtitleView.setVisibility(View.GONE);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subLp.topMargin = VoyahOemTokens.dp2px(context, 6);

        textContainer.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        textContainer.addView(subtitleView, subLp);

        super.setOnClickListener(v -> {
            if (isEnabled() && switchView != null) {
                switchView.toggle();
            }
        });

        layoutChildrenForGravity();
    }

    private StateListDrawable createPressedBackground() {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(0x14FFFFFF));
        states.addState(new int[]{}, new ColorDrawable(0x00000000));
        return states;
    }

    private void layoutChildrenForGravity() {
        removeAllViews();
        int gap = VoyahOemTokens.dp2px(getContext(), 20);

        LinearLayout.LayoutParams switchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );

        if (switchGravity == SWITCH_END) {
            textLp.setMarginEnd(gap);
            addView(textContainer, textLp);
            addView(switchView, switchLp);
        } else {
            switchLp.setMarginEnd(gap);
            addView(switchView, switchLp);
            addView(textContainer, textLp);
        }
    }

    public void setSwitchGravity(int gravity) {
        int normalized = (gravity == SWITCH_END) ? SWITCH_END : SWITCH_START;
        if (switchGravity != normalized) {
            switchGravity = normalized;
            layoutChildrenForGravity();
        }
    }

    public int getSwitchGravity() {
        return switchGravity;
    }

    public void setTitle(CharSequence title) {
        if (titleView != null) {
            titleView.setText(title == null ? "" : title);
        }
    }

    public void setSubtitle(CharSequence subtitle) {
        if (subtitleView == null) {
            return;
        }
        if (TextUtils.isEmpty(subtitle)) {
            subtitleView.setText("");
            subtitleView.setVisibility(View.GONE);
        } else {
            subtitleView.setText(subtitle);
            subtitleView.setVisibility(View.VISIBLE);
        }
    }

    public void setChecked(boolean checked) {
        if (switchView != null) {
            switchView.setChecked(checked);
        }
    }

    public void setCheckedSilently(boolean checked) {
        if (switchView == null) {
            return;
        }
        suppressListener = true;
        try {
            switchView.setChecked(checked);
        } finally {
            suppressListener = false;
        }
    }

    public boolean isChecked() {
        return switchView != null && switchView.isChecked();
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.checkedChangeListener = listener;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setAlpha(enabled ? 1f : 0.45f);
        if (switchView != null) {
            switchView.setEnabled(enabled);
        }
        if (titleView != null) {
            titleView.setEnabled(enabled);
        }
        if (subtitleView != null) {
            subtitleView.setEnabled(enabled);
        }
    }
}
