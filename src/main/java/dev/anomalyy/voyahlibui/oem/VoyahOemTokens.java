package dev.anomalyy.voyahlibui.oem;

import android.content.Context;
import android.graphics.Typeface;

/**
 * Canonical design tokens for the VOYAH Free OEM curtain UI (LY_Launcher Night OEM).
 */
public final class VoyahOemTokens {

    private VoyahOemTokens() {}

    // =========================================================================
    // OEM Night Colors
    // =========================================================================

    public static final int COLOR_SCREEN_BG = 0xFF000000;
    public static final int COLOR_CURTAIN_BG = 0xFF191D22;
    public static final int COLOR_NAV_ACTIVE = 0xFF33A3FF;
    public static final int COLOR_NAV_INACTIVE = 0xFFA5A9AD;
    public static final int COLOR_DIVIDER_HAIRLINE = 0x1AFFFFFF;
    public static final int COLOR_TILE_BG = 0x802C323E;
    public static final int COLOR_TILE_ACTIVE = 0xFF0088FF;
    public static final int COLOR_DIALOG_BG = 0xFF23272A;
    public static final int COLOR_PALETTE_BG = 0xF223272A;
    public static final int COLOR_SCRIM = 0xD9090B0E;

    public static final int COLOR_TEXT_PRIMARY = 0xFFFFFFFF;
    public static final int COLOR_TEXT_SECONDARY = 0xCCFFFFFF;
    public static final int COLOR_TEXT_PROFILE = 0xFFD3D4D8;
    public static final int COLOR_TEXT_SEGMENT = 0xCCFFFFFF;
    public static final int COLOR_TEXT_BODY = 0xFFD6DCE8;
    public static final int COLOR_TEXT_STATUS = 0xFF878D9D;

    public static final int COLOR_BTN_SECONDARY_START = 0x14B9BABF;
    public static final int COLOR_BTN_SECONDARY_END = 0x248A8E99;
    public static final int COLOR_BTN_PRIMARY = 0xFF0088FF;

    // =========================================================================
    // Corner Radii (dp)
    // =========================================================================

    public static final float RADIUS_TILE_DP = 20f;
    public static final float RADIUS_DIALOG_DP = 26f;
    public static final float RADIUS_PALETTE_DP = 26f;
    public static final float RADIUS_PILL_DP = 45f;

    // =========================================================================
    // Unified 5x4 Curtain Matrix Metrics (1320 x 540 dp)
    // =========================================================================

    public static final int CELL_W_DP = 248;
    public static final int CELL_H_DP = 120;
    public static final int GAP_DP = 20;
    public static final int COLS = 5;
    public static final int ROWS = 4;
    public static final int MATRIX_WIDTH_DP = COLS * CELL_W_DP + (COLS - 1) * GAP_DP;
    public static final int MATRIX_HEIGHT_DP = ROWS * CELL_H_DP + (ROWS - 1) * GAP_DP;

    // =========================================================================
    // Typography (sans-serif Regular, weight 400)
    // =========================================================================

    public static final float TEXT_SIZE_TILE_SP = 26f;
    public static final float TEXT_SIZE_TITLE_SP = 22f;
    public static final float TEXT_SIZE_SUBTITLE_SP = 18f;
    public static final float TEXT_SIZE_SEGMENT_SP = 26f;
    public static final float TEXT_SIZE_DIALOG_TITLE_SP = 28f;
    public static final float TEXT_SIZE_DIALOG_BODY_SP = 22f;

    /**
     * Converts density-independent pixels (dp) to integer screen pixels.
     */
    public static int dp2px(Context context, float dp) {
        if (context == null) {
            return Math.round(dp);
        }
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    /**
     * Returns the canonical OEM regular sans-serif typeface (Roboto-Regular).
     */
    public static Typeface regularTypeface() {
        return Typeface.create("sans-serif", Typeface.NORMAL);
    }
}
