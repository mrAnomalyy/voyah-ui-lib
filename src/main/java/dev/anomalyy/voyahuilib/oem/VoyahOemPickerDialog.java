package dev.anomalyy.voyahuilib.oem;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.anomalyy.voyahuilib.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Builder-style OEM modal picker overlay (zero stroke, #D9090B0E scrim, #FF23272A card,
 * scrollable list capped at 336dp when > 4 items, vector check/close icons).
 */
public class VoyahOemPickerDialog {

    public static final class Option {
        public final String id;
        public final String title;
        public final String subtitle;
        public final int iconRes;
        public final Drawable iconDrawable;
        public final boolean selected;

        public Option(String title, boolean selected) {
            this(null, title, null, 0, null, selected);
        }

        public Option(String id, String title, String subtitle, int iconRes, boolean selected) {
            this(id, title, subtitle, iconRes, null, selected);
        }

        public Option(String id, String title, String subtitle, Drawable iconDrawable, boolean selected) {
            this(id, title, subtitle, 0, iconDrawable, selected);
        }

        private Option(String id, String title, String subtitle,
                       int iconRes, Drawable iconDrawable, boolean selected) {
            this.id = id;
            this.title = (title != null) ? title : "";
            this.subtitle = subtitle;
            this.iconRes = iconRes;
            this.iconDrawable = iconDrawable;
            this.selected = selected;
        }
    }

    public interface OnOptionClickListener {
        void onOptionClick(int index, Option option);
    }

    private final Context context;

    private String title = "";
    private int cardWidthDp = 0;
    private String statusText = null;
    private final List<Option> options = new ArrayList<>();
    private OnOptionClickListener optionClickListener;

    private String leftBtnText = null;
    private View.OnClickListener leftBtnListener = null;
    private String rightBtnText = null;
    private View.OnClickListener rightBtnListener = null;
    private Runnable onDismissListener = null;

    private View overlayView;
    private boolean dismissedOnce = false;

    public VoyahOemPickerDialog(Context context) {
        this.context = context;
    }

    public VoyahOemPickerDialog setTitle(String title) {
        this.title = (title != null) ? title : "";
        if (overlayView != null) {
            TextView tv = overlayView.findViewById(R.id.voyah_picker_title);
            if (tv != null) {
                tv.setTypeface(VoyahOemTokens.regularTypeface());
                tv.setText(this.title);
            }
        }
        return this;
    }

    public VoyahOemPickerDialog setCardWidthDp(int widthDp) {
        this.cardWidthDp = widthDp;
        applyCardWidth();
        return this;
    }

    public VoyahOemPickerDialog setStatusText(String status) {
        this.statusText = status;
        applyStatusAndList();
        return this;
    }

    public VoyahOemPickerDialog clearStatus() {
        this.statusText = null;
        applyStatusAndList();
        return this;
    }

    public VoyahOemPickerDialog setOptions(List<Option> newOptions, OnOptionClickListener listener) {
        this.options.clear();
        if (newOptions != null) {
            this.options.addAll(newOptions);
        }
        this.optionClickListener = listener;
        applyStatusAndList();
        return this;
    }

    public VoyahOemPickerDialog setLeftButton(String text, View.OnClickListener listener) {
        this.leftBtnText = text;
        this.leftBtnListener = listener;
        applyFooter();
        return this;
    }

    public VoyahOemPickerDialog setRightButton(String text, View.OnClickListener listener) {
        this.rightBtnText = text;
        this.rightBtnListener = listener;
        applyFooter();
        return this;
    }

    public VoyahOemPickerDialog setOnDismissListener(Runnable onDismiss) {
        this.onDismissListener = onDismiss;
        return this;
    }

    public View show(ViewGroup host) {
        if (host == null) return null;
        dismissSilently();
        dismissedOnce = false;

        overlayView = LayoutInflater.from(context).inflate(R.layout.voyah_oem_picker_dialog, host, false);

        View backdrop = overlayView.findViewById(R.id.voyah_picker_backdrop);
        View card = overlayView.findViewById(R.id.voyah_picker_card);
        View btnClose = overlayView.findViewById(R.id.voyah_picker_close);
        TextView tvTitle = overlayView.findViewById(R.id.voyah_picker_title);

        if (tvTitle != null) {
            tvTitle.setTypeface(VoyahOemTokens.regularTypeface());
            tvTitle.setText(title);
        }

        if (card != null) {
            card.setClickable(true);
            card.setFocusable(true);
        }

        View.OnClickListener closeClick = v -> {
            v.playSoundEffect(SoundEffectConstants.CLICK);
            dismiss();
        };
        if (backdrop != null) {
            backdrop.setOnClickListener(closeClick);
        }
        if (btnClose != null) {
            btnClose.setOnClickListener(closeClick);
        }

        applyCardWidth();
        applyStatusAndList();
        applyFooter();

        host.addView(overlayView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        return overlayView;
    }

    public void dismiss() {
        if (overlayView == null) return;
        dismissSilently();
        if (!dismissedOnce && onDismissListener != null) {
            dismissedOnce = true;
            onDismissListener.run();
        }
    }

    public boolean isShowing() {
        return overlayView != null && overlayView.getParent() != null;
    }

    public View getOverlayView() {
        return overlayView;
    }

    private void dismissSilently() {
        if (overlayView != null) {
            if (overlayView.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlayView.getParent()).removeView(overlayView);
            }
            overlayView = null;
        }
    }

