package dev.anomalyy.voyahlibui.storybook;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.Arrays;
import java.util.List;

import dev.anomalyy.voyahlibui.R;
import dev.anomalyy.voyahlibui.oem.VoyahMatrixLayout;
import dev.anomalyy.voyahlibui.oem.VoyahOemCard;
import dev.anomalyy.voyahlibui.oem.VoyahOemConfirmDialog;
import dev.anomalyy.voyahlibui.oem.VoyahOemFeatureCard;
import dev.anomalyy.voyahlibui.oem.VoyahOemHeader;
import dev.anomalyy.voyahlibui.oem.VoyahOemInputDialog;
import dev.anomalyy.voyahlibui.oem.VoyahOemMetricSummaryView;
import dev.anomalyy.voyahlibui.oem.VoyahOemNavRail;
import dev.anomalyy.voyahlibui.oem.VoyahOemPaletteView;
import dev.anomalyy.voyahlibui.oem.VoyahOemPickerDialog;
import dev.anomalyy.voyahlibui.oem.VoyahOemSegmentBar;
import dev.anomalyy.voyahlibui.oem.VoyahOemSettingsRow;
import dev.anomalyy.voyahlibui.oem.VoyahOemSliderView;
import dev.anomalyy.voyahlibui.oem.VoyahOemStackedBarView;
import dev.anomalyy.voyahlibui.oem.VoyahOemStatusBanner;
import dev.anomalyy.voyahlibui.oem.VoyahOemSwitchRow;
import dev.anomalyy.voyahlibui.oem.VoyahOemTabBar;
import dev.anomalyy.voyahlibui.oem.VoyahOemTileView;
import dev.anomalyy.voyahlibui.oem.VoyahOemTokens;
import dev.anomalyy.voyahlibui.oem.VoyahOemTrackSlider;
import dev.anomalyy.voyahlibui.oled.VoyahOledToggleRow;

/**
 * Interactive & script-capturable Storybook Activity for voyah-ui-lib.
 *
 * Launch a specific story cleanly for screenshot capture:
 *   adb shell am start -n dev.anomalyy.voyahlibui.storybook/.StorybookActivity \
 *       --es story 01_oem_overview --ez capture true
 */
public class StorybookActivity extends Activity {

    public static final String[] STORY_IDS = new String[]{
            "01_oem_overview",
            "02_oem_tiles",
            "03_oem_sliders",
            "04_oem_segments",
            "05_oem_palette",
            "06_oem_picker_dialog",
            "07_oem_confirm_dialog",
            "08_oled_components",
            "09_oem_nav_and_tabs",
            "10_oem_rows_and_cards",
            "11_oem_analytics_and_status",
            "12_oem_audio_center_kit",
            "13_oem_input_dialog"
    };

    private FrameLayout rootHost;
    private int currentIndex = 0;
    private boolean captureMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        rootHost = new FrameLayout(this);
        rootHost.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        setContentView(rootHost);

