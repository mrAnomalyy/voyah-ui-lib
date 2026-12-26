#!/bin/bash
set -euo pipefail

# ==============================================================================
# Dynamic Landing Banner Generator for voyah-ui-lib Storybook
# Usage:
#   ./scripts/generate_landing_banner.sh
#   ./scripts/generate_landing_banner.sh --dir docs/storybook --out docs/storybook/hero_landing.png
# ==============================================================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LIB_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
SRC_DIR="$LIB_DIR/docs/storybook"
OUT_FILE=""

while [ $# -gt 0 ]; do
    case "$1" in
        --dir)
            SRC_DIR="$2"
            shift 2
            ;;
        --out)
            OUT_FILE="$2"
            shift 2
            ;;
        -h|--help)
            echo "Usage: $0 [--dir <storybook_dir>] [--out <output_png>]"
            exit 0
            ;;
        *)
            echo "ERROR: Unknown option: $1" >&2
            exit 1
            ;;
    esac
done

if [ -z "$OUT_FILE" ]; then
    OUT_FILE="$SRC_DIR/hero_landing.png"
fi

if ! command -v magick >/dev/null 2>&1; then
    if command -v convert >/dev/null 2>&1 && command -v identify >/dev/null 2>&1; then
        magick() {
            if [ "${1:-}" = "identify" ]; then
                shift
                identify "$@"
            else
                convert "$@"
            fi
        }
    else
        echo "ERROR: ImageMagick ('magick') is required but not installed." >&2
        exit 1
    fi
fi

if [ ! -d "$SRC_DIR" ]; then
    echo "ERROR: Source directory does not exist: $SRC_DIR" >&2
    exit 1
fi

OUT_BASENAME="$(basename "$OUT_FILE")"

# Collect sorted PNG screenshots excluding the banner itself
IMAGES=()
while IFS= read -r file; do
    base="$(basename "$file")"
    if [ "$base" = "hero_landing.png" ] || [ "$base" = "$OUT_BASENAME" ]; then
        continue
    fi
    IMAGES+=("$file")
done < <(find "$SRC_DIR" -maxdepth 1 -type f -name "*.png" | sort)

COUNT="${#IMAGES[@]}"
if [ "$COUNT" -eq 0 ]; then
    echo "ERROR: No PNG screenshots found in $SRC_DIR" >&2
    exit 1
fi

# Font selection (prefers macOS SFNS/HelveticaNeue, falls back cleanly)
pick_font() {
    for candidate in "$@"; do
        if [ -f "$candidate" ]; then
            echo "$candidate"
            return 0
        fi
    done
    # Fallback to ImageMagick font name lookup
    echo "Helvetica"
}

FONT_SANS="$(pick_font \
    "/System/Library/Fonts/SFNS.ttf" \
    "/System/Library/Fonts/HelveticaNeue.ttc" \
    "/System/Library/Fonts/Supplemental/Arial.ttf" \
    "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf" \
    "/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf" \
    "/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf")"

FONT_BOLD="$(pick_font \
    "/System/Library/Fonts/Supplemental/Arial Bold.ttf" \
    "/System/Library/Fonts/HelveticaNeue.ttc" \
    "/System/Library/Fonts/SFNS.ttf" \
    "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" \
    "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf" \
    "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf")"

FONT_MONO="$(pick_font \
    "/System/Library/Fonts/SFNSMono.ttf" \
    "/System/Library/Fonts/Menlo.ttc" \
    "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf" \
    "/usr/share/fonts/truetype/liberation/LiberationMono-Regular.ttf" \
    "/usr/share/fonts/truetype/noto/NotoSansMono-Regular.ttf" \
    "$FONT_SANS")"

