package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import dev.anomalyy.voyahlibui.R;

/**
 * OEM driving assistant / feature card with a rounded zero-stroke dark slate surface.
 *
 * <p>Layout structure:
 * <ul>
 *     <li>Top-left: OEM {@link Switch}, title, and optional mini badge icon.</li>
 *     <li>Top-right: optional clickable info button ({@code voyah_ic_info_oem}).</li>
 *     <li>Center: illustration {@link ImageView} scaled with {@link ImageView.ScaleType#CENTER_INSIDE}.</li>
 *     <li>Bottom-left: optional clickable settings gear button ({@code voyah_ic_settings_gear}).</li>
 * </ul>
 */
public class VoyahOemFeatureCard extends FrameLayout {

    public interface OnCheckedChangeListener {
        void onCheckedChanged(VoyahOemFeatureCard card, boolean isChecked);
    }

    private Switch switchView;
    private TextView titleView;
    private ImageView badgeView;
    private ImageView infoButton;
    private ImageView illustrationView;
    private ImageView settingsButton;

    private boolean suppressListener = false;
    private OnCheckedChangeListener checkedChangeListener;

    public VoyahOemFeatureCard(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemFeatureCard(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemFeatureCard(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOemFeatureCard(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(VoyahOemTokens.COLOR_TILE_BG);
        bg.setCornerRadius(VoyahOemTokens.dp2px(context, VoyahOemTokens.RADIUS_TILE_DP));
        setBackground(bg);

        int pad = VoyahOemTokens.dp2px(context, 20);
        setPadding(pad, pad, pad, pad);

        Typeface regular = VoyahOemTokens.regularTypeface();

        // Center illustration
        illustrationView = new ImageView(context);
        illustrationView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        illustrationView.setVisibility(View.GONE);
        FrameLayout.LayoutParams illusLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
        );
        illusLp.topMargin = VoyahOemTokens.dp2px(context, 52);
        illusLp.bottomMargin = VoyahOemTokens.dp2px(context, 12);
        addView(illustrationView, illusLp);

        // Top bar
        LinearLayout topBar = new LinearLayout(context);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        switchView = new Switch(context);
        switchView.setTrackResource(R.drawable.voyah_oem_switch_track);
        switchView.setThumbResource(R.drawable.voyah_oem_switch_thumb);
        switchView.setShowText(false);
        switchView.setText("");
        switchView.setMinWidth(0);
        switchView.setMinimumWidth(0);
        switchView.setSwitchMinWidth(VoyahOemTokens.dp2px(context, 72));
        switchView.setBackground(null);
        switchView.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!suppressListener && checkedChangeListener != null) {
                checkedChangeListener.onCheckedChanged(VoyahOemFeatureCard.this, isChecked);
            }
        });
        topBar.addView(switchView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout titleGroup = new LinearLayout(context);
        titleGroup.setOrientation(LinearLayout.HORIZONTAL);
        titleGroup.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams titleGroupLp = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );
        titleGroupLp.setMarginStart(VoyahOemTokens.dp2px(context, 14));

        titleView = new TextView(context);
        titleView.setTypeface(regular);
        titleView.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VoyahOemTokens.TEXT_SIZE_TITLE_SP);
        titleView.setIncludeFontPadding(false);
        titleView.setMaxLines(2);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleGroup.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                0f
        ));

        badgeView = new ImageView(context);
        badgeView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        badgeView.setVisibility(View.GONE);
        int badgeSize = VoyahOemTokens.dp2px(context, 22);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(badgeSize, badgeSize);
        badgeLp.setMarginStart(VoyahOemTokens.dp2px(context, 8));
        titleGroup.addView(badgeView, badgeLp);

        topBar.addView(titleGroup, titleGroupLp);

        infoButton = new ImageView(context);
        infoButton.setImageResource(R.drawable.voyah_ic_info_oem);
        infoButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        infoButton.setClickable(true);
        infoButton.setFocusable(true);
        infoButton.setVisibility(View.GONE);
        int actionSize = VoyahOemTokens.dp2px(context, 36);
        int actionPad = VoyahOemTokens.dp2px(context, 6);
        infoButton.setPadding(actionPad, actionPad, actionPad, actionPad);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(actionSize, actionSize);
        infoLp.setMarginStart(VoyahOemTokens.dp2px(context, 8));
        topBar.addView(infoButton, infoLp);

        addView(topBar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START
        ));

        // Bottom-left settings button
        settingsButton = new ImageView(context);
        settingsButton.setImageResource(R.drawable.voyah_ic_settings_gear);
        settingsButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        settingsButton.setClickable(true);
        settingsButton.setFocusable(true);
        settingsButton.setVisibility(View.GONE);
        int gearSize = VoyahOemTokens.dp2px(context, 40);
        int gearPad = VoyahOemTokens.dp2px(context, 8);
        settingsButton.setPadding(gearPad, gearPad, gearPad, gearPad);
        FrameLayout.LayoutParams gearLp = new FrameLayout.LayoutParams(
                gearSize,
                gearSize,
                Gravity.BOTTOM | Gravity.START
        );
        addView(settingsButton, gearLp);
    }

    public void setTitle(CharSequence title) {
        if (titleView != null) {
            titleView.setText(title == null ? "" : title);
        }
    }

    public void setBadgeIcon(int iconRes) {
        if (badgeView == null) {
            return;
        }
        if (iconRes == 0) {
            badgeView.setImageDrawable(null);
            badgeView.setVisibility(View.GONE);
        } else {
            badgeView.setImageResource(iconRes);
            badgeView.setVisibility(View.VISIBLE);
        }
    }

    public void setIllustration(int iconRes) {
        if (illustrationView == null) {
            return;
        }
        if (iconRes == 0) {
            illustrationView.setImageDrawable(null);
            illustrationView.setVisibility(View.GONE);
        } else {
            illustrationView.setImageResource(iconRes);
            illustrationView.setVisibility(View.VISIBLE);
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

    public void setShowSettings(boolean show) {
        if (settingsButton != null) {
            settingsButton.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    public void setShowInfo(boolean show) {
        if (infoButton != null) {
            infoButton.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.checkedChangeListener = listener;
    }

    public void setOnInfoClickListener(OnClickListener listener) {
        if (infoButton != null) {
            infoButton.setOnClickListener(listener);
        }
    }

    public void setOnSettingsClickListener(OnClickListener listener) {
        if (settingsButton != null) {
            settingsButton.setOnClickListener(listener);
        }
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
        if (infoButton != null) {
            infoButton.setEnabled(enabled);
        }
        if (settingsButton != null) {
            settingsButton.setEnabled(enabled);
        }
    }
}
