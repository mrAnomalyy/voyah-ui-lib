package dev.anomalyy.voyahlibui.oem;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Top horizontal underline tab bar matching the VOYAH OEM full-screen settings apps.
 * Active tab uses #FF0088FF text with a short rounded blue underline indicator over a
 * subtle full-width 1dp hairline divider (0x1FFFFFFF).
 */
public class VoyahOemTabBar extends FrameLayout {

    public interface OnTabSelectedListener {
        void onTabSelected(int index, CharSequence tab);
    }

    private static final int COLOR_ACTIVE = VoyahOemTokens.COLOR_TILE_ACTIVE;
    private static final int COLOR_INACTIVE = VoyahOemTokens.COLOR_TEXT_STATUS;
    private static final int COLOR_DIVIDER = 0x1FFFFFFF;
    private static final long INDICATOR_ANIM_DURATION_MS = 220L;

    private HorizontalScrollView scrollView;
    private FrameLayout scrollContent;
    private LinearLayout tabsContainer;
    private View dividerView;
    private View indicatorView;
    private GradientDrawable indicatorDrawable;
    private LayoutParams dividerLp;
    private LayoutParams indicatorLp;

    private final List<CharSequence> tabs = new ArrayList<>();
    private final List<View> tabItemViews = new ArrayList<>();
    private final List<TextView> tabViews = new ArrayList<>();
    private final List<View> tabBadgeViews = new ArrayList<>();
    private final List<Boolean> tabBadges = new ArrayList<>();

    private boolean scrollable = false;
    private float textSizeSp = VoyahOemTokens.TEXT_SIZE_TITLE_SP;
    private int selectedIndex = -1;
    private OnTabSelectedListener selectedListener;
    private ValueAnimator indicatorAnimator;

    public VoyahOemTabBar(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemTabBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemTabBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setClipChildren(false);
        setClipToPadding(false);

        tabsContainer = new LinearLayout(context);
        tabsContainer.setOrientation(LinearLayout.HORIZONTAL);
        tabsContainer.setGravity(Gravity.CENTER_VERTICAL);

        int dividerHeight = Math.max(1, VoyahOemTokens.dp2px(context, 1f));
        dividerView = new View(context);
        dividerView.setBackgroundColor(COLOR_DIVIDER);
        dividerLp = new LayoutParams(LayoutParams.MATCH_PARENT, dividerHeight, Gravity.BOTTOM);

        int indicatorHeight = VoyahOemTokens.dp2px(context, 3f);
        indicatorDrawable = new GradientDrawable();
        indicatorDrawable.setShape(GradientDrawable.RECTANGLE);
        indicatorDrawable.setColor(COLOR_ACTIVE);
        indicatorDrawable.setCornerRadius(indicatorHeight / 2f);

        indicatorView = new View(context);
        indicatorView.setBackground(indicatorDrawable);
        indicatorView.setVisibility(View.INVISIBLE);
        indicatorLp = new LayoutParams(VoyahOemTokens.dp2px(context, 48f), indicatorHeight, Gravity.BOTTOM | Gravity.START);

        rebuildLayout();
    }

    private void rebuildLayout() {
        removeAllViews();
        if (scrollContent != null) {
            scrollContent.removeAllViews();
        }
        if (scrollView != null) {
            scrollView.removeAllViews();
        }

        if (scrollable) {
            Context ctx = getContext();
            if (scrollView == null) {
                scrollView = new HorizontalScrollView(ctx);
                scrollView.setHorizontalScrollBarEnabled(false);
                scrollView.setFillViewport(false);
                scrollView.setClipChildren(false);
                scrollView.setClipToPadding(false);
            }
            if (scrollContent == null) {
                scrollContent = new FrameLayout(ctx);
                scrollContent.setClipChildren(false);
                scrollContent.setClipToPadding(false);
            }

            addView(dividerView, dividerLp);
            scrollContent.addView(tabsContainer, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT));
            scrollContent.addView(indicatorView, indicatorLp);
            scrollView.addView(scrollContent, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT));
            addView(scrollView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        } else {
            addView(tabsContainer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            addView(dividerView, dividerLp);
            addView(indicatorView, indicatorLp);
        }
    }