        hideSystemUi();
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        hideSystemUi();
        handleIntent(intent);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUi();
        }
    }

    private void hideSystemUi() {
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        );
    }

    private void handleIntent(Intent intent) {
        if (intent != null) {
            captureMode = intent.getBooleanExtra("capture", false);
            String storyId = intent.getStringExtra("story");
            if (storyId != null) {
                for (int i = 0; i < STORY_IDS.length; i++) {
                    if (STORY_IDS[i].equals(storyId)) {
                        currentIndex = i;
                        break;
                    }
                }
            }
        }
        renderStory(STORY_IDS[currentIndex]);
    }

    private void renderStory(String storyId) {
        rootHost.removeAllViews();

        FrameLayout stage = new FrameLayout(this);
        stage.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        rootHost.addView(stage);

        if ("01_oem_overview".equals(storyId)) {
            buildOemOverview(stage);
        } else if ("02_oem_tiles".equals(storyId)) {
            buildOemTiles(stage);
        } else if ("03_oem_sliders".equals(storyId)) {
            buildOemSliders(stage);
        } else if ("04_oem_segments".equals(storyId)) {
            buildOemSegments(stage);
        } else if ("05_oem_palette".equals(storyId)) {
            buildOemPalette(stage);
        } else if ("06_oem_picker_dialog".equals(storyId)) {
            buildOemPickerDialog(stage);
        } else if ("07_oem_confirm_dialog".equals(storyId)) {
            buildOemConfirmDialog(stage);
        } else if ("08_oled_components".equals(storyId)) {
            buildOledComponents(stage);
        } else if ("09_oem_nav_and_tabs".equals(storyId)) {
            buildOemNavAndTabs(stage);
        } else if ("10_oem_rows_and_cards".equals(storyId)) {
            buildOemRowsAndCards(stage);
        } else if ("11_oem_analytics_and_status".equals(storyId)) {
            buildOemAnalyticsAndStatus(stage);
        } else if ("12_oem_audio_center_kit".equals(storyId)) {
            buildOemAudioCenterKit(stage);
        } else if ("13_oem_input_dialog".equals(storyId)) {
            buildOemInputDialog(stage);
        } else {
            buildOemOverview(stage);
        }

        if (!captureMode) {
            addInteractiveNavOverlay(storyId);
        }
    }

    private void addInteractiveNavOverlay(String storyId) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        int padH = dp(16);
        int padV = dp(8);
        bar.setPadding(padH, padV, padH, padV);

        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(0xCC191D22);
        pillBg.setCornerRadius(dp(24));
        bar.setBackground(pillBg);

        Button prev = makeNavButton("<");
        prev.setOnClickListener(v -> {
            currentIndex = (currentIndex - 1 + STORY_IDS.length) % STORY_IDS.length;
            renderStory(STORY_IDS[currentIndex]);
        });

        TextView label = new TextView(this);
        label.setText((currentIndex + 1) + "/" + STORY_IDS.length + "  " + storyId);
        label.setTextColor(Color.WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setPadding(dp(16), 0, dp(16), 0);

        Button next = makeNavButton(">");
        next.setOnClickListener(v -> {
            currentIndex = (currentIndex + 1) % STORY_IDS.length;
            renderStory(STORY_IDS[currentIndex]);
        });

        bar.addView(prev);
        bar.addView(label);
        bar.addView(next);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        lp.bottomMargin = dp(20);
        rootHost.addView(bar, lp);
    }

    private Button makeNavButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        b.setAllCaps(false);
        b.setBackgroundResource(R.drawable.voyah_oem_pill_btn_secondary);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(56), dp(40));
        b.setLayoutParams(lp);
        return b;
    }

    // =========================================================================
    // 01: OEM Overview (5x4 VoyahMatrixLayout)
    // =========================================================================
    private void buildOemOverview(FrameLayout stage) {
        stage.setBackgroundColor(getColor(R.color.voyah_oem_curtain_bg));

        VoyahMatrixLayout matrix = new VoyahMatrixLayout(this);
        matrix.setConfig(VoyahMatrixLayout.MatrixConfig.unified5x4());

        VoyahOemTileView wifi = makeTile("Wi-Fi", "Home_5G", R.drawable.voyah_ic_adb_wifi, true);
        VoyahOemTileView usb = makeTile("USB ADB", "Подключено", R.drawable.voyah_ic_adb_usb, true);
        VoyahOemTileView settings = makeTile("Настройки", null, R.drawable.voyah_ic_settings_gear, false);
        VoyahOemTileView booking = makeTile("Зарядка", "По расписанию", R.drawable.voyah_ic_booking, false);
        VoyahOemTileView wheel = makeTile("Подогрев руля", null, R.drawable.voyah_ic_steering_wheel, true);
        VoyahOemTileView eco = makeTile("Эко", null, R.drawable.voyah_ic_drive_eco, false);
        VoyahOemTileView comfort = makeTile("Комфорт", null, R.drawable.voyah_ic_drive_comfort, true);
        VoyahOemTileView sport = makeTile("Спорт", null, R.drawable.voyah_ic_drive_sport, false);
        VoyahOemTileView snow = makeTile("Снег", null, R.drawable.voyah_ic_drive_snow, false);
        VoyahOemTileView custom = makeTile("Индивидуальный", null, R.drawable.voyah_ic_drive_individual, false);

        VoyahOemSliderView brightness = new VoyahOemSliderView(this);
        brightness.setLabel("Яркость экрана");
        brightness.setIcon(R.drawable.voyah_ic_settings_gear);
        brightness.setMax(100);
        brightness.setProgress(72);

        VoyahOemSliderView volume = new VoyahOemSliderView(this);
        volume.setLabel("Громкость");
        volume.setIcon(R.drawable.voyah_ic_steering_wheel);
        volume.setMax(100);
        volume.setProgress(45);

        VoyahOemSegmentBar driveMode = new VoyahOemSegmentBar(this);
        driveMode.setOptions(Arrays.asList(
                new VoyahOemSegmentBar.Option("Эко", R.drawable.voyah_ic_drive_eco, 19f),
                new VoyahOemSegmentBar.Option("Комфорт", R.drawable.voyah_ic_drive_comfort, 19f),
                new VoyahOemSegmentBar.Option("Спорт", R.drawable.voyah_ic_drive_sport, 19f),
                new VoyahOemSegmentBar.Option("Снег", R.drawable.voyah_ic_drive_snow, 19f)
        ));
        driveMode.setSelectedIndex(1);

        matrix.addMatrixItem(wifi, new VoyahMatrixLayout.MatrixItem("wifi", 0, 0, 1, 1));
        matrix.addMatrixItem(usb, new VoyahMatrixLayout.MatrixItem("usb", 1, 0, 1, 1));
        matrix.addMatrixItem(settings, new VoyahMatrixLayout.MatrixItem("settings", 2, 0, 1, 1));
        matrix.addMatrixItem(booking, new VoyahMatrixLayout.MatrixItem("booking", 3, 0, 1, 1));
        matrix.addMatrixItem(wheel, new VoyahMatrixLayout.MatrixItem("wheel", 4, 0, 1, 1));

        matrix.addMatrixItem(eco, new VoyahMatrixLayout.MatrixItem("eco", 0, 1, 1, 1));
        matrix.addMatrixItem(comfort, new VoyahMatrixLayout.MatrixItem("comfort", 1, 1, 1, 1));
        matrix.addMatrixItem(sport, new VoyahMatrixLayout.MatrixItem("sport", 2, 1, 1, 1));
        matrix.addMatrixItem(snow, new VoyahMatrixLayout.MatrixItem("snow", 3, 1, 1, 1));
        matrix.addMatrixItem(custom, new VoyahMatrixLayout.MatrixItem("custom", 4, 1, 1, 1));

        matrix.addMatrixItem(brightness, new VoyahMatrixLayout.MatrixItem("brightness", 0, 2, 2, 1));
        matrix.addMatrixItem(volume, new VoyahMatrixLayout.MatrixItem("volume", 2, 2, 3, 1));

        matrix.addMatrixItem(driveMode, new VoyahMatrixLayout.MatrixItem("driveMode", 0, 3, 5, 1));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
        );
        stage.addView(matrix, lp);
    }

    // =========================================================================
    // 02: OEM Tiles (all states)
    // =========================================================================
    private void buildOemTiles(FrameLayout stage) {
        stage.setBackgroundColor(getColor(R.color.voyah_oem_curtain_bg));

        LinearLayout root = makeVerticalPage("VoyahOemTileView — States");

        LinearLayout row1 = makeRow();
        row1.addView(labeledBox("Inactive", makeTile("Настройки", null, R.drawable.voyah_ic_settings_gear, false), 248, 120));
        row1.addView(labeledBox("Active", makeTile("Wi-Fi", null, R.drawable.voyah_ic_adb_wifi, true), 248, 120));
        row1.addView(labeledBox("Title + Subtitle", makeTile("Зарядка", "До 80%", R.drawable.voyah_ic_booking, false), 248, 120));
        row1.addView(labeledBox("Active + Subtitle", makeTile("USB ADB", "aaeb4f94", R.drawable.voyah_ic_adb_usb, true), 248, 120));
        root.addView(row1);

        LinearLayout row2 = makeRow();
        VoyahOemTileView rem = makeTile("Подогрев", null, R.drawable.voyah_ic_steering_wheel, true);
        rem.setEditBadges(true, false);
        row2.addView(labeledBox("Edit: Remove", rem, 248, 120));

        VoyahOemTileView add = makeTile("Эко режим", null, R.drawable.voyah_ic_drive_eco, false);
        add.setEditBadges(false, true);
        row2.addView(labeledBox("Edit: Add", add, 248, 120));

        VoyahOemTileView pal = makeTile("Спорт", "Режим езды", R.drawable.voyah_ic_drive_sport, true);
        pal.setPaletteMode(true);
        pal.setEditBadges(false, true);
        row2.addView(labeledBox("Palette Mode (always inactive bg)", pal, 248, 120));
        root.addView(row2);

        stage.addView(root);
    }

    // =========================================================================
    // 03: OEM Sliders
    // =========================================================================
    private void buildOemSliders(FrameLayout stage) {
        stage.setBackgroundColor(getColor(R.color.voyah_oem_curtain_bg));

        LinearLayout root = makeVerticalPage("VoyahOemSliderView — Progress & Edit Mode");

        LinearLayout row1 = makeRow();
        row1.addView(labeledSlider("0%", "Яркость экрана", R.drawable.voyah_ic_settings_gear, 0, false));
        row1.addView(labeledSlider("35%", "Яркость экрана", R.drawable.voyah_ic_settings_gear, 35, false));
        root.addView(row1);

        LinearLayout row2 = makeRow();
        row2.addView(labeledSlider("70%", "Громкость медиа", R.drawable.voyah_ic_steering_wheel, 70, false));
        row2.addView(labeledSlider("100%", "Подсветка салона", R.drawable.voyah_ic_drive_individual, 100, false));
        root.addView(row2);

        root.addView(labeledSlider("Edit Mode (touch shield + badge)", "Яркость экрана", R.drawable.voyah_ic_settings_gear, 55, true));

        stage.addView(root);
    }

    private View labeledSlider(String caption, String label, int icon, int progress, boolean editMode) {
        VoyahOemSliderView slider = new VoyahOemSliderView(this);
        slider.setLabel(label);
        slider.setIcon(icon);
        slider.setMax(100);
        slider.setProgress(progress);
        slider.setEditMode(editMode);
        return labeledBox(caption, slider, 760, 120);
    }

    // =========================================================================
    // 04: OEM Segment Bars
    // =========================================================================
    private void buildOemSegments(FrameLayout stage) {
        stage.setBackgroundColor(getColor(R.color.voyah_oem_curtain_bg));

        LinearLayout root = makeVerticalPage("VoyahOemSegmentBar — Variants");

        VoyahOemSegmentBar textOnly = new VoyahOemSegmentBar(this);
        textOnly.setOptions(Arrays.asList(
                new VoyahOemSegmentBar.Option("EV"),
                new VoyahOemSegmentBar.Option("Сохранение"),
                new VoyahOemSegmentBar.Option("Зарядка")
        ));
        textOnly.setSelectedIndex(0);
        root.addView(labeledBox("Text-only (EV Mode, 26sp Regular)", textOnly, 920, 120));

        VoyahOemSegmentBar withIcons = new VoyahOemSegmentBar(this);
        withIcons.setOptions(Arrays.asList(
                new VoyahOemSegmentBar.Option("Эко", R.drawable.voyah_ic_drive_eco, 19f),
                new VoyahOemSegmentBar.Option("Комфорт", R.drawable.voyah_ic_drive_comfort, 19f),
                new VoyahOemSegmentBar.Option("Спорт", R.drawable.voyah_ic_drive_sport, 19f),
                new VoyahOemSegmentBar.Option("Снег", R.drawable.voyah_ic_drive_snow, 19f),
                new VoyahOemSegmentBar.Option("Индивид.", R.drawable.voyah_ic_drive_individual, 19f)
        ));
        withIcons.setSelectedIndex(2);
        root.addView(labeledBox("With Icons (Drive Modes, 19sp)", withIcons, 1180, 120));

        VoyahOemSegmentBar twoOption = new VoyahOemSegmentBar(this);
        twoOption.setOptions(Arrays.asList(
                new VoyahOemSegmentBar.Option("Авто"),
                new VoyahOemSegmentBar.Option("Вручную")
        ));
        twoOption.setSelectedIndex(1);
        root.addView(labeledBox("2-option Selector", twoOption, 560, 120));

        stage.addView(root);
    }

    // =========================================================================
    // 05: OEM Palette Drawer
    // =========================================================================
    private void buildOemPalette(FrameLayout stage) {
        stage.setBackgroundColor(getColor(R.color.voyah_oem_curtain_bg));

        VoyahOemPaletteView palette = new VoyahOemPaletteView(this);
        palette.setHeader("Скрытые виджеты", "Нажмите + чтобы добавить на шторку");

        String[] names = {"Wi-Fi", "USB ADB", "Зарядка", "Эко режим", "Спорт режим"};
        String[] subs = {"Home_5G", "Отладка", "По расписанию", null, null};
        int[] icons = {
                R.drawable.voyah_ic_adb_wifi,
                R.drawable.voyah_ic_adb_usb,
                R.drawable.voyah_ic_booking,
                R.drawable.voyah_ic_drive_eco,
                R.drawable.voyah_ic_drive_sport
        };

        for (int i = 0; i < names.length; i++) {
            VoyahOemTileView tile = makeTile(names[i], subs[i], icons[i], i % 2 == 0);
            tile.setPaletteMode(true);
            tile.setEditBadges(false, true);
            LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(96));
            itemLp.bottomMargin = dp(12);
            palette.addItemView(tile, itemLp);
        }

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                dp(460), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END);
        lp.setMargins(dp(24), dp(24), dp(24), dp(24));
        stage.addView(palette, lp);

        TextView hint = new TextView(this);
        hint.setText("VoyahOemPaletteView\n460dp drawer · #F223272A · 26dp radius · zero stroke");
        hint.setTextColor(getColor(R.color.voyah_oem_text_secondary));
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        hint.setTypeface(VoyahOemTokens.regularTypeface());
        FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL);
        hlp.leftMargin = dp(64);
        stage.addView(hint, hlp);
    }

    // =========================================================================
    // 06: OEM Picker Dialog
    // =========================================================================
    private void buildOemPickerDialog(FrameLayout stage) {
        buildOemOverview(stage);

        VoyahOemPickerDialog dialog = new VoyahOemPickerDialog(this);
        dialog.setTitle("Режим вождения")
                .setOptions(Arrays.asList(
                        new VoyahOemPickerDialog.Option("eco", "Эко", "Максимальный запас хода", R.drawable.voyah_ic_drive_eco, false),
                        new VoyahOemPickerDialog.Option("comfort", "Комфорт", "Баланс плавности и динамики", R.drawable.voyah_ic_drive_comfort, true),
                        new VoyahOemPickerDialog.Option("sport", "Спорт", "Максимальная отдача привода", R.drawable.voyah_ic_drive_sport, false),
                        new VoyahOemPickerDialog.Option("snow", "Снег", "Плавный старт на скользком покрытии", R.drawable.voyah_ic_drive_snow, false),
                        new VoyahOemPickerDialog.Option("custom", "Индивидуальный", "Пользовательские настройки", R.drawable.voyah_ic_drive_individual, false)
                ), (index, option) -> {})
                .setLeftButton("Отмена", v -> {})
                .setRightButton("Готово", v -> {})
                .show(stage);
    }

    // =========================================================================
    // 07: OEM Confirm Dialog
    // =========================================================================
    private void buildOemConfirmDialog(FrameLayout stage) {
        buildOemOverview(stage);

        VoyahOemConfirmDialog dialog = new VoyahOemConfirmDialog(this);
        dialog.setTitle("Сбросить раскладку шторки?")
                .setMessage("Все плитки и виджеты вернутся в исходное положение 5×4 по умолчанию.")
                .setSwitch("Больше не спрашивать", true)
                .setCancelButton("Отмена", () -> {})
                .setConfirmButton("Сбросить", checked -> {})
                .show(stage);
    }

    // =========================================================================
    // 08: OLED Companion Components
    // =========================================================================
    private void buildOledComponents(FrameLayout stage) {
        stage.setBackgroundColor(getColor(R.color.voyah_oled_bg_canvas));

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = makeVerticalPage("VoyahOled* — True Black Companion UI");

        // Toggle rows card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.voyah_oled_card);
        card.setPadding(dp(20), dp(12), dp(20), dp(12));

        VoyahOledToggleRow r1 = new VoyahOledToggleRow(this);
        r1.setTitle("Автозапуск моста при загрузке");
        r1.setSubtitle("Включено для production-конфигурации");
        r1.setCheckedSilently(true);
        card.addView(r1);

        VoyahOledToggleRow r2 = new VoyahOledToggleRow(this);
        r2.setTitle("Удерживать экран активным");
        r2.setSubtitle("Только во время зарядки");
        r2.setCheckedSilently(false);
        card.addView(r2);

        VoyahOledToggleRow r3 = new VoyahOledToggleRow(this);
        r3.setTitle("Компактный режим без подзаголовка");
        r3.setCheckedSilently(true);
        card.addView(r3);

        VoyahOledToggleRow r4 = new VoyahOledToggleRow(this);
        r4.setTitle("Отключённая опция");
        r4.setSubtitle("Недоступно в текущем режиме");
        r4.setCheckedSilently(false);
        r4.setEnabled(false);
        card.addView(r4);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(dp(980), ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(24);
        root.addView(card, cardLp);

        // Buttons & pills row
        LinearLayout btnRow = makeRow();
        btnRow.addView(makeOledButton("Primary", R.drawable.voyah_oled_btn_primary));
        btnRow.addView(makeOledButton("Secondary", R.drawable.voyah_oled_btn_secondary));
        btnRow.addView(makeOledButton("Danger", R.drawable.voyah_oled_btn_danger));

        TextView pill = new TextView(this);
        pill.setText("Online · 192.168.5.151");
        pill.setTextColor(getColor(R.color.voyah_oled_status_success));
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        pill.setPadding(dp(20), dp(12), dp(20), dp(12));
        pill.setBackgroundResource(R.drawable.voyah_oled_status_pill);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = dp(16);
        btnRow.addView(pill, pillLp);
        root.addView(btnRow);

        // Seekbar
        SeekBar seek = new SeekBar(this);
        seek.setMax(100);
        seek.setProgress(65);
        seek.setProgressDrawable(getDrawable(R.drawable.voyah_oled_seekbar_progress));
        seek.setThumb(getDrawable(R.drawable.voyah_oled_seekbar_thumb));
        LinearLayout.LayoutParams skLp = new LinearLayout.LayoutParams(dp(640), ViewGroup.LayoutParams.WRAP_CONTENT);
        skLp.topMargin = dp(12);
        root.addView(seek, skLp);

        scroll.addView(root);
        stage.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private Button makeOledButton(String text, int bgRes) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        b.setBackgroundResource(bgRes);
        b.setPadding(dp(28), dp(14), dp(28), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(16);
        b.setLayoutParams(lp);
        return b;
    }

    // =========================================================================
    // 09: OEM Nav Rail, Tab Bar, Pill Segment & Track Sliders
    // =========================================================================
    private void buildOemNavAndTabs(FrameLayout stage) {
        stage.setBackgroundColor(getColor(R.color.voyah_oem_screen_bg));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setPadding(dp(24), dp(24), dp(48), dp(24));

        VoyahOemNavRail navRail = new VoyahOemNavRail(this);
        navRail.setStyle(VoyahOemNavRail.STYLE_SIDEBAR);
        navRail.setPadding(0, dp(24), 0, dp(24));
        navRail.setItems(Arrays.asList(
                new VoyahOemNavRail.NavItem(1, R.drawable.voyah_ic_drive_comfort, "Опыт вождения"),
                new VoyahOemNavRail.NavItem(2, R.drawable.voyah_ic_booking, "Энергия"),
                new VoyahOemNavRail.NavItem(3, R.drawable.voyah_ic_settings_gear, "Звук"),
                new VoyahOemNavRail.NavItem(4, R.drawable.voyah_ic_adb_wifi, "Дисплей"),
                new VoyahOemNavRail.NavItem(5, R.drawable.voyah_ic_steering_wheel, "Система")
        ));
        navRail.setSelectedIndex(0);
        LinearLayout.LayoutParams railLp = new LinearLayout.LayoutParams(
                dp(290), ViewGroup.LayoutParams.MATCH_PARENT);
        root.addView(navRail, railLp);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        VoyahOemTabBar tabBar = new VoyahOemTabBar(this);
        tabBar.setTabs(Arrays.<CharSequence>asList(
                "Режимы езды",
                "Ассистенты",
                "Подвеска",
                "Рекуперация"
        ));
        tabBar.setSelectedIndex(0);
        LinearLayout.LayoutParams tabLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(80));
        tabLp.bottomMargin = dp(28);
        content.addView(tabBar, tabLp);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(36), 0, 0, 0);
        content.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView segLabel = new TextView(this);
        segLabel.setText("VoyahOemSegmentBar — STYLE_PILL (с шевроном на «Собств.»)");
        segLabel.setTextColor(getColor(R.color.voyah_oem_text_secondary));
        segLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        LinearLayout.LayoutParams segLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        segLabelLp.bottomMargin = dp(10);
        body.addView(segLabel, segLabelLp);

        VoyahOemSegmentBar pillSeg = new VoyahOemSegmentBar(this);
        pillSeg.setStyle(VoyahOemSegmentBar.STYLE_PILL);
        pillSeg.setOptions(Arrays.asList(
                new VoyahOemSegmentBar.Option("Эко"),
                new VoyahOemSegmentBar.Option("Комфорт"),
                new VoyahOemSegmentBar.Option("Спорт"),
                new VoyahOemSegmentBar.Option("Собств.", 0, 22f, true)
        ));
        pillSeg.setSelectedIndex(3);
        LinearLayout.LayoutParams segLp = new LinearLayout.LayoutParams(
                dp(880), dp(72));
        segLp.bottomMargin = dp(32);
        body.addView(pillSeg, segLp);

        // Track slider card
        LinearLayout sliderCard = new LinearLayout(this);
        sliderCard.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(VoyahOemTokens.COLOR_TILE_BG);
        cardBg.setCornerRadius(dp(20));
        sliderCard.setBackground(cardBg);
        sliderCard.setPadding(dp(28), dp(24), dp(28), dp(24));

        VoyahOemTrackSlider chargeLimit = new VoyahOemTrackSlider(this);
        chargeLimit.setTitle("Лимит заряда батареи");
        chargeLimit.setValueText("80%");
        chargeLimit.setMinMaxLabels("60%", "100%");
        chargeLimit.setRange(60, 100);
        chargeLimit.setProgressSilently(80);
        LinearLayout.LayoutParams s1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        s1Lp.bottomMargin = dp(28);
        sliderCard.addView(chargeLimit, s1Lp);

        VoyahOemTrackSlider displayBrightness = new VoyahOemTrackSlider(this);
        displayBrightness.setTitle("Яркость дисплея");
        displayBrightness.setValueText("72%");
        displayBrightness.setMinMaxIcons(R.drawable.voyah_ic_sun_dim_oem, R.drawable.voyah_ic_sun_bright_oem);
        displayBrightness.setRange(0, 100);
        displayBrightness.setProgressSilently(72);
        sliderCard.addView(displayBrightness, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        body.addView(sliderCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(content, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        stage.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    // =========================================================================
    // 10: OEM Switch Rows, Settings Rows, Feature Cards & Pill Buttons
    // =========================================================================
    private void buildOemRowsAndCards(FrameLayout stage) {
        stage.setBackgroundColor(getColor(R.color.voyah_oem_screen_bg));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(40), dp(16), dp(40), dp(16));

        TextView header = new TextView(this);
        header.setText("VoyahOem* — Rows, Feature Cards & Pill Buttons");
        header.setTextColor(Color.WHITE);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        header.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = dp(12);
        root.addView(header, hlp);

        // Switch rows & Settings rows container
        LinearLayout rowsCard = new LinearLayout(this);
        rowsCard.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(VoyahOemTokens.COLOR_TILE_BG);
        cardBg.setCornerRadius(dp(20));
        rowsCard.setBackground(cardBg);

        VoyahOemSwitchRow swStart = new VoyahOemSwitchRow(this);
        swStart.setSwitchGravity(VoyahOemSwitchRow.SWITCH_START);
        swStart.setTitle("Автозапуск Voyah Audio Center");
        swStart.setSubtitle("Переключатель слева (SWITCH_START)");
        swStart.setCheckedSilently(true);
        compactSwitchRow(swStart);
        rowsCard.addView(swStart);

        VoyahOemSwitchRow swEnd = new VoyahOemSwitchRow(this);
        swEnd.setSwitchGravity(VoyahOemSwitchRow.SWITCH_END);
        swEnd.setTitle("Удержание полосы (LKA)");
        swEnd.setSubtitle("Переключатель справа (SWITCH_END)");
        swEnd.setCheckedSilently(false);
        compactSwitchRow(swEnd);
        rowsCard.addView(swEnd);

        VoyahOemSwitchRow swDisabled = new VoyahOemSwitchRow(this);
        swDisabled.setSwitchGravity(VoyahOemSwitchRow.SWITCH_END);
        swDisabled.setTitle("Ограничение мощности в городе");
        swDisabled.setSubtitle("Недоступно в режиме «Спорт»");
        swDisabled.setCheckedSilently(false);
        swDisabled.setEnabled(false);
        compactSwitchRow(swDisabled);
        rowsCard.addView(swDisabled);

        VoyahOemSettingsRow setChevron = new VoyahOemSettingsRow(this);
        setChevron.setTitle("Расписание зарядки и предпрогрева");
        setChevron.setDescription("Ежедневно к 08:00 · лимит 80%");
        setChevron.setShowChevron(true);
        setChevron.setShowDivider(true);
        compactSettingsRow(setChevron);
        rowsCard.addView(setChevron);

        VoyahOemSettingsRow setInfoOnly = new VoyahOemSettingsRow(this);
        setInfoOnly.setTitle("Версия прошивки мультимедиа");
        setInfoOnly.setDescription("Voyah Free H53 · Build 4.2.1 (информационная строка без шеврона)");
        setInfoOnly.setShowChevron(false);
        setInfoOnly.setShowDivider(false);
        compactSettingsRow(setInfoOnly);
        rowsCard.addView(setInfoOnly);

        LinearLayout.LayoutParams rowsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowsLp.bottomMargin = dp(16);
        root.addView(rowsCard, rowsLp);

        // 3-column Feature Cards row
        LinearLayout cardsRow = new LinearLayout(this);
        cardsRow.setOrientation(LinearLayout.HORIZONTAL);
        cardsRow.setBaselineAligned(false);

        VoyahOemFeatureCard fcActive = new VoyahOemFeatureCard(this);
        fcActive.setTitle("Адаптивный круиз");
        fcActive.setIllustration(R.drawable.voyah_ic_drive_comfort);
        fcActive.setCheckedSilently(true);
        fcActive.setShowSettings(true);
        fcActive.setShowInfo(true);
        fcActive.setPadding(dp(16), dp(14), dp(16), dp(12));
        LinearLayout.LayoutParams fc1Lp = new LinearLayout.LayoutParams(0, dp(180), 1f);
        fc1Lp.rightMargin = dp(18);
        cardsRow.addView(fcActive, fc1Lp);

        VoyahOemFeatureCard fcInactive = new VoyahOemFeatureCard(this);
        fcInactive.setTitle("Контроль слепых зон");
        fcInactive.setBadgeIcon(R.drawable.voyah_ic_drive_eco);
        fcInactive.setIllustration(R.drawable.voyah_ic_steering_wheel);
        fcInactive.setCheckedSilently(false);
        fcInactive.setShowSettings(false);
        fcInactive.setShowInfo(true);
        fcInactive.setPadding(dp(16), dp(14), dp(16), dp(12));
        LinearLayout.LayoutParams fc2Lp = new LinearLayout.LayoutParams(0, dp(180), 1f);
        fc2Lp.rightMargin = dp(18);
        cardsRow.addView(fcInactive, fc2Lp);

        VoyahOemFeatureCard fcDisabled = new VoyahOemFeatureCard(this);
        fcDisabled.setTitle("Автопарковка");
        fcDisabled.setIllustration(R.drawable.voyah_ic_booking);
        fcDisabled.setCheckedSilently(false);
        fcDisabled.setShowSettings(true);
        fcDisabled.setShowInfo(true);
        fcDisabled.setEnabled(false);
        fcDisabled.setPadding(dp(16), dp(14), dp(16), dp(12));
        LinearLayout.LayoutParams fc3Lp = new LinearLayout.LayoutParams(0, dp(180), 1f);
        cardsRow.addView(fcDisabled, fc3Lp);

        LinearLayout.LayoutParams cardsRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardsRowLp.bottomMargin = dp(16);
        root.addView(cardsRow, cardsRowLp);

        // Pill buttons row: enabled vs disabled
        LinearLayout btnRow = makeRow();
        ((LinearLayout.LayoutParams) btnRow.getLayoutParams()).bottomMargin = 0;
        btnRow.addView(makeOemPillButton("Сохранить", R.drawable.voyah_oem_pill_btn_primary, true));
        btnRow.addView(makeOemPillButton("Сохранить (off)", R.drawable.voyah_oem_pill_btn_primary, false));
        btnRow.addView(makeOemPillButton("Отмена", R.drawable.voyah_oem_pill_btn_secondary, true));
        btnRow.addView(makeOemPillButton("Отмена (off)", R.drawable.voyah_oem_pill_btn_secondary, false));
        root.addView(btnRow);

        stage.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void compactSwitchRow(VoyahOemSwitchRow row) {
        row.setMinimumHeight(dp(56));
        row.setPaddingRelative(dp(20), dp(6), dp(20), dp(6));
    }

    private void compactSettingsRow(VoyahOemSettingsRow row) {
        if (row.getChildCount() > 0) {
            View content = row.getChildAt(0);
            content.setMinimumHeight(dp(56));
            content.setPaddingRelative(dp(24), dp(8), dp(24), dp(8));
        }
    }

    private Button makeOemPillButton(String text, int bgRes, boolean enabled) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(enabled ? Color.WHITE : 0x66FFFFFF);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        b.setTypeface(VoyahOemTokens.regularTypeface());
        b.setBackgroundResource(bgRes);
        b.setPadding(dp(36), dp(12), dp(36), dp(12));
        b.setEnabled(enabled);
        b.setAlpha(enabled ? 1f : 0.55f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(58));
        lp.rightMargin = dp(16);
        b.setLayoutParams(lp);
        return b;
    }

    // =========================================================================
    // 11: OEM Analytics (Metric Summary, Stacked Bar) & Status Banners
    // =========================================================================
    private void buildOemAnalyticsAndStatus(FrameLayout stage) {
        stage.setBackgroundColor(getColor(R.color.voyah_oem_screen_bg));

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = makeVerticalPage("VoyahOem* — Analytics & Status Banners");

        VoyahOemMetricSummaryView metrics = new VoyahOemMetricSummaryView(this);
        metrics.setMetrics(Arrays.asList(
                new VoyahOemMetricSummaryView.Metric("37.7 км", "Пробег"),
                new VoyahOemMetricSummaryView.Metric("1.3 ч", "Время в пути"),
                new VoyahOemMetricSummaryView.Metric("36.5 кВт.ч/100км", "Средний расход")
        ));
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mLp.bottomMargin = dp(24);
        root.addView(metrics, mLp);

        LinearLayout barCard = new LinearLayout(this);
        barCard.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(VoyahOemTokens.COLOR_TILE_BG);
        cardBg.setCornerRadius(dp(20));
        barCard.setBackground(cardBg);
        barCard.setPadding(dp(28), dp(24), dp(28), dp(24));

        TextView barTitle = new TextView(this);
        barTitle.setText("Распределение расхода энергии");
        barTitle.setTextColor(VoyahOemTokens.COLOR_TEXT_PRIMARY);
        barTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        barTitle.setTypeface(VoyahOemTokens.regularTypeface());
        LinearLayout.LayoutParams btLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btLp.bottomMargin = dp(18);
        barCard.addView(barTitle, btLp);

        VoyahOemStackedBarView stackedBar = new VoyahOemStackedBarView(this);
        stackedBar.setBarHeightDp(18f);
        stackedBar.setLegendColumns(2);
        stackedBar.setSegments(Arrays.asList(
                new VoyahOemStackedBarView.Segment("Движение", "64%", 64f, 0xFF0088FF),
                new VoyahOemStackedBarView.Segment("Климат-контроль", "22%", 22f, 0xFF2EC4B6),
                new VoyahOemStackedBarView.Segment("Мультимедиа и свет", "9%", 9f, 0xFFF5A623),
                new VoyahOemStackedBarView.Segment("Подогревы", "5%", 5f, 0xFFFF6B6B)
        ));
        barCard.addView(stackedBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.bottomMargin = dp(24);
        root.addView(barCard, barLp);

        VoyahOemStatusBanner inlineBanner = new VoyahOemStatusBanner(this);
        inlineBanner.setText("Данные обновлены автоматически после завершения последней поездки.");
        inlineBanner.setShowInfo(true);
        inlineBanner.setCardStyle(false);
        LinearLayout.LayoutParams b1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        b1Lp.bottomMargin = dp(16);
        root.addView(inlineBanner, b1Lp);

        VoyahOemStatusBanner cardBanner = new VoyahOemStatusBanner(this);
        cardBanner.setText("Подогрев тяговой батареи активен · оптимальная температура будет достигнута через 12 мин.");
        cardBanner.setShowInfo(true);
        cardBanner.setCardStyle(true);
        root.addView(cardBanner, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        scroll.addView(root);
        stage.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    // =========================================================================
    // 12: OEM Audio Center Kit (Header, Scrollable TabBar, Card, Track Sliders)
    // =========================================================================
    private void buildOemAudioCenterKit(FrameLayout stage) {
        stage.setBackgroundColor(getColor(R.color.voyah_oem_screen_bg));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        VoyahOemHeader header = new VoyahOemHeader(this);
        header.setTitle("Voyah Audio Center");
        header.setShowBackButton(true);
        Button endPill = new Button(this);
        endPill.setText("Сохранить пресет");
        endPill.setTextColor(Color.WHITE);
        endPill.setAllCaps(false);
        endPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        endPill.setTypeface(VoyahOemTokens.regularTypeface());
        endPill.setBackgroundResource(R.drawable.voyah_oem_pill_btn_secondary);
        endPill.setPadding(dp(22), 0, dp(22), 0);
        endPill.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)));
        header.setEndView(endPill);
        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(72)));

        VoyahOemTabBar tabBar = new VoyahOemTabBar(this);
        tabBar.setScrollable(true);
        tabBar.setTextSizeSp(19f);
        tabBar.setTabs(Arrays.<CharSequence>asList(
                "Яндекс Музыка",
                "Навигация",
                "Bluetooth",
                "Радио",
                "Системные звуки",
                "Видеопоток"
        ));
        tabBar.setSelectedIndex(0);
        tabBar.setTabBadge(2, true);
        tabBar.setTabBadge(4, true);
        LinearLayout.LayoutParams tabLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
        tabLp.setMargins(dp(24), 0, dp(24), dp(20));
        root.addView(tabBar, tabLp);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(24), 0, dp(24), dp(24));

        VoyahOemCard settingsCard = new VoyahOemCard(this);
        settingsCard.setShowDividers(true);

        VoyahOemSettingsRow routeRow = new VoyahOemSettingsRow(this);
        routeRow.setIconRes(R.drawable.voyah_ic_drive_comfort);
        routeRow.setTitle("Маршрут звука");
        routeRow.setDescription("Направлять поток на все динамики салона");
        routeRow.setValueText("Мультимедиа");
        routeRow.setShowChevron(true);
        routeRow.setShowDivider(false);
        compactSettingsRow(routeRow);
        settingsCard.addView(routeRow);

        VoyahOemSettingsRow duckRow = new VoyahOemSettingsRow(this);
        duckRow.setIconRes(R.drawable.voyah_ic_adb_wifi);
        duckRow.setTitle("Приоритет источника");
        duckRow.setDescription("Приглушать музыку при подсказках навигации");
        duckRow.setValueText("Средний");
        duckRow.setShowChevron(true);
        duckRow.setShowDivider(false);
        compactSettingsRow(duckRow);
        settingsCard.addView(duckRow);

        VoyahOemSettingsRow crossRow = new VoyahOemSettingsRow(this);
        crossRow.setIconRes(R.drawable.voyah_ic_settings_gear);
        crossRow.setTitle("Кроссовер сабвуфера");
        crossRow.setValueText("80 Гц");
        crossRow.setShowChevron(false);
        crossRow.setShowDivider(false);
        compactSettingsRow(crossRow);
        settingsCard.addView(crossRow);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(20);
        body.addView(settingsCard, cardLp);

        VoyahOemCard sliderCard = new VoyahOemCard(this);
        sliderCard.setShowDividers(false);
        sliderCard.setPadding(dp(28), dp(22), dp(28), dp(22));

        VoyahOemTrackSlider enabledSlider = new VoyahOemTrackSlider(this);
        enabledSlider.setTitle("Громкость потока (Яндекс Музыка)");
        enabledSlider.setValueText("74%");
        enabledSlider.setMinMaxLabels("0%", "100%");
        enabledSlider.setRange(0, 100);
        enabledSlider.setProgressSilently(74);
        enabledSlider.setEnabled(true);
        LinearLayout.LayoutParams esLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        esLp.bottomMargin = dp(22);
        sliderCard.addView(enabledSlider, esLp);

        VoyahOemTrackSlider disabledSlider = new VoyahOemTrackSlider(this);
        disabledSlider.setTitle("Ограничение ночной громкости");
        disabledSlider.setValueText("40%");
        disabledSlider.setMinMaxLabels("0%", "100%");
        disabledSlider.setRange(0, 100);
        disabledSlider.setProgressSilently(40);
        disabledSlider.setEnabled(false);
        sliderCard.addView(disabledSlider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        body.addView(sliderCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        stage.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    // =========================================================================
    // 13: OEM Input Dialog (over Audio Center Kit background)
    // =========================================================================
    private void buildOemInputDialog(FrameLayout stage) {
        buildOemAudioCenterKit(stage);

        VoyahOemInputDialog dialog = new VoyahOemInputDialog(this);
        dialog.setTitle("Название стиля")
                .setMessage("Введите имя для нового пресета темы.")
                .setHint("Например: Night Obsidian")
                .setText("Midnight Blue")
                .setCancelButton("Отмена", () -> {})
                .setConfirmButton("Сохранить", text -> {})
                .show(stage);
    }

    // =========================================================================
    // Helpers
    // =========================================================================
    private VoyahOemTileView makeTile(String title, String subtitle, int iconRes, boolean active) {
        VoyahOemTileView tile = new VoyahOemTileView(this);
        tile.setTitleAndSubtitle(title, subtitle);
        tile.setIcon(iconRes);
        tile.setActive(active);
        return tile;
    }

    private LinearLayout makeVerticalPage(String title) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(48), dp(36), dp(48), dp(36));

        TextView header = new TextView(this);
        header.setText(title);
        header.setTextColor(Color.WHITE);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        header.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = dp(24);
        root.addView(header, hlp);
        return root;
    }

    private LinearLayout makeRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBaselineAligned(false);
        row.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(24);
        row.setLayoutParams(lp);
        return row;
    }

    private View labeledBox(String caption, View child, int widthDp, int heightDp) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        TextView label = new TextView(this);
        label.setText(caption);
        label.setTextColor(getColor(R.color.voyah_oem_text_secondary));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.bottomMargin = dp(8);
        box.addView(label, llp);

        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(dp(widthDp), dp(heightDp));
        box.addView(child, clp);

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.rightMargin = dp(24);
        blp.bottomMargin = dp(20);
        box.setLayoutParams(blp);
        return box;
    }

    private int dp(float v) {
        return VoyahOemTokens.dp2px(this, v);
    }
}
