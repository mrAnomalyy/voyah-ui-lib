package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * Thin horizontal OEM track slider with a solid white circular thumb (zero border)
 * matching the VOYAH full-screen settings apps.
 */
public class VoyahOemTrackSlider extends LinearLayout {

    public interface OnProgressChangedListener {
        void onProgressChanged(int progress, boolean fromUser);
    }

    public interface OnTrackingListener {
        void onStartTrackingTouch(VoyahOemTrackSlider slider);
        void onStopTrackingTouch(VoyahOemTrackSlider slider);
    }

    private static final int COLOR_TRACK_BG = 0x4D878D9D;
    private static final int COLOR_TRACK_PROGRESS = VoyahOemTokens.COLOR_TILE_ACTIVE;
    private static final int COLOR_THUMB = Color.WHITE;
    private static final int COLOR_SIDE_ICON = VoyahOemTokens.COLOR_TEXT_STATUS;

    private LinearLayout topRow;
    private TextView titleView;
    private TextView valueView;

    private LinearLayout bottomRow;
    private ImageView minIconView;
    private TextView minLabelView;
    private SeekBar seekBar;
    private TextView maxLabelView;
    private ImageView maxIconView;

    private int minValue = 0;
    private int maxValue = 100;
    private boolean suppressCallback = false;
    private OnProgressChangedListener progressListener;
    private OnTrackingListener trackingListener;

