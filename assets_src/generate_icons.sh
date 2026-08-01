#!/bin/bash
set -e

RES_DIR="../app/src/main/res"

# Adaptive icon sizes
declare -A ADAPTIVE_SIZES=(
    ["mdpi"]=108
    ["hdpi"]=162
    ["xhdpi"]=216
    ["xxhdpi"]=324
    ["xxxhdpi"]=432
)

# Legacy icon sizes
declare -A LEGACY_SIZES=(
    ["mdpi"]=48
    ["hdpi"]=72
    ["xhdpi"]=96
    ["xxhdpi"]=144
    ["xxxhdpi"]=192
)

echo "Cleaning up images..."
# Foreground: strip any dirty alpha, ensure PNG32
convert icon.png -background none -alpha on PNG32:clean_foreground.png
# Background: remove alpha, make RGB
convert background.png -alpha off PNG24:clean_background.png

echo "Generating Adaptive Icons..."
for DENSITY in "${!ADAPTIVE_SIZES[@]}"; do
    SIZE=${ADAPTIVE_SIZES[$DENSITY]}
    OUT_DIR="$RES_DIR/mipmap-$DENSITY"
    mkdir -p "$OUT_DIR"
    
    # Adaptive Foreground & Background
    convert clean_foreground.png -resize ${SIZE}x${SIZE} PNG32:"$OUT_DIR/ic_launcher_foreground.png"
    convert clean_background.png -resize ${SIZE}x${SIZE}\! PNG24:"$OUT_DIR/ic_launcher_background.png"
done

echo "Generating Legacy Icons..."
# Create a master composited image for legacy
convert clean_background.png -resize 432x432\! temp_bg.png
convert clean_foreground.png -resize 432x432 temp_fg.png
convert temp_bg.png temp_fg.png -gravity center -composite temp_composited.png

# Legacy icons shouldn't have the huge adaptive padding. 
# The safe zone is 66% (288 on 432). Let's crop the center 324x324.
convert temp_composited.png -gravity center -crop 324x324+0+0 +repage temp_legacy_base.png

# Round mask for ic_launcher_round.png
convert -size 324x324 canvas:none -fill white -draw "circle 162,162 162,0" temp_mask.png
convert temp_legacy_base.png temp_mask.png -alpha Set -compose Dst_In -composite temp_legacy_round.png

for DENSITY in "${!LEGACY_SIZES[@]}"; do
    SIZE=${LEGACY_SIZES[$DENSITY]}
    OUT_DIR="$RES_DIR/mipmap-$DENSITY"
    
    # Legacy Square
    convert temp_legacy_base.png -resize ${SIZE}x${SIZE} PNG32:"$OUT_DIR/ic_launcher.png"
    
    # Legacy Round
    convert temp_legacy_round.png -resize ${SIZE}x${SIZE} PNG32:"$OUT_DIR/ic_launcher_round.png"
done

rm temp_*.png clean_*.png
echo "All icons generated successfully!"
