# voyah-ui-lib

Zero-dependency Pure Android SDK UI library (`dev.anomalyy.voyahlibui`) for **VOYAH Free H53** (`minSdkVersion 28`, `targetSdkVersion 30`).  
Библиотека UI-компонентов на чистом Android SDK без зависимостей (без AndroidX, Material Components, Kotlin и Gradle) для **VOYAH Free H53**.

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
- `VoyahOemSegmentBar` — multi-segment selector bar (`#802C323E` container + `#FF0088FF` active pill).
- `VoyahOemPaletteView` — edit-mode drawer (`460dp`, `#F223272A`, `26dp` radius) for hidden tiles and widgets.
- `VoyahOemPickerDialog` — modal overlay picker (`#D9090B0E` scrim, `512dp` `#FF23272A` card, vector close/check icons, optional footer pill buttons).
- `VoyahOemConfirmDialog` — modal confirmation dialog (`640dp` `#FF23272A` card, optional checkbox, secondary/primary `45dp` pill buttons).

### OLED Companion (`VoyahOled*`)
- `VoyahOledToggleRow` — `76dp` true-black settings row with title, optional subtitle, ripple feedback, and custom `72×40dp` OLED switch.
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

### Storybook и скриншоты компонентов

В репозиторий добавлено минимальное APK-приложение сторибука (`storybook/`, собирается без Gradle через `aapt2 + javac + d8 + apksigner`) и скрипты для быстрой генерации скриншотов на подключенном автомобиле или Android-эмуляторе:

```bash
# Собрать APK сторибука (build/storybook/voyah-ui-storybook.apk)
./scripts/build_storybook.sh

# Снять все 8 экранов сторибука в docs/storybook/ и сгенерировать docs/storybook/README.md
./scripts/capture_storybook.sh -s aaeb4f94 --build

# Снять референсный скриншот открытого экрана нативного приложения «Машина» в docs/reference/mashina/
./scripts/capture_mashina_ref.sh -s aaeb4f94 main
```

Покрытые экраны сторибука:
- `01_oem_overview` — `VoyahMatrixLayout` (`5×4`) с плитками, слайдерами и сегментным переключателем
- `02_oem_tiles` — все состояния `VoyahOemTileView` (неактивная, активная, с подзаголовком, бейджи `+`/`—`, режим палитры)
- `03_oem_sliders` — `VoyahOemSliderView` (0%, 35%, 70%, 100%, режим редактирования)
- `04_oem_segments` — `VoyahOemSegmentBar` (текст, иконки + текст, 2 опции)
- `05_oem_palette` — `VoyahOemPaletteView` (`460dp`, `#F223272A`, элементы в нейтральном состоянии)
- `06_oem_picker_dialog` — `VoyahOemPickerDialog` (scrim `#D9090B0E`, карточка `#FF23272A`, векторная галочка, кнопки)
- `07_oem_confirm_dialog` — `VoyahOemConfirmDialog` (заголовок, текст, чекбокс, pill-кнопки)
- `08_oled_components` — `VoyahOledToggleRow`, кнопки, статус-пилюля и seekbar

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
