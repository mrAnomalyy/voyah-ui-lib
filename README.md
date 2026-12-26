# voyah-ui-lib

Zero-dependency Pure Android SDK UI library (`dev.anomalyy.voyahlibui`) for **VOYAH Free H53** (`minSdkVersion 28`, `targetSdkVersion 30`).  
Библиотека UI-компонентов на чистом Android SDK без зависимостей (без AndroidX, Material Components, Kotlin и Gradle) для **VOYAH Free H53**.

![voyah-ui-lib Storybook Showcase](docs/storybook/hero_landing.png)

---

## Особенности / Highlights

- **Zero dependencies**: only `android.jar` (Android API 28–30), built directly with `aapt2 + javac + d8`.
- **OEM VOYAH (`VoyahOem*`)**: pixel-faithful SystemUI (`LY_Launcher`) surfaces (`#802C323E`, `#FF0088FF`, `#FF23272A`, `#F223272A`, `#D9090B0E`), zero `<stroke>` borders, `sans-serif` Regular typography (`26sp`), and `5×4` unified matrix geometry (`248×120dp` cells, `20dp` gaps).
- **True OLED Companion (`VoyahOled*`)**: true-black `#000000` automotive AAOS settings surfaces, toggles, seekbars, pills, and themes.
- Detailed visual rules: [DESIGN_GUIDELINES.md](DESIGN_GUIDELINES.md).

---

## Компоненты / Components

### OEM Curtain & Dialogs (`VoyahOem*` / `VoyahMatrixLayout`)
- `VoyahMatrixLayout` — discrete multi-span `5×4` matrix container (`MatrixConfig.unified5x4()`) with drag-and-drop ghost previews, reflow, and spring rollback.
- `VoyahOemTileView` — `1×1` (`248×120dp`) interactive tile with icon, `26sp` Regular label, active/selected state, and edit-mode `+` / `—` badges.
- `VoyahOemSliderView` — full-bleed `20dp`-radius progress slider (`SeekBar` + icon + label + edit touch shield).
- `VoyahOemSegmentBar` — multi-segment selector bar (`#802C323E` container + `#FF0088FF` active pill; supports `STYLE_CURTAIN` and `STYLE_PILL` with optional trailing chevron).
- `VoyahOemPaletteView` — edit-mode drawer (`460dp`, `#F223272A`, `26dp` radius) for hidden tiles and widgets.
- `VoyahOemPickerDialog` — modal overlay picker (`#D9090B0E` scrim, `512dp` `#FF23272A` card, vector close/check icons, optional footer pill buttons).
- `VoyahOemConfirmDialog` — modal confirmation dialog (`640dp` `#FF23272A` card, optional switch/checkbox, custom `setContentView(View)`, `showAsDialog()`, `setCancelable(boolean)`, secondary/primary pill buttons).
- `VoyahOemInputDialog` — builder-style OEM text input dialog wrapping `VoyahOemConfirmDialog` with a styled single-line `EditText` (`#802C323E`, `16dp` corners, `22sp` Regular text).