    public VoyahOemTrackSlider(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemTrackSlider(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemTrackSlider(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(VERTICAL);

        // Top row: optional title (left) + optional value text (right)
        topRow = new LinearLayout(context);
        topRow.setOrientation(HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        topRow.setVisibility(View.GONE);

        titleView = new TextView(context);
        titleView.setTypeface(VoyahOemTokens.regularTypeface());
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        titleView.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
        titleView.setMaxLines(1);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        topRow.addView(titleView, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        valueView = new TextView(context);
        valueView.setTypeface(VoyahOemTokens.regularTypeface());
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        valueView.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
        valueView.setMaxLines(1);
        topRow.addView(valueView, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        LayoutParams topLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        topLp.bottomMargin = VoyahOemTokens.dp2px(context, 10f);
        addView(topRow, topLp);

        // Bottom row: optional min icon/label + SeekBar + optional max label/icon
        bottomRow = new LinearLayout(context);
        bottomRow.setOrientation(HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER_VERTICAL);

        int sideIconSize = VoyahOemTokens.dp2px(context, 24f);
        int sideGap = VoyahOemTokens.dp2px(context, 12f);

        minIconView = new ImageView(context);
        minIconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        minIconView.setColorFilter(COLOR_SIDE_ICON);
        minIconView.setVisibility(View.GONE);
        LayoutParams minIconLp = new LayoutParams(sideIconSize, sideIconSize);
        minIconLp.rightMargin = sideGap;
        bottomRow.addView(minIconView, minIconLp);

        minLabelView = new TextView(context);
        minLabelView.setTypeface(VoyahOemTokens.regularTypeface());
        minLabelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        minLabelView.setTextColor(VoyahOemTokens.COLOR_TEXT_STATUS);
        minLabelView.setVisibility(View.GONE);
        LayoutParams minLabelLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        minLabelLp.rightMargin = sideGap;
        bottomRow.addView(minLabelView, minLabelLp);

        int trackHeight = VoyahOemTokens.dp2px(context, 6f);
        int thumbSize = VoyahOemTokens.dp2px(context, 24f);
        int thumbHalf = thumbSize / 2;

        seekBar = new SeekBar(context);
        seekBar.setSplitTrack(false);
        seekBar.setPadding(thumbHalf, 0, thumbHalf, 0);
        seekBar.setMinimumHeight(VoyahOemTokens.dp2px(context, 36f));
        seekBar.setProgressDrawable(createTrackDrawable(trackHeight));
        seekBar.setThumb(createThumbDrawable(thumbSize));
        seekBar.setThumbOffset(thumbHalf);
        seekBar.setMax(maxValue - minValue);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (!suppressCallback && progressListener != null) {
                    progressListener.onProgressChanged(minValue + progress, fromUser);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
                if (trackingListener != null) {
                    trackingListener.onStartTrackingTouch(VoyahOemTrackSlider.this);
                }
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                if (trackingListener != null) {
                    trackingListener.onStopTrackingTouch(VoyahOemTrackSlider.this);
                }
            }
        });

        bottomRow.addView(seekBar, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        maxLabelView = new TextView(context);
        maxLabelView.setTypeface(VoyahOemTokens.regularTypeface());
        maxLabelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        maxLabelView.setTextColor(VoyahOemTokens.COLOR_TEXT_STATUS);
        maxLabelView.setVisibility(View.GONE);
        LayoutParams maxLabelLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        maxLabelLp.leftMargin = sideGap;
        bottomRow.addView(maxLabelView, maxLabelLp);

        maxIconView = new ImageView(context);
        maxIconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        maxIconView.setColorFilter(COLOR_SIDE_ICON);
        maxIconView.setVisibility(View.GONE);
        LayoutParams maxIconLp = new LayoutParams(sideIconSize, sideIconSize);
        maxIconLp.leftMargin = sideGap;
        bottomRow.addView(maxIconView, maxIconLp);

        addView(bottomRow, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    private Drawable createTrackDrawable(int trackHeight) {
        float radius = trackHeight / 2f;

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(COLOR_TRACK_BG);
        bg.setCornerRadius(radius);

        GradientDrawable progressShape = new GradientDrawable();
        progressShape.setShape(GradientDrawable.RECTANGLE);
        progressShape.setColor(COLOR_TRACK_PROGRESS);
        progressShape.setCornerRadius(radius);
        ClipDrawable progressClip = new ClipDrawable(progressShape, Gravity.START, ClipDrawable.HORIZONTAL);

        LayerDrawable layers = new LayerDrawable(new Drawable[]{bg, progressClip});
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        layers.setLayerGravity(0, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        layers.setLayerGravity(1, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        layers.setLayerHeight(0, trackHeight);
        layers.setLayerHeight(1, trackHeight);
        return layers;
    }

    private Drawable createThumbDrawable(int thumbSize) {
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(COLOR_THUMB);
        thumb.setSize(thumbSize, thumbSize);
        return thumb;
    }

    public void setTitle(CharSequence title) {
        titleView.setText(title != null ? title : "");
        updateTopRowVisibility();
    }

    public void setValueText(CharSequence text) {
        valueView.setText(text != null ? text : "");
        updateTopRowVisibility();
    }

    private void updateTopRowVisibility() {
        boolean hasTitle = !TextUtils.isEmpty(titleView.getText());
        boolean hasValue = !TextUtils.isEmpty(valueView.getText());
        topRow.setVisibility((hasTitle || hasValue) ? View.VISIBLE : View.GONE);
    }

    public void setMinMaxLabels(CharSequence min, CharSequence max) {
        if (!TextUtils.isEmpty(min)) {
            minLabelView.setText(min);
            minLabelView.setVisibility(View.VISIBLE);
        } else {
            minLabelView.setText("");
            minLabelView.setVisibility(View.GONE);
        }

        if (!TextUtils.isEmpty(max)) {
            maxLabelView.setText(max);
            maxLabelView.setVisibility(View.VISIBLE);
        } else {
            maxLabelView.setText("");
            maxLabelView.setVisibility(View.GONE);
        }
    }

    public void setMinMaxIcons(int minIconRes, int maxIconRes) {
        if (minIconRes != 0) {
            minIconView.setImageResource(minIconRes);
            minIconView.setVisibility(View.VISIBLE);
        } else {
            minIconView.setImageDrawable(null);
            minIconView.setVisibility(View.GONE);
        }

        if (maxIconRes != 0) {
            maxIconView.setImageResource(maxIconRes);
            maxIconView.setVisibility(View.VISIBLE);
        } else {
            maxIconView.setImageDrawable(null);
            maxIconView.setVisibility(View.GONE);
        }
    }

    public void setRange(int min, int max) {
        if (max <= min) {
            return;
        }
        int current = getProgress();
        minValue = min;
        maxValue = max;
        suppressCallback = true;
        try {
            seekBar.setMax(maxValue - minValue);
            setProgress(current);
        } finally {
            suppressCallback = false;
        }
    }

    public void setProgress(int progress) {
        int clamped = Math.max(minValue, Math.min(progress, maxValue));
        seekBar.setProgress(clamped - minValue);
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
        return minValue + seekBar.getProgress();
    }

    public void setOnProgressChangedListener(OnProgressChangedListener listener) {
        this.progressListener = listener;
    }

    public void setOnTrackingListener(OnTrackingListener listener) {
        this.trackingListener = listener;
    }

    public SeekBar getSeekBar() {
        return seekBar;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (seekBar != null) {
            seekBar.setEnabled(enabled);
        }
        setAlpha(enabled ? 1f : 0.45f);
    }
}