# Convert filename like 01_oem_overview.png -> "01 · OEM Overview"
format_caption() {
    local base
    base="$(basename "$1" .png)"
    local prefix=""
    local rest="$base"
    if [[ "$base" =~ ^([0-9]+)_(.+)$ ]]; then
        prefix="${BASH_REMATCH[1]} · "
        rest="${BASH_REMATCH[2]}"
    fi
    local out=""
    local word
    IFS='_' read -ra words <<< "$rest"
    for word in "${words[@]}"; do
        case "$word" in
            oem|OEM) word="OEM" ;;
            oled|OLED) word="OLED" ;;
            ui|UI) word="UI" ;;
            api|API) word="API" ;;
            adb|ADB) word="ADB" ;;
            *)
                local first rest_w
                first="$(printf '%s' "${word:0:1}" | tr '[:lower:]' '[:upper:]')"
                rest_w="${word:1}"
                word="${first}${rest_w}"
                ;;
        esac
        if [ -n "$out" ]; then
            out="$out $word"
        else
            out="$word"
        fi
    done
    echo "${prefix}${out}"
}

# Temp workspace cleaned up on exit
TMP_DIR="$(mktemp -d "${TMPDIR:-/tmp}/voyah_banner.XXXXXX")"
trap 'rm -rf "$TMP_DIR"' EXIT

# Canvas dimensions (crisp 16:9 Retina)
CW=2400
CH=1350
PAD_X=72
INNER_W=$((CW - 2 * PAD_X)) # 2256

# Colors (VOYAH Free H53 obsidian + OEM blue)
BG_COLOR="#0B0E14"
CARD_BG="#12161F"
CARD_BORDER="#FFFFFF24"
ACCENT_BLUE="#0088FF"
TEXT_PRIMARY="#F5F7FA"
TEXT_SECONDARY="#8F9BB0"
TEXT_MUTED="#5C6678"

# 1. Build background canvas with subtle ambient glows
magick -size "${CW}x${CH}" "xc:${BG_COLOR}" \
    \( -size 1800x1200 "radial-gradient:#0088FF38-#0088FF00" \) \
    -gravity NorthEast -geometry +200-180 -compose Screen -composite \
    \( -size 1400x1000 "radial-gradient:#00C8FF1C-#00C8FF00" \) \
    -gravity SouthWest -geometry -120+80 -compose Screen -composite \
    \( -size 1200x700 "radial-gradient:#1E3A8A22-#1E3A8A00" \) \
    -gravity NorthWest -geometry +60-120 -compose Screen -composite \
    -compose Over \
    "$TMP_DIR/canvas.png"