    private void applyCardWidth() {
        if (overlayView == null || cardWidthDp <= 0) return;
        View card = overlayView.findViewById(R.id.voyah_picker_card);
        if (card != null && card.getLayoutParams() != null) {
            ViewGroup.LayoutParams lp = card.getLayoutParams();
            lp.width = VoyahOemTokens.dp2px(context, cardWidthDp);
            card.setLayoutParams(lp);
        }
    }

    private void applyStatusAndList() {
        if (overlayView == null) return;

        TextView tvStatus = overlayView.findViewById(R.id.voyah_picker_status);
        ScrollView scroll = overlayView.findViewById(R.id.voyah_picker_scroll);
        LinearLayout itemsContainer = overlayView.findViewById(R.id.voyah_picker_items);

        if (itemsContainer != null) {
            itemsContainer.removeAllViews();
        }

        if (statusText != null && !statusText.isEmpty()) {
            if (scroll != null) scroll.setVisibility(View.GONE);
            if (tvStatus != null) {
                tvStatus.setTypeface(VoyahOemTokens.regularTypeface());
                tvStatus.setText(statusText);
                tvStatus.setVisibility(View.VISIBLE);
            }
            return;
        }

        if (tvStatus != null) {
            tvStatus.setVisibility(View.GONE);
        }

        int count = options.size();
        if (count == 0) {
            if (scroll != null) scroll.setVisibility(View.GONE);
            return;
        }

        if (scroll != null) {
            scroll.setVisibility(View.VISIBLE);
            ViewGroup.LayoutParams scrollLp = scroll.getLayoutParams();
            if (scrollLp != null) {
                scrollLp.height = (count > 4)
                        ? VoyahOemTokens.dp2px(context, 336f)
                        : ViewGroup.LayoutParams.WRAP_CONTENT;
                scroll.setLayoutParams(scrollLp);
            }
        }

        if (itemsContainer == null) return;
        LayoutInflater inflater = LayoutInflater.from(context);

        for (int i = 0; i < count; i++) {
            final int index = i;
            final Option opt = options.get(i);
            View row = inflater.inflate(R.layout.voyah_oem_picker_item, itemsContainer, false);

            if (i == count - 1 && row.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) row.getLayoutParams();
                lp.bottomMargin = 0;
                row.setLayoutParams(lp);
            }

            row.setBackgroundResource(opt.selected
                    ? R.drawable.voyah_oem_tile_bg_active
                    : R.drawable.voyah_oem_tile_bg);

            ImageView ivIcon = row.findViewById(R.id.voyah_option_icon);
            TextView tvTitle = row.findViewById(R.id.voyah_option_title);
            TextView tvSubtitle = row.findViewById(R.id.voyah_option_subtitle);
            ImageView ivCheck = row.findViewById(R.id.voyah_option_check);

            if (ivIcon != null) {
                if (opt.iconDrawable != null) {
                    ivIcon.setImageDrawable(opt.iconDrawable);
                    ivIcon.setVisibility(View.VISIBLE);
                } else if (opt.iconRes != 0) {
                    ivIcon.setImageResource(opt.iconRes);
                    ivIcon.setVisibility(View.VISIBLE);
                } else {
                    ivIcon.setVisibility(View.GONE);
                }
            }

            if (tvTitle != null) {
                tvTitle.setTypeface(VoyahOemTokens.regularTypeface());
                tvTitle.setText(opt.title);
            }

            if (tvSubtitle != null) {
                tvSubtitle.setTypeface(VoyahOemTokens.regularTypeface());
                if (opt.subtitle != null && !opt.subtitle.isEmpty()) {
                    tvSubtitle.setText(opt.subtitle);
                    tvSubtitle.setVisibility(View.VISIBLE);
                } else {
                    tvSubtitle.setVisibility(View.GONE);
                }
            }

            if (ivCheck != null) {
                ivCheck.setVisibility(opt.selected ? View.VISIBLE : View.INVISIBLE);
            }

            row.setOnClickListener(v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                if (optionClickListener != null) {
                    optionClickListener.onOptionClick(index, opt);
                }
            });

            itemsContainer.addView(row);
        }
    }

    private void applyFooter() {
        if (overlayView == null) return;
        View footer = overlayView.findViewById(R.id.voyah_picker_footer);
        Button btnLeft = overlayView.findViewById(R.id.voyah_picker_btn_left);
        Button btnRight = overlayView.findViewById(R.id.voyah_picker_btn_right);

        boolean hasLeft = leftBtnText != null && !leftBtnText.isEmpty();
        boolean hasRight = rightBtnText != null && !rightBtnText.isEmpty();

        if (footer != null) {
            footer.setVisibility((hasLeft || hasRight) ? View.VISIBLE : View.GONE);
        }

        if (btnLeft != null) {
            btnLeft.setTypeface(VoyahOemTokens.regularTypeface());
            btnLeft.setVisibility(hasLeft ? View.VISIBLE : View.GONE);
            btnLeft.setText(hasLeft ? leftBtnText : "");
            if (btnLeft.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) btnLeft.getLayoutParams();
                lp.setMarginEnd(hasRight ? VoyahOemTokens.dp2px(context, 14f) : 0);
                btnLeft.setLayoutParams(lp);
            }
            btnLeft.setOnClickListener(hasLeft ? v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                if (leftBtnListener != null) {
                    leftBtnListener.onClick(v);
                }
            } : null);
        }

        if (btnRight != null) {
            btnRight.setTypeface(VoyahOemTokens.regularTypeface());
            btnRight.setVisibility(hasRight ? View.VISIBLE : View.GONE);
            btnRight.setText(hasRight ? rightBtnText : "");
            btnRight.setOnClickListener(hasRight ? v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                if (rightBtnListener != null) {
                    rightBtnListener.onClick(v);
                }
            } : null);
        }
    }
}
