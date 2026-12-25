package dev.anomalyy.voyahuilib.oem;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import dev.anomalyy.voyahuilib.R;

/**
 * OEM control-panel tile widget supporting active/inactive states, 1-line or 2-line
 * title+subtitle formatting, edit-mode remove/add badges, and compact palette mode.
 */
public class VoyahOemTileView extends FrameLayout {

    private View rootContainer;
    private ImageView iconView;
    private TextView titleView;
    private View badgeRemove;
    private View badgeAdd;

    private String titleText = "";
    private String subtitleText = "";
    private boolean active = false;
    private boolean paletteMode = false;

    private int defaultRootWidth = ViewGroup.LayoutParams.MATCH_PARENT;
    private int defaultRootHeight = ViewGroup.LayoutParams.MATCH_PARENT;

    // Captured default dimensions/margins to cleanly restore when exiting palette mode
    private int defaultIconWidth = ViewGroup.LayoutParams.WRAP_CONTENT;
    private int defaultIconHeight = ViewGroup.LayoutParams.WRAP_CONTENT;
    private int defaultIconMarginStart = 0;
    private int defaultTitleWidth = ViewGroup.LayoutParams.WRAP_CONTENT;
    private int defaultTitleMarginStart = 0;
    private int defaultTitleMarginEnd = 0;
    private int defaultTitleMaxLines = 3;