# Helper: render a rounded screenshot card with border, subtle shadow, and pill caption
# Args: src_img target_w target_h radius caption badge_text is_hero out_png
render_card() {
    local src="$1"
    local w="$2"
    local h="$3"
    local r="$4"
    local caption="$5"
    local badge="$6"
    local is_hero="$7"
    local out="$8"

    local shadow_pad=18
    local rw=$((w - 2))
    local rh=$((h - 2))

    # Match card background seamlessly to screenshot corner color
    local edge_bg
    edge_bg="$(magick "$src" -crop 1x1+4+4 +repage -format "%[pixel:p{0,0}]" info: 2>/dev/null || echo "$CARD_BG")"

    # Build card interior preserving full aspect ratio (no cropping)
    magick -size "${w}x${h}" "xc:${edge_bg}" \
        \( "$src" -resize "${w}x${h}" \) -gravity Center -compose Over -composite \
        "$TMP_DIR/card_inner.png"

    # Build alpha mask with rounded corners
    magick -size "${w}x${h}" xc:black \
        -fill white -draw "roundrectangle 0,0 $((w-1)),$((h-1)) ${r},${r}" \
        "$TMP_DIR/card_mask.png"

    # Apply rounded mask
    magick "$TMP_DIR/card_inner.png" "$TMP_DIR/card_mask.png" \
        -alpha Off -compose CopyOpacity -composite \
        "$TMP_DIR/card_masked.png"

    # Draw subtle caption pill overlay (bottom-left)
    local cap_fs=17
    local cap_pad_x=14
    local cap_h=32
    local cap_bottom=14
    local cap_left=14
    local pill_fill="#0B0E14CC"
    local pill_stroke="#FFFFFF26"
    local text_color="#E6ECF5"

    if [ "$is_hero" -eq 1 ]; then
        cap_fs=21
        cap_pad_x=18
        cap_h=40
        cap_bottom=18
        cap_left=18
        pill_stroke="#0088FF88"
        text_color="#FFFFFF"
    fi

    # Render crisp caption pill with centered text
    magick -background none -font "$FONT_SANS" -pointsize "$cap_fs" \
        -fill "$text_color" label:"$caption" "$TMP_DIR/cap_lbl.png"
    local cap_tw
    cap_tw="$(magick identify -format "%w" "$TMP_DIR/cap_lbl.png")"
    local cap_pw=$((cap_tw + 2 * cap_pad_x))
    local cap_y1=$((h - cap_bottom - cap_h))
    local cap_pr=$((cap_h / 2))

    magick -size "${cap_pw}x${cap_h}" xc:none \
        -fill "$pill_fill" -stroke "$pill_stroke" -strokewidth 1 \
        -draw "roundrectangle 1,1 $((cap_pw - 2)),$((cap_h - 2)) ${cap_pr},${cap_pr}" \
        "$TMP_DIR/cap_lbl.png" -gravity Center -geometry +0-1 -compose Over -composite \
        "$TMP_DIR/cap_pill.png"

    magick "$TMP_DIR/card_masked.png" \
        "$TMP_DIR/cap_pill.png" -gravity NorthWest \
        -geometry "+${cap_left}+${cap_y1}" \
        -compose Over -composite \
        "$TMP_DIR/card_labeled.png"

    # Optional small top-left badge (e.g. FEATURED on hero)
    if [ -n "$badge" ]; then
        local b_fs=14
        magick -background none -font "$FONT_BOLD" -pointsize "$b_fs" \
            -fill "#FFFFFF" label:"$badge" "$TMP_DIR/badge_lbl.png"
        local b_tw
        b_tw="$(magick identify -format "%w" "$TMP_DIR/badge_lbl.png")"
        local b_pw=$((b_tw + 28))
        local b_h=28
        local b_pr=$((b_h / 2))
        magick -size "${b_pw}x${b_h}" xc:none \
            -fill "#0088FFEB" -stroke none \
            -draw "roundrectangle 0,0 $((b_pw - 1)),$((b_h - 1)) ${b_pr},${b_pr}" \
            "$TMP_DIR/badge_lbl.png" -gravity Center -geometry +0-1 -compose Over -composite \
            "$TMP_DIR/badge_pill.png"
        magick "$TMP_DIR/card_labeled.png" \
            "$TMP_DIR/badge_pill.png" -gravity NorthWest \
            -geometry "+18+18" \
            -compose Over -composite \
            "$TMP_DIR/card_labeled.png"
    fi

    # Add crisp subtle outer border stroke on the rounded card
    local border_col="$CARD_BORDER"
    local border_w=1
    if [ "$is_hero" -eq 1 ]; then
        border_col="#0088FF55"
        border_w=2
    fi

    magick "$TMP_DIR/card_labeled.png" \
        -fill none -stroke "$border_col" -strokewidth "$border_w" \
        -draw "roundrectangle 1,1 $((w-2)),$((h-2)) ${r},${r}" \
        "$TMP_DIR/card_bordered.png"

    # Add soft drop shadow around the card
    magick "$TMP_DIR/card_bordered.png" \
        \( +clone -background "#000000" -shadow 60x14+0+8 \) \
        +swap -background none -layers merge +repage \
        "$out"
}

