package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Switch;
import android.widget.TextView;

import dev.anomalyy.voyahlibui.R;

/**
 * Builder-style OEM confirmation overlay dialog (VoyahAlertDialog style: #FF23272A card,
 * 26dp corners, #D9090B0E scrim, optional checkbox, 70dp pill buttons).
 */
public class VoyahOemConfirmDialog {

    public interface OnConfirmListener {
        void onConfirm(boolean checkboxChecked);
    }

    private final Context context;

    private String title = "";
    private String message = "";
    private String checkboxLabel = null;
    private boolean checkboxChecked = false;

    private String cancelLabel = null;
    private Runnable onCancel = null;
    private String confirmLabel = null;
    private OnConfirmListener onConfirm = null;
    private Runnable onDismiss = null;

    private View overlayView;
    private View switchRowView;
    private Switch switchView;
    private TextView switchLabelView;
    private boolean dismissedOnce = false;

    public VoyahOemConfirmDialog(Context context) {
        this.context = context;
    }

    public VoyahOemConfirmDialog setTitle(String title) {
        this.title = (title != null) ? title : "";
        if (overlayView != null) {
            TextView tv = overlayView.findViewById(R.id.voyah_confirm_title);
            if (tv != null) {
                tv.setTypeface(VoyahOemTokens.regularTypeface());
                tv.setText(this.title);
            }
        }
        return this;
    }

    public VoyahOemConfirmDialog setMessage(String message) {
        this.message = (message != null) ? message : "";
        if (overlayView != null) {
            TextView tv = overlayView.findViewById(R.id.voyah_confirm_message);
            if (tv != null) {
                tv.setTypeface(VoyahOemTokens.regularTypeface());
                tv.setText(this.message);
            }
        }
        return this;
    }

    public VoyahOemConfirmDialog setSwitch(String label, boolean defaultChecked) {
        this.checkboxLabel = label;
        this.checkboxChecked = defaultChecked;
        applyCheckbox();
        return this;
    }

    public VoyahOemConfirmDialog setCheckbox(String label, boolean defaultChecked) {
        return setSwitch(label, defaultChecked);
    }

    public boolean isSwitchChecked() {
        if (switchView != null) {
            return switchView.isChecked();
        }
        return checkboxChecked;
    }

    public boolean isCheckboxChecked() {
        return isSwitchChecked();
    }

    public VoyahOemConfirmDialog setCancelButton(String label, Runnable onCancel) {
        this.cancelLabel = label;
        this.onCancel = onCancel;
        applyButtons();
        return this;
    }

    public VoyahOemConfirmDialog setConfirmButton(String label, OnConfirmListener onConfirm) {
        this.confirmLabel = label;
        this.onConfirm = onConfirm;
        applyButtons();
        return this;
    }

    public VoyahOemConfirmDialog setOnDismissListener(Runnable onDismiss) {
        this.onDismiss = onDismiss;
        return this;
    }

    public View show(ViewGroup host) {
        if (host == null) return null;
        dismissSilently();
        dismissedOnce = false;

        overlayView = LayoutInflater.from(context).inflate(R.layout.voyah_oem_confirm_dialog, host, false);

        View backdrop = overlayView.findViewById(R.id.voyah_confirm_backdrop);
        View card = overlayView.findViewById(R.id.voyah_confirm_card);
        TextView tvTitle = overlayView.findViewById(R.id.voyah_confirm_title);
        TextView tvMessage = overlayView.findViewById(R.id.voyah_confirm_message);
        switchRowView = overlayView.findViewById(R.id.voyah_confirm_checkbox_row);
        switchView = overlayView.findViewById(R.id.voyah_confirm_checkbox);
        switchLabelView = overlayView.findViewById(R.id.voyah_confirm_checkbox_label);

        if (switchRowView != null) {
            switchRowView.setOnClickListener(v -> {
                if (switchView != null) {
                    v.playSoundEffect(SoundEffectConstants.CLICK);
                    switchView.toggle();
                }
            });
        }

        if (tvTitle != null) {
            tvTitle.setTypeface(VoyahOemTokens.regularTypeface());
            tvTitle.setText(title);
        }
        if (tvMessage != null) {
            tvMessage.setTypeface(VoyahOemTokens.regularTypeface());
            tvMessage.setText(message);
        }
        if (card != null) {
            card.setClickable(true);
            card.setFocusable(true);
        }
        if (backdrop != null) {
            backdrop.setOnClickListener(v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                dismiss();
                if (onCancel != null) {
                    onCancel.run();
                }
            });
        }

        applyCheckbox();
        applyButtons();

        host.addView(overlayView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        return overlayView;
    }

    public void dismiss() {
        if (overlayView == null) return;
        dismissSilently();
        if (!dismissedOnce && onDismiss != null) {
            dismissedOnce = true;
            onDismiss.run();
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
        switchRowView = null;
        switchView = null;
        switchLabelView = null;
    }

    private void applyCheckbox() {
        if (overlayView == null) return;
        if (switchRowView == null) {
            switchRowView = overlayView.findViewById(R.id.voyah_confirm_checkbox_row);
        }
        if (switchView == null) {
            switchView = overlayView.findViewById(R.id.voyah_confirm_checkbox);
        }
        if (switchLabelView == null) {
            switchLabelView = overlayView.findViewById(R.id.voyah_confirm_checkbox_label);
        }
        if (switchRowView == null || switchView == null) return;

        if (switchLabelView != null) {
            switchLabelView.setTypeface(VoyahOemTokens.regularTypeface());
        }
        if (checkboxLabel != null && !checkboxLabel.isEmpty()) {
            switchRowView.setVisibility(View.VISIBLE);
            if (switchLabelView != null) {
                switchLabelView.setText(checkboxLabel);
            }
            switchView.setChecked(checkboxChecked);
        } else {
            switchRowView.setVisibility(View.GONE);
            switchView.setChecked(false);
        }
    }

    private void applyButtons() {
        if (overlayView == null) return;
        Button btnCancel = overlayView.findViewById(R.id.voyah_confirm_btn_cancel);
        Button btnConfirm = overlayView.findViewById(R.id.voyah_confirm_btn_confirm);

        boolean hasCancel = cancelLabel != null && !cancelLabel.isEmpty();
        boolean hasConfirm = confirmLabel != null && !confirmLabel.isEmpty();

        if (btnCancel != null) {
            btnCancel.setTypeface(VoyahOemTokens.regularTypeface());
            btnCancel.setVisibility(hasCancel ? View.VISIBLE : View.GONE);
            btnCancel.setText(hasCancel ? cancelLabel : "");
            if (btnCancel.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) btnCancel.getLayoutParams();
                lp.setMarginEnd(hasConfirm ? VoyahOemTokens.dp2px(context, 16f) : 0);
                btnCancel.setLayoutParams(lp);
            }
            btnCancel.setOnClickListener(hasCancel ? v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                dismiss();
                if (onCancel != null) {
                    onCancel.run();
                }
            } : null);
        }

        if (btnConfirm != null) {
            btnConfirm.setTypeface(VoyahOemTokens.regularTypeface());
            btnConfirm.setVisibility(hasConfirm ? View.VISIBLE : View.GONE);
            btnConfirm.setText(hasConfirm ? confirmLabel : "");
            btnConfirm.setOnClickListener(hasConfirm ? v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                boolean checked = isCheckboxChecked();
                dismiss();
                if (onConfirm != null) {
                    onConfirm.onConfirm(checked);
                }
            } : null);
        }
    }
}
