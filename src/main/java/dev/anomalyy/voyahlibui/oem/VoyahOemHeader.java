package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.anomalyy.voyahlibui.R;

/**
 * Pure Android OEM navigation header: optional leading back button (48dp touch target),
 * 30sp Regular primary title, and optional trailing slot view.
 */
public class VoyahOemHeader extends LinearLayout {

    private ImageButton backButton;
    private TextView titleView;
    private FrameLayout endContainer;

    public VoyahOemHeader(Context context) {
        this(context, null);
    }

    public VoyahOemHeader(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VoyahOemHeader(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setMinimumHeight(VoyahOemTokens.dp2px(context, 72f));
        int hPad = VoyahOemTokens.dp2px(context, 24f);
        setPadding(hPad, 0, hPad, 0);

        // Leading back button (48dp x 48dp touch target, 12dp icon padding)
        backButton = new ImageButton(context);
        int btnSize = VoyahOemTokens.dp2px(context, 48f);
        int btnPad = VoyahOemTokens.dp2px(context, 12f);
        backButton.setPadding(btnPad, btnPad, btnPad, btnPad);
        backButton.setImageResource(R.drawable.voyah_ic_back_oem);
        backButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        backButton.setBackground(createBackButtonBackground());
        backButton.setContentDescription("Back");
        backButton.setVisibility(View.VISIBLE);
        LayoutParams backLp = new LayoutParams(btnSize, btnSize);
        addView(backButton, backLp);

        // Title (30sp Regular, single line, weight 1)
        titleView = new TextView(context);
        titleView.setTypeface(VoyahOemTokens.regularTypeface());
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30f);
        titleView.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
        titleView.setMaxLines(1);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setGravity(Gravity.CENTER_VERTICAL);
        LayoutParams titleLp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        titleLp.setMarginStart(VoyahOemTokens.dp2px(context, 8f));
        addView(titleView, titleLp);

        // Optional trailing slot
        endContainer = new FrameLayout(context);
        endContainer.setVisibility(View.GONE);
        LayoutParams endLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        addView(endContainer, endLp);
    }

    private StateListDrawable createBackButtonBackground() {
        GradientDrawable pressed = new GradientDrawable();
        pressed.setShape(GradientDrawable.OVAL);
        pressed.setColor(0x22FFFFFF);

        GradientDrawable normal = new GradientDrawable();
        normal.setShape(GradientDrawable.OVAL);
        normal.setColor(Color.TRANSPARENT);

        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[0], normal);
        return states;
    }

    public void setTitle(CharSequence title) {
        if (titleView != null) {
            titleView.setText(title != null ? title : "");
        }
    }

    public void setShowBackButton(boolean show) {
        if (backButton != null) {
            backButton.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    public void setOnBackClickListener(OnClickListener listener) {
        if (backButton != null) {
            backButton.setOnClickListener(listener);
        }
    }

    public void setEndView(View view) {
        if (endContainer == null) return;
        endContainer.removeAllViews();
        if (view != null) {
            endContainer.addView(view);
            endContainer.setVisibility(View.VISIBLE);
        } else {
            endContainer.setVisibility(View.GONE);
        }
    }
}