# Helper: render a sleek spec/metadata card for filling an asymmetric bento slot
render_spec_card() {
    local w="$1"
    local h="$2"
    local r="$3"
    local total_screens="$4"
    local out="$5"

    magick -size "${w}x${h}" "xc:#0F141E" \
        \( -size "${w}x${h}" "radial-gradient:#0088FF2E-#0088FF00" \) \
        -gravity SouthEast -compose Screen -composite \
        -compose Over \
        "$TMP_DIR/spec_bg.png"

    magick "$TMP_DIR/spec_bg.png" \
        -font "$FONT_BOLD" -pointsize 14 -fill "#52AEFF" \
        -annotate +30+38 "ARCHITECTURE & DESIGN TOKENS" \
        -font "$FONT_BOLD" -pointsize 28 -fill "#F5F7FA" \
        -annotate +30+74 "Zero-Dependency UI Kit" \
        -font "$FONT_SANS" -pointsize 17 -fill "#9AA6BA" \
        -annotate +30+104 "aapt2 + javac + d8  ·  No Gradle, Kotlin or AndroidX" \
        -fill "#FFFFFF18" -stroke none \
        -draw "line 30,122 $((w-30)),122" \
        -fill "#802C323E" -stroke "#FFFFFF30" -strokewidth 1 \
        -draw "roundrectangle 30,140 54,164 6,6" \
        -font "$FONT_MONO" -pointsize 15 -fill "#DCE3ED" \
        -annotate +66+157 "#802C323E  OEM Surface" \
        -fill "#0088FF" -stroke "#FFFFFF30" -strokewidth 1 \
        -draw "roundrectangle 368,140 392,164 6,6" \
        -font "$FONT_MONO" -pointsize 15 -fill "#DCE3ED" \
        -annotate +404+157 "#0088FF  Active Blue" \
        -fill "#000000" -stroke "#FFFFFF4D" -strokewidth 1 \
        -draw "roundrectangle 30,176 54,200 6,6" \
        -font "$FONT_MONO" -pointsize 15 -fill "#DCE3ED" \
        -annotate +66+193 "#000000  True OLED" \
        -fill "#23272A" -stroke "#FFFFFF30" -strokewidth 1 \
        -draw "roundrectangle 368,176 392,200 6,6" \
        -font "$FONT_MONO" -pointsize 15 -fill "#DCE3ED" \
        -annotate +404+193 "#23272A  Modal Card" \
        -font "$FONT_MONO" -pointsize 14 -fill "#79869A" \
        -annotate +30+$((h-20)) "5x4 Matrix (248x120dp)  ·  ${total_screens} Screens  ·  1920x720" \
        "$TMP_DIR/spec_inner.png"

    magick -size "${w}x${h}" xc:black \
        -fill white -draw "roundrectangle 0,0 $((w-1)),$((h-1)) ${r},${r}" \
        "$TMP_DIR/spec_mask.png"

    magick "$TMP_DIR/spec_inner.png" "$TMP_DIR/spec_mask.png" \
        -alpha Off -compose CopyOpacity -composite \
        "$TMP_DIR/spec_masked.png"

    magick "$TMP_DIR/spec_masked.png" \
        -compose Over \
        -fill none -stroke "#0088FF55" -strokewidth 1 \
        -draw "roundrectangle 1,1 $((w-2)),$((h-2)) ${r},${r}" \
        \( +clone -background "#000000" -shadow 60x14+0+8 \) \
        +swap -background none -layers merge +repage \
        "$out"
}

# Helper: render a compact header pill badge
render_pill() {
    local text="$1"
    local bg="$2"
    local stroke="$3"
    local fg="$4"
    local out="$5"
    local fs=18
    local pad_x=20
    local h=40

    magick -background none -font "$FONT_SANS" -pointsize "$fs" \
        -fill "$fg" label:"$text" "$TMP_DIR/pill_lbl.png"
    local tw
    tw="$(magick identify -format "%w" "$TMP_DIR/pill_lbl.png")"
    local pw=$((tw + 2 * pad_x))
    local pr=$((h / 2))

    magick -size "${pw}x${h}" xc:none \
        -fill "$bg" -stroke "$stroke" -strokewidth 1 \
        -draw "roundrectangle 1,1 $((pw-2)),$((h-2)) ${pr},${pr}" \
        "$TMP_DIR/pill_lbl.png" -gravity Center -geometry +0-1 -compose Over -composite \
        "$out"
}

# 2. Compose header
cp "$TMP_DIR/canvas.png" "$TMP_DIR/work.png"

# Accent bar + title + subtitle
magick "$TMP_DIR/work.png" \
    -fill "$ACCENT_BLUE" -stroke none \
    -draw "roundrectangle ${PAD_X},46 $((PAD_X + 6)),124 3,3" \
    -font "$FONT_BOLD" -pointsize 50 -fill "$TEXT_PRIMARY" \
    -annotate +$((PAD_X + 24))+86 "voyah-ui-lib" \
    -font "$FONT_SANS" -pointsize 22 -fill "$TEXT_SECONDARY" \
    -annotate +$((PAD_X + 24))+120 "Zero-dependency Pure Android SDK UI Library  ·  VOYAH Free H53" \
    -fill none -stroke "#FFFFFF18" -strokewidth 1 \
    -draw "line ${PAD_X},146 $((CW - PAD_X)),146" \
    "$TMP_DIR/work.png"

