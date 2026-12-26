package dev.anomalyy.voyahlibui.oem;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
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
    private View customView = null;
    private boolean cancelable = true;

    private String cancelLabel = null;
    private Runnable onCancel = null;
    private String confirmLabel = null;
    private OnConfirmListener onConfirm = null;
    private Runnable onDismiss = null;

    private View overlayView;
    private Dialog dialog;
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
        applyMessage();
        return this;
    }

    public VoyahOemConfirmDialog setContentView(View customView) {
        this.customView = customView;
        applyCustomView();
        applyMessage();
        return this;
    }

    public VoyahOemConfirmDialog setCancelable(boolean cancelable) {
        this.cancelable = cancelable;
        if (dialog != null) {
            dialog.setCancelable(cancelable);
            dialog.setCanceledOnTouchOutside(cancelable);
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

        overlayView = inflateAndBind(host);

        host.addView(overlayView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        return overlayView;
    }

    public Dialog showAsDialog() {
        dismissSilently();
        dismissedOnce = false;

        Dialog d = new Dialog(context);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(cancelable);
        d.setCanceledOnTouchOutside(cancelable);

        FrameLayout root = new FrameLayout(context);
        overlayView = inflateAndBind(root);
        root.addView(overlayView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        d.setContentView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        Window window = d.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        d.setOnCancelListener(dlg -> {
            if (onCancel != null) {
                onCancel.run();
            }
        });
        d.setOnDismissListener(dlg -> {
            if (this.dialog == dlg) {
                this.dialog = null;
                clearOverlayRefs();
                notifyDismissOnce();
            }
        });

        this.dialog = d;
        d.show();
        return d;
    }

    private View inflateAndBind(ViewGroup parent) {
        View root = LayoutInflater.from(context).inflate(R.layout.voyah_oem_confirm_dialog, parent, false);

        View backdrop = root.findViewById(R.id.voyah_confirm_backdrop);
        View card = root.findViewById(R.id.voyah_confirm_card);
        TextView tvTitle = root.findViewById(R.id.voyah_confirm_title);
        switchRowView = root.findViewById(R.id.voyah_confirm_checkbox_row);
        switchView = root.findViewById(R.id.voyah_confirm_checkbox);
        switchLabelView = root.findViewById(R.id.voyah_confirm_checkbox_label);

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
        if (card != null) {
            card.setClickable(true);
            card.setFocusable(true);
        }
        if (backdrop != null) {
            backdrop.setOnClickListener(v -> {
                if (!cancelable) return;
                v.playSoundEffect(SoundEffectConstants.CLICK);
                dismiss();
                if (onCancel != null) {
                    onCancel.run();
                }
            });
        }

        overlayView = root;
        applyMessage();
        applyCustomView();
        applyCheckbox();
        applyButtons();

        return root;
    }

    public void dismiss() {
        if (dialog != null) {
            Dialog d = dialog;
            if (d.isShowing()) {
                d.dismiss();
            } else {
                dialog = null;
                clearOverlayRefs();
                notifyDismissOnce();
            }
            return;
        }
        if (overlayView == null) return;
        dismissSilently();
        notifyDismissOnce();
    }

    public boolean isShowing() {
        if (dialog != null && dialog.isShowing()) {
            return true;
        }
        return overlayView != null && overlayView.getParent() != null;
    }

    public View getOverlayView() {
        return overlayView;
    }

    private void notifyDismissOnce() {
        if (!dismissedOnce && onDismiss != null) {
            dismissedOnce = true;
            onDismiss.run();
        }
    }

    private void dismissSilently() {
        if (dialog != null) {
            Dialog d = dialog;
            dialog = null;
            d.setOnDismissListener(null);
            d.setOnCancelListener(null);
            if (d.isShowing()) {
                d.dismiss();
            }
        }
        clearOverlayRefs();
    }

    private void clearOverlayRefs() {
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

    private void applyMessage() {
        if (overlayView == null) return;
        TextView tv = overlayView.findViewById(R.id.voyah_confirm_message);
        if (tv == null) return;
        tv.setTypeface(VoyahOemTokens.regularTypeface());
        if (message.isEmpty() && customView != null) {
            tv.setText("");
            tv.setVisibility(View.GONE);
        } else {
            tv.setText(message);
            tv.setVisibility(View.VISIBLE);
        }
    }

    private void applyCustomView() {
        if (overlayView == null) return;
        FrameLayout container = overlayView.findViewById(R.id.voyah_confirm_custom_container);
        if (container == null) return;
        container.removeAllViews();
        if (customView != null) {
            if (customView.getParent() instanceof ViewGroup) {
                ((ViewGroup) customView.getParent()).removeView(customView);
            }
            container.addView(customView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            container.setVisibility(View.VISIBLE);
        } else {
            container.setVisibility(View.GONE);
        }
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
