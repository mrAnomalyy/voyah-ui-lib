package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Nested rounded OEM KPI summary container matching the VOYAH energy stats card
 * (#FF14181E background, 18dp radius, zero stroke, 2-4 equal-weight metric columns
 * with optional subtle vertical hairline dividers).
 */
public class VoyahOemMetricSummaryView extends LinearLayout {

    private static final int COLOR_CONTAINER_BG = 0xFF14181E;
    private static final int COLOR_DIVIDER = 0x1FFFFFFF;
    private static final float RADIUS_CONTAINER_DP = 18f;
    private static final float TEXT_SIZE_VALUE_SP = 36f;

    public static final class Metric {
        public final String value;
        public final String unit;

        public Metric(String value, String unit) {
            this.value = (value != null) ? value : "";
            this.unit = (unit != null) ? unit : "";
        }
    }

    private final List<Metric> metrics = new ArrayList<>();
    private boolean showDividers = true;

    public VoyahOemMetricSummaryView(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemMetricSummaryView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemMetricSummaryView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOemMetricSummaryView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);

        int padH = VoyahOemTokens.dp2px(context, 12f);
        int padV = VoyahOemTokens.dp2px(context, 20f);
        setPadding(padH, padV, padH, padV);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(COLOR_CONTAINER_BG);
        bg.setCornerRadius(VoyahOemTokens.dp2px(context, RADIUS_CONTAINER_DP));
        setBackground(bg);
    }

    public void setMetrics(List<Metric> newMetrics) {
        metrics.clear();
        if (newMetrics != null) {
            for (Metric metric : newMetrics) {
                if (metric != null) {
                    metrics.add(metric);
                }
            }
        }
        rebuildColumns();
    }

    public void setShowDividers(boolean show) {
        if (this.showDividers == show) {
            return;
        }
        this.showDividers = show;
        rebuildColumns();
    }

    private void rebuildColumns() {
        removeAllViews();
        if (metrics.isEmpty()) {
            return;
        }

        Context context = getContext();
        int colPadH = VoyahOemTokens.dp2px(context, 8f);
        int unitTopMargin = VoyahOemTokens.dp2px(context, 6f);
        int dividerW = Math.max(1, VoyahOemTokens.dp2px(context, 1f));
        int dividerH = VoyahOemTokens.dp2px(context, 44f);

        for (int i = 0; i < metrics.size(); i++) {
            if (showDividers && i > 0) {
                View divider = new View(context);
                divider.setBackgroundColor(COLOR_DIVIDER);
                LayoutParams dlp = new LayoutParams(dividerW, dividerH);
                dlp.gravity = Gravity.CENTER_VERTICAL;
                addView(divider, dlp);
            }

            Metric metric = metrics.get(i);
            LinearLayout column = new LinearLayout(context);
            column.setOrientation(VERTICAL);
            column.setGravity(Gravity.CENTER_HORIZONTAL);
            column.setPadding(colPadH, 0, colPadH, 0);

            TextView valueView = new TextView(context);
            valueView.setText(metric.value);
            valueView.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
            valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, TEXT_SIZE_VALUE_SP);
            valueView.setTypeface(VoyahOemTokens.regularTypeface());
            valueView.setIncludeFontPadding(false);
            valueView.setGravity(Gravity.CENTER_HORIZONTAL);
            valueView.setMaxLines(1);
            valueView.setEllipsize(TextUtils.TruncateAt.END);
            column.addView(valueView, new LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

            TextView unitView = new TextView(context);
            unitView.setText(metric.unit);
            unitView.setTextColor(VoyahOemTokens.COLOR_TEXT_STATUS);
            unitView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VoyahOemTokens.TEXT_SIZE_SUBTITLE_SP);
            unitView.setTypeface(VoyahOemTokens.regularTypeface());
            unitView.setIncludeFontPadding(false);
            unitView.setGravity(Gravity.CENTER_HORIZONTAL);
            unitView.setMaxLines(1);
            unitView.setEllipsize(TextUtils.TruncateAt.END);
            unitView.setVisibility(metric.unit.isEmpty() ? GONE : VISIBLE);
            LayoutParams ulp = new LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            ulp.topMargin = unitTopMargin;
            column.addView(unitView, ulp);

            LayoutParams clp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            clp.gravity = Gravity.CENTER_VERTICAL;
            addView(column, clp);
        }
    }
}
