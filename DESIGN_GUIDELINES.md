# Дизайн-гайдлайн OEM VOYAH (`voyah-ui-lib`)

> Авторитетная визуальная спецификация OEM-шторки и OLED-компонентов для библиотеки `dev.anomalyy.voyahlibui` (**VOYAH Free H53**).  
> Значения извлечены из нативного VOYAH Free `LY_Launcher.apk` (`com.voyah.os.carsystemui`) и `/system/etc/fonts.xml`. Все изменения OEM UI обязаны строго соответствовать этому документу.

---

## 1. Базовый принцип

- OEM-компоненты (`VoyahOem*`) воспроизводят **нативный VOYAH Free OEM SystemUI (`LY_Launcher`)**, а не типовые тёмные темы iOS, Material Design или стандартного Android.
- Companion-компоненты (`VoyahOled*`) используют true-black OLED-токены (`@color/voyah_oled_*`) для экранов настроек и вспомогательных окон.

---

## 2. Правило отсутствия обводок (Zero-Stroke Rule)

- **Никаких `<stroke>`**: OEM-плитки, слайдеры, сегментные переключатели, диалоги, попапы, контейнеры палитры и pill-кнопки действий **НИКОГДА** не используют обводки (`<stroke>`).
- Глубина и разделение слоёв достигаются исключительно контрастом поверхностей (`@color/voyah_oem_dialog_bg` `#FF23272A` / `@color/voyah_oem_tile_bg` `#802C323E`) и затемнением подложки (`@color/voyah_oem_scrim` `#D9090B0E`), а не рамками или контурами.
- Исключение — временный ghost-индикатор перетаскивания внутри `VoyahMatrixLayout` (`@drawable/voyah_oem_ghost_valid` и `@drawable/voyah_oem_ghost_invalid`), а также hairline-разделители в OLED Companion-токенах (`@drawable/voyah_oled_*`).

---

## 2.1. Жёсткое правило: никаких `CheckBox` (Zero-Checkbox Rule)

- **ЗАПРЕЩЕНО использовать `CheckBox`** в любых компонентах и диалогах библиотеки (`VoyahOem*` и `VoyahOled*`). Чекбоксы выглядят устаревшими и не соответствуют нативному UI автомобиля.
- Для любых бинарных переключателей используется **только `Switch`** в стиле VOYAH (`@drawable/voyah_oem_switch_track` / `@drawable/voyah_oem_switch_thumb` для OEM без `<stroke>`, `@drawable/voyah_oled_switch_track` / `@drawable/voyah_oled_switch_thumb` для OLED).
- Референсные скриншоты нативного приложения «Машина» (`com.voyah.car`): [docs/reference/mashina/](docs/reference/mashina/README.md).

---

## 3. Цветовая палитра (Night OEM)

| Элемент | Ресурс / значение | Скругление | Примечание |
|---|---|---|---|
| Фон шторки (Curtain base) | `@color/voyah_oem_curtain_bg` (`#FF191D22`) | — | Базовый фон развёрнутой шторки |
| Неактивная плитка / трек слайдера / контейнер сегментов | `@color/voyah_oem_tile_bg` (`#802C323E`) / `@drawable/voyah_oem_tile_bg` | `20dp` | Без `<stroke>` |
| Активная плитка / заполнение слайдера / выбранный сегмент | `@color/voyah_oem_tile_active` (`#FF0088FF`) / `@drawable/voyah_oem_tile_bg_active` | `20dp` | Без `<stroke>` |
| Поверхность диалога / попапа (`VoyahOemPickerDialog`, `VoyahOemConfirmDialog`) | `@color/voyah_oem_dialog_bg` (`#FF23272A`) / `@drawable/voyah_oem_dialog_card_bg` | `26dp` (все 4 угла) | Нейтральный угольный цвет (без синего оттенка), без `<stroke>` |
| Плавающая палитра редактирования (`VoyahOemPaletteView`) | `@color/voyah_oem_palette_bg` (`#F223272A`) / `@drawable/voyah_oem_palette_bg` | `26dp` (все 4 угла) | Без `<stroke>`; элементы в лотке палитры всегда рендерятся в неактивном состоянии `#802C323E` |
| Модальное затемнение (Scrim backdrop) | `@color/voyah_oem_scrim` (`#D9090B0E`) | — | 85% непрозрачности `#090B0E` |
| Второстепенная pill-кнопка диалога | `@drawable/voyah_oem_pill_btn_secondary` (`#14B9BABF → #248A8E99`, `angle="0"`) | `45dp` | Без `<stroke>` |
| Основная кнопка действия диалога | `@drawable/voyah_oem_pill_btn_primary` (`#FF0088FF`) | `45dp` | Без `<stroke>` |

