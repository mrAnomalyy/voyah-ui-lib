package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.SoundEffectConstants;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import dev.anomalyy.voyahlibui.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Programmatic OEM segmented RadioGroup matching the VOYAH EV mode switcher
 * (20dp container, #802C323E background, #FF0088FF active pill, 26sp sans-serif Regular).
 */
public class VoyahOemSegmentBar extends FrameLayout {

    public static final class Option {
        public final String label;
        public final int iconRes;
        public final float textSizeSp;

        public Option(String label) {
            this(label, 0, 0f);
        }

        public Option(String label, int iconRes) {
            this(label, iconRes, 0f);
        }

        public Option(String label, int iconRes, float textSizeSp) {
            this.label = (label != null) ? label : "";
            this.iconRes = iconRes;
            this.textSizeSp = textSizeSp;
        }
    }

    public interface OnOptionSelectedListener {
        void onOptionSelected(int index, Option option);
    }

    public interface OnOptionLongClickListener {
        boolean onOptionLongClick(int index, Option option);
    }

    private RadioGroup radioGroup;
    private final List<Option> options = new ArrayList<>();
    private final List<RadioButton> radioButtons = new ArrayList<>();

    private OnOptionSelectedListener selectedListener;
    private OnOptionLongClickListener longClickListener;
    private boolean interactive = true;
    private boolean updatingSelection = false;
    private int selectedIndex = -1;

    public VoyahOemSegmentBar(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemSegmentBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemSegmentBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOemSegmentBar(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        setClipChildren(false);
        setClipToPadding(false);

        radioGroup = new RadioGroup(context);
        radioGroup.setOrientation(RadioGroup.HORIZONTAL);
        radioGroup.setBackgroundResource(R.drawable.voyah_oem_segment_container_bg);
        addView(radioGroup, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (updatingSelection || !interactive) return;
            for (int i = 0; i < radioButtons.size(); i++) {
                RadioButton btn = radioButtons.get(i);
                if (btn.getId() == checkedId) {
                    selectedIndex = i;
                    btn.playSoundEffect(SoundEffectConstants.CLICK);
                    if (selectedListener != null) {
                        selectedListener.onOptionSelected(i, options.get(i));
                    }
                    return;
                }
            }
        });
    }

    public void setOptions(List<Option> newOptions) {
        options.clear();
        radioButtons.clear();
        updatingSelection = true;
        try {
            radioGroup.clearCheck();
            radioGroup.removeAllViews();
            selectedIndex = -1;

            if (newOptions == null || newOptions.isEmpty()) {
                return;
            }

            Context ctx = getContext();
            int marginPx = VoyahOemTokens.dp2px(ctx, 6f);
            int padHorizPx = VoyahOemTokens.dp2px(ctx, 4f);
            int padTopIconPx = VoyahOemTokens.dp2px(ctx, 14f);

            for (int i = 0; i < newOptions.size(); i++) {
                final int index = i;
                final Option opt = newOptions.get(i);
                options.add(opt);

                RadioButton btn = new RadioButton(ctx);
                btn.setId(View.generateViewId());
                btn.setButtonDrawable(null);
                btn.setBackgroundResource(R.drawable.voyah_oem_segment_item_selector);
                btn.setGravity(Gravity.CENTER);
                btn.setMaxLines(2);
                btn.setEllipsize(TextUtils.TruncateAt.END);
                btn.setAllCaps(false);
                btn.setTypeface(VoyahOemTokens.regularTypeface());
                btn.setTextColor(VoyahOemTokens.COLOR_TEXT_SEGMENT);
                float sizeSp = (opt.textSizeSp > 0f) ? opt.textSizeSp : VoyahOemTokens.TEXT_SIZE_SEGMENT_SP;
                btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
                btn.setText(opt.label);

                if (opt.iconRes != 0) {
                    btn.setPadding(padHorizPx, padTopIconPx, padHorizPx, padHorizPx);
                    btn.setCompoundDrawablesWithIntrinsicBounds(0, opt.iconRes, 0, 0);
                } else {
                    btn.setPadding(padHorizPx, padHorizPx, padHorizPx, padHorizPx);
                }

                btn.setClickable(interactive);
                btn.setLongClickable(interactive);
                btn.setFocusable(interactive);

                btn.setOnLongClickListener(v -> {
                    if (!interactive || longClickListener == null) return false;
                    return longClickListener.onOptionLongClick(index, opt);
                });

                RadioGroup.LayoutParams lp = new RadioGroup.LayoutParams(
                        0, RadioGroup.LayoutParams.MATCH_PARENT, 1.0f);
                lp.setMargins(marginPx, marginPx, marginPx, marginPx);
                radioGroup.addView(btn, lp);
                radioButtons.add(btn);
            }
        } finally {
            updatingSelection = false;
        }
    }

    public void setSelectedIndex(int index) {
        updatingSelection = true;
        try {
            if (index >= 0 && index < radioButtons.size()) {
                selectedIndex = index;
                int targetId = radioButtons.get(index).getId();
                if (radioGroup.getCheckedRadioButtonId() != targetId) {
                    radioGroup.check(targetId);
                }
            } else {
                selectedIndex = -1;
                radioGroup.clearCheck();
            }
        } finally {
            updatingSelection = false;
        }
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void updateOptionText(int index, String label, float textSizeSp) {
        if (index < 0 || index >= radioButtons.size()) return;
        Option prev = options.get(index);
        Option updated = new Option(label, prev.iconRes, textSizeSp);
        options.set(index, updated);

        RadioButton btn = radioButtons.get(index);
        btn.setText(updated.label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                textSizeSp > 0f ? textSizeSp : VoyahOemTokens.TEXT_SIZE_SEGMENT_SP);
    }

    public void setOnOptionSelectedListener(OnOptionSelectedListener listener) {
        this.selectedListener = listener;
    }

    public void setOnOptionLongClickListener(OnOptionLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setInteractive(boolean interactive) {
        this.interactive = interactive;
        for (RadioButton btn : radioButtons) {
            btn.setClickable(interactive);
            btn.setLongClickable(interactive);
            btn.setFocusable(interactive);
        }
    }

    public boolean isInteractive() {
        return interactive;
    }
}