    public void setScrollable(boolean scrollable) {
        if (this.scrollable == scrollable) {
            return;
        }
        List<CharSequence> savedTabs = new ArrayList<>(tabs);
        List<Boolean> savedBadges = new ArrayList<>(tabBadges);
        int savedSelected = selectedIndex;

        this.scrollable = scrollable;
        rebuildLayout();
        setTabs(savedTabs);
        for (int i = 0; i < savedBadges.size(); i++) {
            if (Boolean.TRUE.equals(savedBadges.get(i))) {
                setTabBadge(i, true);
            }
        }
        if (savedSelected >= 0 && savedSelected < tabViews.size()) {
            setSelectedIndex(savedSelected, false);
        }
    }

    public void setTextSizeSp(float sp) {
        this.textSizeSp = sp;
        for (int i = 0; i < tabViews.size(); i++) {
            tabViews.get(i).setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        }
        requestLayout();
    }

    public void setTabBadge(int index, boolean active) {
        if (index < 0 || index >= tabBadgeViews.size()) {
            return;
        }
        tabBadges.set(index, active);
        tabBadgeViews.get(index).setVisibility(active ? View.VISIBLE : View.GONE);
    }

    public void setTabs(List<CharSequence> newTabs) {
        cancelIndicatorAnimation();
        tabs.clear();
        tabItemViews.clear();
        tabViews.clear();
        tabBadgeViews.clear();
        tabBadges.clear();
        tabsContainer.removeAllViews();
        selectedIndex = -1;
        indicatorView.setVisibility(View.INVISIBLE);

        if (newTabs == null || newTabs.isEmpty()) {
            return;
        }

        Context ctx = getContext();
        int padHoriz = VoyahOemTokens.dp2px(ctx, scrollable ? 20f : 12f);
        int padVert = VoyahOemTokens.dp2px(ctx, 12f);
        int badgeSize = VoyahOemTokens.dp2px(ctx, 6f);
        int badgeMarginStart = VoyahOemTokens.dp2px(ctx, 6f);

        for (int i = 0; i < newTabs.size(); i++) {
            final int index = i;
            final CharSequence label = (newTabs.get(i) != null) ? newTabs.get(i) : "";
            tabs.add(label);

            LinearLayout tabItem = new LinearLayout(ctx);
            tabItem.setOrientation(LinearLayout.HORIZONTAL);
            tabItem.setGravity(Gravity.CENTER);
            tabItem.setPadding(padHoriz, padVert, padHoriz, padVert);
            tabItem.setClickable(true);
            tabItem.setFocusable(true);
            tabItem.setOnClickListener(v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                if (selectedIndex != index) {
                    setSelectedIndex(index, true);
                    if (selectedListener != null) {
                        selectedListener.onTabSelected(index, label);
                    }
                }
            });

            TextView tv = new TextView(ctx);
            tv.setText(label);
            tv.setTypeface(VoyahOemTokens.regularTypeface());
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
            tv.setTextColor(COLOR_INACTIVE);
            tv.setGravity(Gravity.CENTER);
            tv.setMaxLines(2);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tabItem.addView(tv, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));

            View badgeDot = new View(ctx);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setShape(GradientDrawable.OVAL);
            badgeBg.setColor(COLOR_ACTIVE);
            badgeDot.setBackground(badgeBg);
            badgeDot.setVisibility(View.GONE);
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(badgeSize, badgeSize);
            badgeLp.setMarginStart(badgeMarginStart);
            tabItem.addView(badgeDot, badgeLp);

