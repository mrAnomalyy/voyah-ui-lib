package dev.anomalyy.voyahuilib.oem;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.anomalyy.voyahuilib.R;

/**
 * Floating OEM edit-mode widget palette container (#F223272A, 26dp corners, zero stroke).
 */
public class VoyahOemPaletteView extends FrameLayout {

    private View rootView;
    private TextView titleView;
    private TextView subtitleView;
    private LinearLayout itemsContainer;

    public VoyahOemPaletteView(Context context) {
        super(context);
        init(context);
    }

    public VoyahOemPaletteView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public VoyahOemPaletteView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VoyahOemPaletteView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.voyah_oem_palette, this, true);
        rootView = findViewById(R.id.voyah_palette_root);
        titleView = findViewById(R.id.voyah_palette_title);
        subtitleView = findViewById(R.id.voyah_palette_subtitle);
        itemsContainer = findViewById(R.id.voyah_palette_items);

        if (titleView != null) {
            titleView.setTypeface(VoyahOemTokens.regularTypeface());
        }
        if (subtitleView != null) {
            subtitleView.setTypeface(VoyahOemTokens.regularTypeface());
        }
    }

    public void setHeader(String title, String subtitle) {
        if (titleView != null) {
            titleView.setTypeface(VoyahOemTokens.regularTypeface());
            titleView.setText(title != null ? title : "");
        }
        if (subtitleView != null) {
            subtitleView.setTypeface(VoyahOemTokens.regularTypeface());
            if (subtitle != null && !subtitle.isEmpty()) {
                subtitleView.setText(subtitle);
                subtitleView.setVisibility(View.VISIBLE);
            } else {
                subtitleView.setText("");
                subtitleView.setVisibility(View.GONE);
            }
        }
    }

    public LinearLayout getItemsContainer() {
        return itemsContainer;
    }

    public View getPaletteRoot() {
        return rootView != null ? rootView : this;
    }

    public void clearItems() {
        if (itemsContainer != null) {
            itemsContainer.removeAllViews();
        }
    }

    public void addItemView(View child, LinearLayout.LayoutParams lp) {
        if (itemsContainer != null && child != null) {
            if (lp != null) {
                itemsContainer.addView(child, lp);
            } else {
                itemsContainer.addView(child);
            }
        }
    }

    public void addItemView(View child) {
        addItemView(child, null);
    }
}
