package dev.anomalyy.voyahlibui.oled;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.SoundEffectConstants;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import dev.anomalyy.voyahlibui.R;

/**
 * True-black OLED companion settings row with title, optional subtitle, and Switch.
 * Tapping anywhere on the row toggles the Switch.
 */
public class VoyahOledToggleRow extends FrameLayout {

    public interface OnCheckedChangeListener {
        void onCheckedChanged(VoyahOledToggleRow row, boolean isChecked);
    }

    private View rowRoot;
    private ImageView iconView;
    private TextView titleView;
    private TextView subtitleView;
    private TextView valueView;
    private Switch switchView;

    private OnCheckedChangeListener listener;
    private boolean suppressCallback = false;

    public VoyahOledToggleRow(Context context) {
        super(context);
        init(context);
    }

    public VoyahOledToggleRow(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOledToggleRow(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOledToggleRow(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.voyah_oled_toggle_row, this, true);

        rowRoot = findViewById(R.id.voyah_oled_row_root);
        iconView = findViewById(R.id.voyah_oled_row_icon);
        titleView = findViewById(R.id.voyah_oled_row_title);
        subtitleView = findViewById(R.id.voyah_oled_row_subtitle);
        valueView = findViewById(R.id.voyah_oled_row_value);
        switchView = findViewById(R.id.voyah_oled_row_switch);

        View clickTarget = (rowRoot != null) ? rowRoot : this;
        clickTarget.setClickable(true);
        clickTarget.setFocusable(true);
        clickTarget.setOnClickListener(v -> {
            if (!isEnabled() || switchView == null) return;
            v.playSoundEffect(SoundEffectConstants.CLICK);
            switchView.toggle();
        });

        if (switchView != null) {
            switchView.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (!suppressCallback && listener != null) {
                    listener.onCheckedChanged(VoyahOledToggleRow.this, isChecked);
                }
            });
        }
    }

    public void setIconDrawable(Drawable drawable) {
        if (iconView == null) return;
        if (drawable != null) {
            iconView.setImageDrawable(drawable);
            iconView.setVisibility(View.VISIBLE);
        } else {
            iconView.setImageDrawable(null);
            iconView.setVisibility(View.GONE);
        }
    }

    public void setIconRes(int resId) {
        if (iconView == null) return;
        if (resId != 0) {
            iconView.setImageResource(resId);
            iconView.setVisibility(View.VISIBLE);
        } else {
            iconView.setImageDrawable(null);
            iconView.setVisibility(View.GONE);
        }
    }

    public void setValueText(CharSequence text) {
        if (valueView == null) return;
        if (!TextUtils.isEmpty(text)) {
            valueView.setText(text);
            valueView.setVisibility(View.VISIBLE);
        } else {
            valueView.setText("");
            valueView.setVisibility(View.GONE);
        }
    }

    public void setTitle(String title) {
        if (titleView != null) {
            titleView.setText(title != null ? title : "");
        }
    }

    public void setSubtitle(String subtitle) {
        if (subtitleView == null) return;
        if (subtitle != null && !subtitle.isEmpty()) {
            subtitleView.setText(subtitle);
            subtitleView.setVisibility(View.VISIBLE);
        } else {
            subtitleView.setText("");
            subtitleView.setVisibility(View.GONE);
        }
    }

    public void setChecked(boolean checked) {
        if (switchView != null) {
            switchView.setChecked(checked);
        }
    }

    public void setCheckedSilently(boolean checked) {
        suppressCallback = true;
        try {
            if (switchView != null) {
                switchView.setChecked(checked);
            }
        } finally {
            suppressCallback = false;
        }
    }

    public boolean isChecked() {
        return switchView != null && switchView.isChecked();
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.listener = listener;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (rowRoot != null) {
            rowRoot.setEnabled(enabled);
        }
        if (switchView != null) {
            switchView.setEnabled(enabled);
        }
        setAlpha(enabled ? 1.0f : 0.45f);
    }

    public Switch getSwitchView() {
        return switchView;
    }
}