            LinearLayout.LayoutParams lp = scrollable
                    ? new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.MATCH_PARENT)
                    : new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            1.0f);
            tabsContainer.addView(tabItem, lp);
            tabItemViews.add(tabItem);
            tabViews.add(tv);
            tabBadgeViews.add(badgeDot);
            tabBadges.add(Boolean.FALSE);
        }

        requestLayout();
    }

    public void setSelectedIndex(int index) {
        setSelectedIndex(index, false);
    }

    public void setSelectedIndex(int index, boolean animate) {
        if (tabViews.isEmpty() || index < 0 || index >= tabViews.size()) {
            selectedIndex = -1;
            updateTabColors();
            cancelIndicatorAnimation();
            indicatorView.setVisibility(View.INVISIBLE);
            return;
        }

        selectedIndex = index;
        updateTabColors();
        positionIndicator(index, animate);
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setOnTabSelectedListener(OnTabSelectedListener listener) {
        this.selectedListener = listener;
    }

    private void updateTabColors() {
        for (int i = 0; i < tabViews.size(); i++) {
            tabViews.get(i).setTextColor(i == selectedIndex ? COLOR_ACTIVE : COLOR_INACTIVE);
        }
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (selectedIndex >= 0 && selectedIndex < tabViews.size()) {
            if (indicatorAnimator == null || !indicatorAnimator.isRunning()) {
                positionIndicator(selectedIndex, false);
            }
        }
    }

    private void positionIndicator(int index, boolean animate) {
        if (index < 0 || index >= tabItemViews.size()) return;
        View targetTab = tabItemViews.get(index);
        int tabWidth = targetTab.getWidth();
        if (tabWidth <= 0) {
            post(() -> {
                if (selectedIndex == index) {
                    positionIndicator(index, false);
                }
            });
            return;
        }

        Context ctx = getContext();
        int desiredWidth = Math.round(tabWidth * 0.45f);
        int minWidth = VoyahOemTokens.dp2px(ctx, 36f);
        int maxWidth = VoyahOemTokens.dp2px(ctx, 72f);
        int indicatorWidth = Math.max(minWidth, Math.min(maxWidth, desiredWidth));
        if (indicatorWidth > tabWidth) {
            indicatorWidth = tabWidth;
        }

        LayoutParams lp = (LayoutParams) indicatorView.getLayoutParams();
        if (lp.width != indicatorWidth) {
            lp.width = indicatorWidth;
            indicatorView.setLayoutParams(lp);
        }

        float targetX = targetTab.getLeft() + (tabWidth - indicatorWidth) / 2f;

        cancelIndicatorAnimation();
        boolean wasVisible = indicatorView.getVisibility() == View.VISIBLE;
        indicatorView.setVisibility(View.VISIBLE);

        if (animate && wasVisible) {
            float startX = indicatorView.getTranslationX();
            indicatorAnimator = ValueAnimator.ofFloat(startX, targetX);
            indicatorAnimator.setDuration(INDICATOR_ANIM_DURATION_MS);
            indicatorAnimator.setInterpolator(new DecelerateInterpolator());
            indicatorAnimator.addUpdateListener(anim ->
                    indicatorView.setTranslationX((Float) anim.getAnimatedValue()));
            indicatorAnimator.start();
        } else {
            indicatorView.setTranslationX(targetX);
        }

        if (scrollable && animate) {
            scrollToTab(index);
        }
    }

    private void scrollToTab(int index) {
        if (!scrollable || scrollView == null || index < 0 || index >= tabItemViews.size()) {
            return;
        }
        int scrollWidth = scrollView.getWidth();
        if (scrollWidth <= 0) {
            return;
        }
        View targetTab = tabItemViews.get(index);
        int targetCenter = targetTab.getLeft() + targetTab.getWidth() / 2;
        int targetScrollX = Math.max(0, targetCenter - scrollWidth / 2);
        scrollView.smoothScrollTo(targetScrollX, 0);
    }

    private void cancelIndicatorAnimation() {
        if (indicatorAnimator != null) {
            indicatorAnimator.cancel();
            indicatorAnimator = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelIndicatorAnimation();
        super.onDetachedFromWindow();
    }
}
