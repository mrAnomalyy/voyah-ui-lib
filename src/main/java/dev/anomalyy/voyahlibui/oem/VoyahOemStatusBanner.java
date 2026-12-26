package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.anomalyy.voyahlibui.R;

/**
 * Compact OEM status line / banner with an optional clickable info icon on the right.
 * Supports plain inline mode (default) and a subtle rounded card mode (zero stroke).
 */
public class VoyahOemStatusBanner extends LinearLayout {

    private static final float CARD_RADIUS_DP = 16f;

    private TextView textView;
    private ImageView infoView;
    private boolean showInfo = false;
    private boolean cardStyle = false;

    public VoyahOemStatusBanner(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemStatusBanner(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemStatusBanner(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOemStatusBanner(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);

        textView = new TextView(context);
        textView.setTextColor(VoyahOemTokens.COLOR_TEXT_STATUS);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VoyahOemTokens.TEXT_SIZE_SUBTITLE_SP);
        textView.setTypeface(VoyahOemTokens.regularTypeface());
        textView.setIncludeFontPadding(false);
        textView.setMaxLines(2);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        addView(textView, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        infoView = new ImageView(context);
        infoView.setImageResource(R.drawable.voyah_ic_info_oem);
        infoView.setImageTintList(ColorStateList.valueOf(VoyahOemTokens.COLOR_TEXT_STATUS));
        infoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        infoView.setClickable(true);
        infoView.setFocusable(true);
        int iconPad = VoyahOemTokens.dp2px(context, 6f);
        infoView.setPadding(iconPad, iconPad, iconPad, iconPad);
        int iconSize = VoyahOemTokens.dp2px(context, 36f);
        LayoutParams ilp = new LayoutParams(iconSize, iconSize);
        ilp.setMarginStart(VoyahOemTokens.dp2px(context, 8f));
        infoView.setVisibility(GONE);
        addView(infoView, ilp);

        applyCardStyle();
    }

    public void setText(CharSequence text) {
        textView.setText(text != null ? text : "");
    }

    public void setShowInfo(boolean show) {
        this.showInfo = show;
        infoView.setVisibility(show ? VISIBLE : GONE);
    }

    public void setCardStyle(boolean card) {
        if (this.cardStyle == card) {
            return;
        }
        this.cardStyle = card;
        applyCardStyle();
    }

    public void setOnInfoClickListener(OnClickListener listener) {
        infoView.setOnClickListener(listener);
    }

    private void applyCardStyle() {
        Context context = getContext();
        if (cardStyle) {
            int padH = VoyahOemTokens.dp2px(context, 20f);
            int padV = VoyahOemTokens.dp2px(context, 14f);
            setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setColor(VoyahOemTokens.COLOR_TILE_BG);
            bg.setCornerRadius(VoyahOemTokens.dp2px(context, CARD_RADIUS_DP));
            setBackground(bg);
        } else {
            int padV = VoyahOemTokens.dp2px(context, 4f);
            setPadding(0, padV, 0, padV);
            setBackground(null);
        }
    }
}