    public VoyahOemTileView(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemTileView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemTileView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOemTileView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        setClipChildren(false);
        setClipToPadding(false);
        LayoutInflater.from(context).inflate(R.layout.voyah_oem_tile, this, true);

        rootContainer = findViewById(R.id.voyah_tile_root);
        if (rootContainer != null && rootContainer.getLayoutParams() != null) {
            defaultRootWidth = rootContainer.getLayoutParams().width;
            defaultRootHeight = rootContainer.getLayoutParams().height;
        }
        iconView = findViewById(R.id.voyah_tile_icon);
        titleView = findViewById(R.id.voyah_tile_title);
        badgeRemove = findViewById(R.id.voyah_badge_remove);
        badgeAdd = findViewById(R.id.voyah_badge_add);

        if (iconView != null && iconView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) iconView.getLayoutParams();
            defaultIconWidth = lp.width;
            defaultIconHeight = lp.height;
            defaultIconMarginStart = lp.getMarginStart();
        }
        if (titleView != null) {
            titleView.setTypeface(VoyahOemTokens.regularTypeface());
            defaultTitleMaxLines = titleView.getMaxLines();
            if (titleView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) titleView.getLayoutParams();
                defaultTitleWidth = lp.width;
                defaultTitleMarginStart = lp.getMarginStart();
                defaultTitleMarginEnd = lp.getMarginEnd();
            }
        }
        applyBackgroundState();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (rootContainer != null && rootContainer.getLayoutParams() != null) {
            ViewGroup.LayoutParams lp = rootContainer.getLayoutParams();
            int targetW = (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY)
                    ? ViewGroup.LayoutParams.MATCH_PARENT
                    : defaultRootWidth;
            int targetH = (MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY)
                    ? ViewGroup.LayoutParams.MATCH_PARENT
                    : defaultRootHeight;
            lp.width = targetW;
            lp.height = targetH;
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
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

    public void setTitle(String title) {
        this.titleText = (title != null) ? title : "";
        applyTitleAndSubtitle();
    }

    public void setSubtitle(String subtitle) {
        this.subtitleText = (subtitle != null) ? subtitle : "";
        applyTitleAndSubtitle();
    }

    public void setTitleAndSubtitle(String title, String subtitle) {
        this.titleText = (title != null) ? title : "";
        this.subtitleText = (subtitle != null) ? subtitle : "";
        applyTitleAndSubtitle();
    }

    public void setActive(boolean active) {
        this.active = active;
        applyBackgroundState();
    }

    public boolean isActive() {
        return active;
    }

    public void setEditBadges(boolean showRemove, boolean showAdd) {
        if (badgeRemove != null) {
            badgeRemove.setVisibility(showRemove ? View.VISIBLE : View.GONE);
        }
        if (badgeAdd != null) {
            badgeAdd.setVisibility(showAdd ? View.VISIBLE : View.GONE);
        }
    }

    public void setBadgeClickListeners(OnClickListener onRemoveClick, OnClickListener onAddClick) {
        if (badgeRemove != null) {
            badgeRemove.setOnClickListener(onRemoveClick);
        }
        if (badgeAdd != null) {
            badgeAdd.setOnClickListener(onAddClick);
        }
    }

    public void setPaletteMode(boolean paletteMode) {
        this.paletteMode = paletteMode;
        applyBackgroundState();
        applyPaletteGeometry();
        applyTitleAndSubtitle();
    }

    public boolean isPaletteMode() {
        return paletteMode;
    }

    public ImageView getIconView() {
        return iconView;
    }

    public TextView getTitleView() {
        return titleView;
    }

    public View getRemoveBadge() {
        return badgeRemove;
    }

    public View getAddBadge() {
        return badgeAdd;
    }

    private void applyBackgroundState() {
        View target = (rootContainer != null) ? rootContainer : this;
        target.setBackgroundResource((!paletteMode && active)
                ? R.drawable.voyah_oem_tile_bg_active
                : R.drawable.voyah_oem_tile_bg);
    }

    private void applyPaletteGeometry() {
        Context ctx = getContext();
        if (iconView != null && iconView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) iconView.getLayoutParams();
            if (paletteMode) {
                lp.width = VoyahOemTokens.dp2px(ctx, 32f);
                lp.height = VoyahOemTokens.dp2px(ctx, 32f);
                lp.setMarginStart(VoyahOemTokens.dp2px(ctx, 16f));
            } else {
                lp.width = defaultIconWidth;
                lp.height = defaultIconHeight;
                lp.setMarginStart(defaultIconMarginStart);
            }
            iconView.setLayoutParams(lp);
        }
        if (titleView != null && titleView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) titleView.getLayoutParams();
            if (paletteMode) {
                titleView.setMaxLines(3);
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                lp.setMarginStart(VoyahOemTokens.dp2px(ctx, 56f));
                lp.setMarginEnd(VoyahOemTokens.dp2px(ctx, 38f));
            } else {
                titleView.setMaxLines(defaultTitleMaxLines);
                lp.width = defaultTitleWidth;
                lp.setMarginStart(defaultTitleMarginStart);
                lp.setMarginEnd(defaultTitleMarginEnd);
            }
            titleView.setLayoutParams(lp);
        }
    }

    private void applyTitleAndSubtitle() {
        if (titleView == null) return;
        titleView.setTypeface(VoyahOemTokens.regularTypeface());
        boolean hasSub = subtitleText != null && !subtitleText.isEmpty();

        if (paletteMode) {
            String combined = hasSub ? (titleText + "\n" + subtitleText) : titleText;
            titleView.setText(combined);
            titleView.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, hasSub ? 16f : 19f);
        } else if (hasSub) {
            String text = titleText + "\n" + subtitleText;
            SpannableString span = new SpannableString(text);
            int split = titleText.length();
            span.setSpan(new AbsoluteSizeSpan(22, true), 0, split, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            span.setSpan(new ForegroundColorSpan(VoyahOemTokens.COLOR_TEXT_PRIMARY),
                    0, split, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            span.setSpan(new AbsoluteSizeSpan(18, true), split + 1, text.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            span.setSpan(new ForegroundColorSpan(VoyahOemTokens.COLOR_TEXT_SECONDARY),
                    split + 1, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            titleView.setText(span);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VoyahOemTokens.TEXT_SIZE_TITLE_SP);
        } else {
            titleView.setText(titleText);
            titleView.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VoyahOemTokens.TEXT_SIZE_TILE_SP);
        }
    }
}
