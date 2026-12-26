package dev.anomalyy.voyahlibui.oem;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Typeface;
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
 * Active tab uses #FF33A3FF sans-serif-medium text with a sharp 58dp x 2dp blue underline
 * centered strictly under the label on top of a full-width 1dp hairline divider (0x1AFFFFFF).
 */
public class VoyahOemTabBar extends FrameLayout {

    public interface OnTabSelectedListener {
        void onTabSelected(int index, CharSequence tab);
    }

    private static final int COLOR_ACTIVE = VoyahOemTokens.COLOR_NAV_ACTIVE;
    private static final int COLOR_INACTIVE = VoyahOemTokens.COLOR_NAV_INACTIVE;
    private static final int COLOR_DIVIDER = VoyahOemTokens.COLOR_DIVIDER_HAIRLINE;
    private static final float DEFAULT_TEXT_SIZE_SP = 30f;
    private static final float DEFAULT_TAB_GAP_FIXED_DP = 76f;
    private static final float DEFAULT_TAB_GAP_SCROLLABLE_DP = 44f;
    private static final float START_INSET_DP = 36f;
    private static final float SCROLLABLE_END_INSET_DP = 24f;
    private static final float INDICATOR_WIDTH_DP = 58f;
    private static final float INDICATOR_HEIGHT_DP = 2f;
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

    private Typeface activeTypeface;
    private Typeface inactiveTypeface;
    private boolean scrollable = false;
    private float textSizeSp = DEFAULT_TEXT_SIZE_SP;
    private float customTabGapDp = -1f;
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

        activeTypeface = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        inactiveTypeface = VoyahOemTokens.regularTypeface();

        tabsContainer = new LinearLayout(context);
        tabsContainer.setOrientation(LinearLayout.HORIZONTAL);
        tabsContainer.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);

        int dividerHeight = Math.max(1, VoyahOemTokens.dp2px(context, 1f));
        dividerView = new View(context);
        dividerView.setBackgroundColor(COLOR_DIVIDER);
        dividerLp = new LayoutParams(LayoutParams.MATCH_PARENT, dividerHeight, Gravity.BOTTOM);

        int indicatorWidth = VoyahOemTokens.dp2px(context, INDICATOR_WIDTH_DP);
        int indicatorHeight = VoyahOemTokens.dp2px(context, INDICATOR_HEIGHT_DP);
        indicatorDrawable = new GradientDrawable();
        indicatorDrawable.setShape(GradientDrawable.RECTANGLE);
        indicatorDrawable.setColor(COLOR_ACTIVE);
        indicatorDrawable.setCornerRadius(0f);

        indicatorView = new View(context);
        indicatorView.setBackground(indicatorDrawable);
        indicatorView.setVisibility(View.INVISIBLE);
        indicatorLp = new LayoutParams(indicatorWidth, indicatorHeight, Gravity.BOTTOM | Gravity.START);
        indicatorLp.bottomMargin = dividerHeight;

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

        Context ctx = getContext();
        int padStart = VoyahOemTokens.dp2px(ctx, START_INSET_DP);
        int padEnd = scrollable ? VoyahOemTokens.dp2px(ctx, SCROLLABLE_END_INSET_DP) : 0;
        tabsContainer.setPaddingRelative(padStart, 0, padEnd, 0);

        if (scrollable) {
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

    private float getEffectiveTabGapDp() {
        if (customTabGapDp >= 0f) {
            return customTabGapDp;
        }
        return scrollable ? DEFAULT_TAB_GAP_SCROLLABLE_DP : DEFAULT_TAB_GAP_FIXED_DP;
    }

    public void setTabGapDp(float dp) {
        this.customTabGapDp = Math.max(0f, dp);
        applyTabGaps();
        requestLayout();
    }

    private void applyTabGaps() {
        int gapPx = VoyahOemTokens.dp2px(getContext(), getEffectiveTabGapDp());
        int count = tabItemViews.size();
        for (int i = 0; i < count; i++) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) tabItemViews.get(i).getLayoutParams();
            int desiredMarginEnd = (i < count - 1) ? gapPx : 0;
            if (lp.getMarginEnd() != desiredMarginEnd) {
                lp.setMarginEnd(desiredMarginEnd);
                tabItemViews.get(i).setLayoutParams(lp);
            }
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
        int padVert = VoyahOemTokens.dp2px(ctx, 12f);
        int gapPx = VoyahOemTokens.dp2px(ctx, getEffectiveTabGapDp());
        int badgeSize = VoyahOemTokens.dp2px(ctx, 6f);
        int badgeMarginStart = VoyahOemTokens.dp2px(ctx, 6f);
        int count = newTabs.size();

        for (int i = 0; i < count; i++) {
            final int index = i;
            final CharSequence label = (newTabs.get(i) != null) ? newTabs.get(i) : "";
            tabs.add(label);

            LinearLayout tabItem = new LinearLayout(ctx);
            tabItem.setOrientation(LinearLayout.HORIZONTAL);
            tabItem.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            tabItem.setPaddingRelative(0, padVert, 0, padVert);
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
            tv.setTypeface(inactiveTypeface);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
            tv.setTextColor(COLOR_INACTIVE);
            tv.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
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
            badgeLp.gravity = Gravity.CENTER_VERTICAL;
            badgeLp.setMarginStart(badgeMarginStart);
            tabItem.addView(badgeDot, badgeLp);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.MATCH_PARENT);
            if (i < count - 1) {
                lp.setMarginEnd(gapPx);
            }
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
            TextView tv = tabViews.get(i);
            boolean active = (i == selectedIndex);
            tv.setTextColor(active ? COLOR_ACTIVE : COLOR_INACTIVE);
            tv.setTypeface(active ? activeTypeface : inactiveTypeface);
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
        TextView targetLabel = tabViews.get(index);
        int labelWidth = targetLabel.getWidth();
        if (targetTab.getWidth() <= 0 || labelWidth <= 0) {
            post(() -> {
                if (selectedIndex == index) {
                    positionIndicator(index, false);
                }
            });
            return;
        }

        int indicatorWidth = VoyahOemTokens.dp2px(getContext(), INDICATOR_WIDTH_DP);
        LayoutParams lp = (LayoutParams) indicatorView.getLayoutParams();
        if (lp.width != indicatorWidth) {
            lp.width = indicatorWidth;
            indicatorView.setLayoutParams(lp);
        }

        float targetX = targetTab.getLeft() + targetLabel.getLeft() + (labelWidth - indicatorWidth) / 2f;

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