# Right-aligned header pills
BADGE_LABELS=(
    "API 28–30"
    "Pure Java"
    "OEM + OLED"
    "${COUNT} Storybook Screens"
)
BADGE_FILES=()
for i in "${!BADGE_LABELS[@]}"; do
    bfile="$TMP_DIR/pill_${i}.png"
    if [ "$i" -eq $((${#BADGE_LABELS[@]} - 1)) ]; then
        render_pill "${BADGE_LABELS[$i]}" "#0088FF2B" "#0088FF80" "#69BAFF" "$bfile"
    else
        render_pill "${BADGE_LABELS[$i]}" "#FFFFFF10" "#FFFFFF26" "#D5DCE6" "$bfile"
    fi
    BADGE_FILES+=("$bfile")
done

# Composite pills right-to-left
CUR_X=$((CW - PAD_X))
PILL_Y=64
for ((i = ${#BADGE_FILES[@]} - 1; i >= 0; i--)); do
    pw="$(magick identify -format "%w" "${BADGE_FILES[$i]}")"
    CUR_X=$((CUR_X - pw))
    magick "$TMP_DIR/work.png" "${BADGE_FILES[$i]}" \
        -gravity NorthWest -geometry "+${CUR_X}+${PILL_Y}" -compose Over -composite \
        "$TMP_DIR/work.png"
    CUR_X=$((CUR_X - 12))
done

# Helper: composite a shadowed card so its visible top-left sits cleanly at (x, y)
place_card() {
    local card_png="$1"
    local x="$2"
    local y="$3"
    # Shadow offset in magick (-shadow 60x14+0+8) expands ~28px left/top (sigma*2)
    local offset_x=28
    local offset_y=20
    magick "$TMP_DIR/work.png" "$card_png" \
        -gravity NorthWest -geometry "+$((x - offset_x))+$((y - offset_y))" \
        -compose Over -composite \
        "$TMP_DIR/work.png"
}

# 3. Dynamic Bento Layout
if [ "$COUNT" -eq 1 ]; then
    hero_w=2048
    hero_h=768
    hero_x=$(((CW - hero_w) / 2))
    hero_y=280
    cap="$(format_caption "${IMAGES[0]}")"
    render_card "${IMAGES[0]}" "$hero_w" "$hero_h" 24 "$cap" "FEATURED" 1 "$TMP_DIR/card_0.png"
    place_card "$TMP_DIR/card_0.png" "$hero_x" "$hero_y"
elif [ "$COUNT" -eq 2 ]; then
    w=1112
    h=417
    gap=32
    y=$(((1350 - h) / 2 + 20))
    for i in 0 1; do
        cap="$(format_caption "${IMAGES[$i]}")"
        x=$((PAD_X + i * (w + gap)))
        render_card "${IMAGES[$i]}" "$w" "$h" 18 "$cap" "" $((i == 0 ? 1 : 0)) "$TMP_DIR/card_${i}.png"
        place_card "$TMP_DIR/card_${i}.png" "$x" "$y"
    done
elif [ "$COUNT" -eq 3 ]; then
    hero_w=1504
    hero_h=564
    gap=32
    right_w=720
    right_h=270
    vgap=24
    y=360
    render_card "${IMAGES[0]}" "$hero_w" "$hero_h" 20 "$(format_caption "${IMAGES[0]}")" "FEATURED" 1 "$TMP_DIR/card_0.png"
    place_card "$TMP_DIR/card_0.png" "$PAD_X" "$y"
    render_card "${IMAGES[1]}" "$right_w" "$right_h" 16 "$(format_caption "${IMAGES[1]}")" "" 0 "$TMP_DIR/card_1.png"
    place_card "$TMP_DIR/card_1.png" "$((PAD_X + hero_w + gap))" "$y"
    render_card "${IMAGES[2]}" "$right_w" "$right_h" 16 "$(format_caption "${IMAGES[2]}")" "" 0 "$TMP_DIR/card_2.png"
    place_card "$TMP_DIR/card_2.png" "$((PAD_X + hero_w + gap))" "$((y + right_h + vgap))"
else
    # Row 1: Featured hero (left, 1504x564) + 2 stacked previews (right, 720x270 each)
    hero_y=170
    hero_w=1504
    hero_h=564
    hgap=32
    right_x=$((PAD_X + hero_w + hgap))
    right_w=720
    right_h=270
    vgap=24

    render_card "${IMAGES[0]}" "$hero_w" "$hero_h" 20 "$(format_caption "${IMAGES[0]}")" "FEATURED" 1 "$TMP_DIR/card_0.png"
    place_card "$TMP_DIR/card_0.png" "$PAD_X" "$hero_y"

    render_card "${IMAGES[1]}" "$right_w" "$right_h" 16 "$(format_caption "${IMAGES[1]}")" "" 0 "$TMP_DIR/card_1.png"
    place_card "$TMP_DIR/card_1.png" "$right_x" "$hero_y"

    render_card "${IMAGES[2]}" "$right_w" "$right_h" 16 "$(format_caption "${IMAGES[2]}")" "" 0 "$TMP_DIR/card_2.png"
    place_card "$TMP_DIR/card_2.png" "$right_x" "$((hero_y + right_h + vgap))"

    # Remaining images in balanced bento rows flush with margins (x=72..2328)
    rem=$((COUNT - 3))
    cols=3
    if [ "$rem" -ge 7 ]; then
        cols=4
    elif [ "$rem" -le 2 ]; then
        cols="$rem"
    fi
    rows=$(((rem + cols - 1) / cols))

    grid_top=764
    grid_bottom=1282
    grid_avail_h=$((grid_bottom - grid_top))
    grid_vgap=22
    grid_hgap=24
    cell_w=$(((INNER_W - (cols - 1) * grid_hgap) / cols))
    cell_h=$(((grid_avail_h - (rows - 1) * grid_vgap) / rows))

    for ((idx = 0; idx < rem; idx++)); do
        img_idx=$((idx + 3))
        r_idx=$((idx / cols))
        c_idx=$((idx % cols))
        cx=$((PAD_X + c_idx * (cell_w + grid_hgap)))
        cy=$((grid_top + r_idx * (cell_h + grid_vgap)))
        render_card "${IMAGES[$img_idx]}" "$cell_w" "$cell_h" 16 "$(format_caption "${IMAGES[$img_idx]}")" "" 0 "$TMP_DIR/card_${img_idx}.png"
        place_card "$TMP_DIR/card_${img_idx}.png" "$cx" "$cy"
    done

    # If last row has exactly 1 empty slot (e.g. 8 total -> 3+2), add a sleek spec card
    last_row_count=$((rem % cols))
    if [ "$last_row_count" -ne 0 ] && [ "$((cols - last_row_count))" -eq 1 ] && [ "$cols" -eq 3 ] && [ "$cell_h" -ge 220 ]; then
        spec_x=$((PAD_X + last_row_count * (cell_w + grid_hgap)))
        spec_y=$((grid_top + (rows - 1) * (cell_h + grid_vgap)))
        render_spec_card "$cell_w" "$cell_h" 16 "$COUNT" "$TMP_DIR/card_spec.png"
        place_card "$TMP_DIR/card_spec.png" "$spec_x" "$spec_y"
    fi
fi

# 4. Footer metadata line
FOOTER_TEXT="Auto-generated from Storybook screenshots  ·  docs/storybook/  ·  ./scripts/generate_landing_banner.sh"
magick "$TMP_DIR/work.png" \
    -font "$FONT_SANS" -pointsize 16 -fill "$TEXT_MUTED" \
    -gravity South -annotate +0+20 "$FOOTER_TEXT" \
    -depth 8 -strip \
    "$OUT_FILE"

echo "Generated landing banner: $OUT_FILE ($COUNT screenshots, ${CW}x${CH})"