### OEM Full-Screen `com.voyah.car` (`VoyahOem*`)
- `VoyahOemHeader` — navigation header (`72dp` min height) with optional `48dp` back button, `30sp` Regular title, and optional trailing slot (`setEndView`).
- `VoyahOemCard` — borderless grouped card container (`#FF14171D`, `20dp` corners) with automatic `1dp` hairline dividers between visible child rows.
- `VoyahOemNavRail` — left vertical navigation rail (`140dp` typical) with soft translucent active card and `#FF0088FF` icon/label tint.
- `VoyahOemTabBar` — top horizontal underline tab bar with animated `#FF0088FF` indicator over a subtle hairline divider; supports horizontal scrolling (`setScrollable(true)`), `setTextSizeSp(float)`, and per-tab dot badges (`setTabBadge(int, boolean)`).
- `VoyahOemTrackSlider` — thin horizontal track slider with white circular thumb (zero border), optional min/max text labels or icons, `OnTrackingListener`, `getSeekBar()`, and disabled state via `setEnabled(boolean)`.
- `VoyahOemSwitchRow` — zero-stroke OEM switch row supporting `SWITCH_START`, `SWITCH_END`, and disabled state.
- `VoyahOemSettingsRow` — settings/info list row with optional leading icon (`setIconRes`/`setIconDrawable`), title, optional multi-line description, optional trailing value (`setValueText`), trailing chevron, and hairline bottom divider.
- `VoyahOemFeatureCard` — driving assistant / feature card with switch, optional badge, info icon, center illustration, and settings gear button.
- `VoyahOemMetricSummaryView` — nested rounded KPI summary container (`#FF14181E`, `18dp` radius) with equal-weight metric columns and optional vertical dividers.
- `VoyahOemStackedBarView` — horizontal proportional stacked bar chart with clipped rounded outer ends and a multi-column legend.
- `VoyahOemStatusBanner` — compact status banner with optional clickable info icon in inline or `cardStyle` mode.

### OLED Companion (`VoyahOled*`)
- `VoyahOledCard` — true-black grouped card container backed by `R.drawable.voyah_oled_card` with automatic `1dp` hairline dividers between visible child rows.
- `VoyahOledToggleRow` — `76dp` true-black settings row with optional leading icon (`setIconRes`/`setIconDrawable`), title, optional subtitle, optional trailing value (`setValueText`), ripple feedback, and custom `72×40dp` OLED switch.
- Themes & Drawables: `Theme.Voyah.OemOverlay`, `Theme.Voyah.Oled`, `Theme.Voyah.Oled.TimePickerDialog`, `voyah_oled_*` cards, buttons, chips, segment tabs, seekbar, and switch drawables.

---

## Сборка / Build

Сборка `build/voyah-ui-lib.jar` и `build/voyah-ui-lib.aar` выполняется скриптом:

```bash
./scripts/build_lib.sh
```

Выходные артефакты / Artifacts:
- `build/voyah-ui-lib.jar` — скомпилированные классы `dev.anomalyy.voyahlibui`
- `build/voyah-ui-lib.aar` — Android Archive (манифест, `classes.jar`, `res/`, `R.txt`)

---

## Быстрый старт / Quick Usage

### JitPack / Gradle
```gradle
// settings.gradle
dependencyResolutionManagement {
    repositories {
        maven { url 'https://jitpack.io' }
    }
}

// module build.gradle
dependencies {
    implementation 'com.github.mrAnomalyy:voyah-ui-lib:v0.2.0'
}
```

### Storybook и скриншоты компонентов

В репозиторий добавлено минимальное APK-приложение сторибука (`storybook/`, собирается без Gradle через `aapt2 + javac + d8 + apksigner`) и скрипты для быстрой генерации скриншотов на подключенном автомобиле или Android-эмуляторе:

```bash
# Собрать APK сторибука (build/storybook/voyah-ui-storybook.apk)
./scripts/build_storybook.sh

# Снять все 13 экранов сторибука в docs/storybook/ и сгенерировать docs/storybook/README.md + hero_landing.png
./scripts/capture_storybook.sh -s aaeb4f94 --build

# Пересобрать только лендинг-баннер hero_landing.png из текущих скриншотов (требуется ImageMagick / magick)
./scripts/generate_landing_banner.sh

# Снять референсный скриншот открытого экрана нативного приложения «Машина» в docs/reference/mashina/
./scripts/capture_mashina_ref.sh -s aaeb4f94 main
```

#### Рендер без автомобиля и эмулятора (Docker / CI)

```bash
# Собрать/переиспользовать Docker-образ и сгенерировать скриншоты + hero_landing.png (Colima, Docker Desktop, OrbStack, Linux)
./scripts/render_storybook_docker.sh
```

При push в `main`/`master` с изменениями в `src/`, `storybook/`, `scripts/generate_landing_banner.sh`, `tools/snapshot-runner/` или `Dockerfile` скриншоты и баннер автоматически пересобираются через `.github/workflows/storybook-screenshots.yml`.

