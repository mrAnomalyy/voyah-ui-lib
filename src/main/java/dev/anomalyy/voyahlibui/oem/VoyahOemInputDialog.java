package dev.anomalyy.voyahlibui.oem;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

/**
 * Builder-style OEM input dialog wrapping {@link VoyahOemConfirmDialog} with a styled
 * single-line {@link EditText} (#802C323E background, 16dp corners, 22sp Regular text).
 */
public class VoyahOemInputDialog {

    public interface OnInputConfirmListener {
        void onConfirm(String text);
    }

    private final VoyahOemConfirmDialog confirmDialog;
    private final EditText editText;

    public VoyahOemInputDialog(Context context) {
        this.confirmDialog = new VoyahOemConfirmDialog(context);
        this.editText = new EditText(context);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(VoyahOemTokens.COLOR_TILE_BG);
        bg.setCornerRadius(VoyahOemTokens.dp2px(context, 16f));

        int hPad = VoyahOemTokens.dp2px(context, 16f);
        int vPad = VoyahOemTokens.dp2px(context, 14f);

        editText.setBackground(bg);
        editText.setTypeface(VoyahOemTokens.regularTypeface());
        editText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        editText.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
        editText.setHintTextColor(VoyahOemTokens.COLOR_TEXT_STATUS);
        editText.setSingleLine(true);
        editText.setPadding(hPad, vPad, hPad, vPad);

        confirmDialog.setContentView(editText);
    }

    public VoyahOemInputDialog setTitle(String title) {
        confirmDialog.setTitle(title);
        return this;
    }

    public VoyahOemInputDialog setMessage(String message) {
        confirmDialog.setMessage(message);
        return this;
    }

    public VoyahOemInputDialog setHint(String hint) {
        editText.setHint(hint != null ? hint : "");
        return this;
    }

    public VoyahOemInputDialog setText(String text) {
        String safe = text != null ? text : "";
        editText.setText(safe);
        editText.setSelection(safe.length());
        return this;
    }

    public VoyahOemInputDialog setInputType(int inputType) {
        editText.setInputType(inputType);
        return this;
    }

    public VoyahOemInputDialog setCancelable(boolean cancelable) {
        confirmDialog.setCancelable(cancelable);
        return this;
    }

    public VoyahOemInputDialog setCancelButton(String label, Runnable onCancel) {
        confirmDialog.setCancelButton(label, onCancel);
        return this;
    }

    public VoyahOemInputDialog setConfirmButton(String label, OnInputConfirmListener onConfirm) {
        confirmDialog.setConfirmButton(label, checkboxChecked -> {
            if (onConfirm != null) {
                onConfirm.onConfirm(getText());
            }
        });
        return this;
    }

    public VoyahOemInputDialog setOnDismissListener(Runnable onDismiss) {
        confirmDialog.setOnDismissListener(onDismiss);
        return this;
    }

    public String getText() {
        Editable text = editText.getText();
        return text != null ? text.toString() : "";
    }

    public EditText getEditText() {
        return editText;
    }

    public View show(ViewGroup host) {
        View view = confirmDialog.show(host);
        focusAndMoveCursorToEnd();
        return view;
    }

    public Dialog showAsDialog() {
        Dialog dialog = confirmDialog.showAsDialog();
        focusAndMoveCursorToEnd();
        return dialog;
    }

    public void dismiss() {
        confirmDialog.dismiss();
    }

    public boolean isShowing() {
        return confirmDialog.isShowing();
    }

    private void focusAndMoveCursorToEnd() {
        editText.post(() -> {
            editText.requestFocus();
            Editable text = editText.getText();
            if (text != null) {
                editText.setSelection(text.length());
            }
        });
    }
}