---

## 4. Типографика (OEM `LY_Launcher`)

- **Семейство шрифтов**: системный `sans-serif` по умолчанию (**Roboto-Regular**, weight `400`).
  - **ЗАПРЕЩЕНО** использовать `sans-serif-medium` или `bold` для плиток шторки, слайдеров, сегментного переключателя и OEM-диалогов.
  - Примечание: `DFKingGothicSC14` в `/system/etc/fonts.xml` служит только CJK-фоллбэком; латиница и кириллица отображаются в Roboto.

| Элемент | Размер и начертание | Цвет / стиль | Параметры и правила |
|---|---|---|---|
| Подписи плиток (`VoyahOemTileView`) | `26sp` Regular (`sans-serif`) | `@style/VoyahOemTileTextStyle` (`#FFFFFFFF`) | Межстрочный интервал по умолчанию (`1.0`), `maxLines="3"`, `ellipsize="end"` |
| Слайдеры (`VoyahOemSliderView`) | `26sp` Regular (`sans-serif`) | `@color/voyah_oem_text_primary` (`#FFFFFFFF`) | — |
| Имя профиля пользователя | `26sp` Regular (`sans-serif`) | `@color/voyah_oem_text_profile` (`#FFD3D4D8`) | — |
| Сегментный переключатель (`VoyahOemSegmentBar`) | `26sp` Regular (`sans-serif`) | `@color/voyah_oem_text_segment` (`#CCFFFFFF`) | `19sp` допускается только при переносе в 2 строки |
| Заголовки диалогов и попапов | `28–30sp` Regular (`sans-serif`) | `#FFFFFFFF` | Выравнивание по центру, **БЕЗ** горизонтальной линии-разделителя под заголовком |
| Основной текст диалогов (`VoyahOemConfirmDialog`) | `22sp` Regular (`sans-serif`) | `@color/voyah_oem_text_body` (`#FFD6DCE8`) | `lineSpacingMultiplier="1.25"` |
| Кнопки действий диалога | `22–26sp` Regular (`sans-serif`) | `#FFFFFFFF` | `textAllCaps="false"`, `stateListAnimator="@null"`, высота `64–70dp` |
| Пункты списков в пикерах (`voyah_oem_picker_item.xml`) | `22sp` + `16sp` Regular (`sans-serif`) | `#FFFFFFFF` / `#CCFFFFFF` | Высота строки `72dp`; иконка `32dp`; векторная галочка `@drawable/voyah_ic_check_oem` (**никогда** не использовать сырые Unicode-символы `✓` / `✕`) |

---

## 5. Токены OLED Companion (`voyah_oled_*`)

Для экранов настроек и companion-интерфейсов используются отдельные true-black OLED-ресурсы (`@color/voyah_oled_*`, `@drawable/voyah_oled_*`, `@style/Theme.Voyah.Oled`, `@style/Theme.Voyah.Oled.TimePickerDialog`) с фоном `#000000` (`voyah_oled_bg_canvas`), поверхностями `#0A0A0C` / `#0D0D10` и акцентом `#0088FF` (`voyah_oled_accent_blue`).

---

## 6. Чек-лист проверки OEM-компонентов

- [ ] Отсутствуют `<stroke>`-обводки на плитках, диалогах, попапах, палитре и pill-кнопках.
- [ ] **Нет ни одного `CheckBox`** — все бинарные переключатели реализованы только через `Switch`.
- [ ] Для диалогов/попапов используется нейтральный `#FF23272A` (`@drawable/voyah_oem_dialog_card_bg`), для палитры `#F223272A` (`@drawable/voyah_oem_palette_bg`) со скруглением `26dp` на всех 4 углах и без разделителя под заголовком.
- [ ] Используется модальный scrim `#D9090B0E` (`@color/voyah_oem_scrim`).
- [ ] Применён системный `sans-serif` Regular (без `sans-serif-medium` и `bold`), базовый кегль подписей шторки — `26sp`.
- [ ] Вместо Unicode-символов (`✓`, `✕` и т. п.) используются векторные иконки (`@drawable/voyah_ic_check_oem`, `@drawable/voyah_ic_close_oem`).
- [ ] Элементы в палитре редактирования рендерятся только в нейтральном неактивном состоянии (`#802C323E`).
