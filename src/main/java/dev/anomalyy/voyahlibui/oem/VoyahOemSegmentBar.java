package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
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
 * Supports {@link #STYLE_CURTAIN} (default, 20dp radius) and {@link #STYLE_PILL} (full pill).
 */
public class VoyahOemSegmentBar extends FrameLayout {

    public static final int STYLE_CURTAIN = 0;
    public static final int STYLE_PILL = 1;

    private static final int COLOR_CHEVRON_CHECKED = 0xE6FFFFFF;
    private static final int COLOR_CHEVRON_UNCHECKED = 0x66878D9D;

    public static final class Option {
        public final String label;
        public final int iconRes;
        public final float textSizeSp;
        public final boolean showChevron;

        public Option(String label) {
            this(label, 0, 0f, false);
        }

        public Option(String label, int iconRes) {
            this(label, iconRes, 0f, false);
        }

        public Option(String label, int iconRes, float textSizeSp) {
            this(label, iconRes, textSizeSp, false);
        }

        public Option(String label, int iconRes, float textSizeSp, boolean showChevron) {
            this.label = (label != null) ? label : "";
            this.iconRes = iconRes;
            this.textSizeSp = textSizeSp;
            this.showChevron = showChevron;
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
    private int style = STYLE_CURTAIN;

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

                int padEndPx = opt.showChevron ? VoyahOemTokens.dp2px(ctx, 14f) : padHorizPx;
                if (opt.iconRes != 0) {
                    btn.setPaddingRelative(padHorizPx, padTopIconPx, padEndPx, padHorizPx);
                } else {
                    btn.setPaddingRelative(padHorizPx, padHorizPx, padEndPx, padHorizPx);
                }
                applyOptionDrawables(btn, opt);
                applyButtonBackground(btn);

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
        Option updated = new Option(label, prev.iconRes, textSizeSp, prev.showChevron);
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

    public void setStyle(int style) {
        if (style != STYLE_CURTAIN && style != STYLE_PILL) {
            return;
        }
        this.style = style;
        applyStyle();
    }

    public int getStyle() {
        return style;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (style == STYLE_PILL && h != oldh) {
            applyStyle();
        }
    }

    private void applyStyle() {
        if (radioGroup == null) return;
        if (style == STYLE_PILL) {
            int containerHeight = getHeight() > 0 ? getHeight() : radioGroup.getHeight();
            float containerRadius = containerHeight > 0
                    ? containerHeight / 2f
                    : VoyahOemTokens.dp2px(getContext(), VoyahOemTokens.RADIUS_PILL_DP);
            GradientDrawable containerBg = new GradientDrawable();
            containerBg.setShape(GradientDrawable.RECTANGLE);
            containerBg.setColor(VoyahOemTokens.COLOR_TILE_BG);
            containerBg.setCornerRadius(containerRadius);
            radioGroup.setBackground(containerBg);
        } else {
            radioGroup.setBackgroundResource(R.drawable.voyah_oem_segment_container_bg);
        }

        for (RadioButton btn : radioButtons) {
            applyButtonBackground(btn);
        }
    }

    private void applyButtonBackground(RadioButton btn) {
        if (style == STYLE_PILL) {
            int marginPx = VoyahOemTokens.dp2px(getContext(), 6f);
            int containerHeight = getHeight() > 0 ? getHeight() : radioGroup.getHeight();
            int btnHeight = containerHeight > marginPx * 2 ? containerHeight - marginPx * 2 : btn.getHeight();
            float btnRadius = btnHeight > 0
                    ? btnHeight / 2f
                    : VoyahOemTokens.dp2px(getContext(), VoyahOemTokens.RADIUS_PILL_DP);

            GradientDrawable checkedBg = new GradientDrawable();
            checkedBg.setShape(GradientDrawable.RECTANGLE);
            checkedBg.setColor(VoyahOemTokens.COLOR_TILE_ACTIVE);
            checkedBg.setCornerRadius(btnRadius);

            GradientDrawable uncheckedBg = new GradientDrawable();
            uncheckedBg.setShape(GradientDrawable.RECTANGLE);
            uncheckedBg.setColor(Color.TRANSPARENT);
            uncheckedBg.setCornerRadius(btnRadius);

            StateListDrawable selector = new StateListDrawable();
            selector.addState(new int[]{android.R.attr.state_checked}, checkedBg);
            selector.addState(new int[]{}, uncheckedBg);
            btn.setBackground(selector);
        } else {
            btn.setBackgroundResource(R.drawable.voyah_oem_segment_item_selector);
        }
    }

    private void applyOptionDrawables(RadioButton btn, Option opt) {
        Context ctx = getContext();
        Drawable topDrawable = (opt.iconRes != 0) ? ctx.getDrawable(opt.iconRes) : null;
        Drawable endDrawable = null;
        if (opt.showChevron) {
            Drawable rawChevron = ctx.getDrawable(R.drawable.voyah_ic_chevron_right_oem);
            if (rawChevron != null) {
                endDrawable = rawChevron.mutate();
                ColorStateList chevronTint = new ColorStateList(
                        new int[][]{
                                new int[]{android.R.attr.state_checked},
                                new int[]{}
                        },
                        new int[]{
                                COLOR_CHEVRON_CHECKED,
                                COLOR_CHEVRON_UNCHECKED
                        }
                );
                endDrawable.setTintList(chevronTint);
                btn.setCompoundDrawablePadding(VoyahOemTokens.dp2px(ctx, 6f));
            }
        }
        btn.setCompoundDrawablesRelativeWithIntrinsicBounds(null, topDrawable, endDrawable, null);
    }

    public boolean isInteractive() {
        return interactive;
    }
}