Полная галерея всех скриншотов: [docs/storybook/README.md](docs/storybook/README.md).

Покрытые экраны сторибука:
- `01_oem_overview` — `VoyahMatrixLayout` (`5×4`) с плитками, слайдерами и сегментным переключателем
- `02_oem_tiles` — все состояния `VoyahOemTileView` (неактивная, активная, с подзаголовком, бейджи `+`/`—`, режим палитры)
- `03_oem_sliders` — `VoyahOemSliderView` (0%, 35%, 70%, 100%, режим редактирования)
- `04_oem_segments` — `VoyahOemSegmentBar` (текст, иконки + текст, 2 опции)
- `05_oem_palette` — `VoyahOemPaletteView` (`460dp`, `#F223272A`, элементы в нейтральном состоянии)
- `06_oem_picker_dialog` — `VoyahOemPickerDialog` (scrim `#D9090B0E`, карточка `#FF23272A`, векторная галочка, кнопки)
- `07_oem_confirm_dialog` — `VoyahOemConfirmDialog` (заголовок, текст, чекбокс, pill-кнопки)
- `08_oled_components` — `VoyahOledToggleRow`, кнопки, статус-пилюля и seekbar
- `09_oem_nav_and_tabs` — `VoyahOemNavRail`, `VoyahOemTabBar`, `VoyahOemSegmentBar` (`STYLE_PILL` с шевроном) и `VoyahOemTrackSlider` (подписи и иконки)
- `10_oem_rows_and_cards` — `VoyahOemSwitchRow`, `VoyahOemSettingsRow`, `VoyahOemFeatureCard` и `voyah_oem_pill_btn_primary`/`secondary` (enabled/disabled)
- `11_oem_analytics_and_status` — `VoyahOemMetricSummaryView`, `VoyahOemStackedBarView` и `VoyahOemStatusBanner` (inline и `cardStyle`)
- `12_oem_audio_center_kit` — `VoyahOemHeader`, скроллируемый `VoyahOemTabBar` (`19sp` + бейджи), `VoyahOemCard` с `VoyahOemSettingsRow` (иконка + значение) и `VoyahOemTrackSlider` (enabled/disabled)
- `13_oem_input_dialog` — `VoyahOemInputDialog` поверх экрана `12_oem_audio_center_kit`

### `VoyahMatrixLayout` & `VoyahOemTileView`
```java
VoyahMatrixLayout matrix = findViewById(R.id.grid_tiles);
matrix.setConfig(VoyahMatrixLayout.MatrixConfig.unified5x4());

VoyahOemTileView tile = new VoyahOemTileView(context);
tile.setTitle("Wi-Fi");
tile.setIcon(R.drawable.voyah_ic_adb_wifi);
tile.setActive(true);
```

### `VoyahOemSliderView` & `VoyahOemSegmentBar`
```java
VoyahOemSliderView brightness = new VoyahOemSliderView(context);
brightness.setLabel("Яркость экрана");
brightness.setProgress(70);

VoyahOemSegmentBar evMode = new VoyahOemSegmentBar(context);
```

### `VoyahOemPickerDialog` & `VoyahOemConfirmDialog`
```java
VoyahOemPickerDialog picker = new VoyahOemPickerDialog(context);
// Uses R.layout.voyah_oem_picker_dialog and R.layout.voyah_oem_picker_item

VoyahOemConfirmDialog confirm = new VoyahOemConfirmDialog(context);
// Uses R.layout.voyah_oem_confirm_dialog
```

### `VoyahOemPaletteView` & `VoyahOledToggleRow`
```java
VoyahOemPaletteView palette = new VoyahOemPaletteView(context);
// Uses R.layout.voyah_oem_palette

VoyahOledToggleRow row = new VoyahOledToggleRow(context);
// Uses R.layout.voyah_oled_toggle_row
```
