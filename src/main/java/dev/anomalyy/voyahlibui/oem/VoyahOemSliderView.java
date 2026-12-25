package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import dev.anomalyy.voyahlibui.R;

/**
 * OEM full-height pill slider widget (brightness / volume) with edit-mode touch shield
 * and remove badge.
 */
public class VoyahOemSliderView extends FrameLayout {

    public interface OnProgressChangedListener {
        void onProgressChanged(int progress, boolean fromUser);
    }

    private SeekBar seekBar;
    private ImageView iconView;
    private TextView labelView;
    private View editTouchShield;
    private View badgeRemove;

    private OnProgressChangedListener progressListener;
    private boolean suppressCallback = false;

    public VoyahOemSliderView(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemSliderView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemSliderView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOemSliderView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        setClipChildren(false);
        setClipToPadding(false);
        LayoutInflater.from(context).inflate(R.layout.voyah_oem_slider, this, true);

        seekBar = findViewById(R.id.voyah_slider_seekbar);
        iconView = findViewById(R.id.voyah_slider_icon);
        labelView = findViewById(R.id.voyah_slider_label);
        editTouchShield = findViewById(R.id.voyah_edit_touch_shield);
        badgeRemove = findViewById(R.id.voyah_badge_remove);

        if (labelView != null) {
            labelView.setTypeface(VoyahOemTokens.regularTypeface());
        }

        if (seekBar != null) {
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                    if (!suppressCallback && progressListener != null) {
                        progressListener.onProgressChanged(progress, fromUser);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar bar) {}

                @Override
                public void onStopTrackingTouch(SeekBar bar) {}
            });
        }
    }

    public void setIcon(int resId) {
        if (iconView == null) return;
        if (resId == 0) {
            iconView.setImageDrawable(null);
        } else {
            iconView.setImageResource(resId);
        }
    }

    public void setIcon(Drawable drawable) {
        if (iconView != null) {
            iconView.setImageDrawable(drawable);
        }
    }

    public void setLabel(String label) {
        if (labelView != null) {
            labelView.setTypeface(VoyahOemTokens.regularTypeface());
            labelView.setText(label != null ? label : "");
        }
    }

    public void setMax(int max) {
        if (seekBar != null && max > 0) {
            seekBar.setMax(max);
        }
    }

    public void setProgress(int progress) {
        if (seekBar != null) {
            int clamped = Math.max(0, Math.min(progress, seekBar.getMax()));
            seekBar.setProgress(clamped);
        }
    }

    public void setProgressSilently(int progress) {
        suppressCallback = true;
        try {
            setProgress(progress);
        } finally {
            suppressCallback = false;
        }
    }

    public int getProgress() {
        return (seekBar != null) ? seekBar.getProgress() : 0;
    }

    public void setOnProgressChangedListener(OnProgressChangedListener listener) {
        this.progressListener = listener;
    }

    public void setEditMode(boolean editMode) {
        if (editTouchShield != null) {
            editTouchShield.setVisibility(editMode ? View.VISIBLE : View.GONE);
        }
        if (badgeRemove != null) {
            badgeRemove.setVisibility(editMode ? View.VISIBLE : View.GONE);
        }
    }

    public void setOnRemoveClickListener(OnClickListener listener) {
        if (badgeRemove != null) {
            badgeRemove.setOnClickListener(listener);
        }
    }

    public SeekBar getSeekBar() {
        return seekBar;
    }

    public View getRemoveBadge() {
        return badgeRemove;
    }
}
