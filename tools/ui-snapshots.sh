#!/usr/bin/env bash
# Semi-automatic UI check on a real Karoo, driven by the debug-only demo light.
#
# Steps every demo state, screenshots the Karoo and compares each shot against a reference
# image. Needs: adb, ImageMagick (`magick`), a USB-connected Karoo with a DEBUG build,
# "B54 Demo" paired under Sensors, and the test ride page with the B54 fields on screen.
#
#   tools/ui-snapshots.sh            # compare against docs/ui-reference/, exit 1 on a diff
#   tools/ui-snapshots.sh --update   # accept the current shots as the new references
#
# Env: REF_DIR / OUT_DIR (override the folders), MASK_TOP (px at the top to ignore: status bar
# + the "Acquiring GPS" banner, measured on a Karoo 3 at 480x800; default 112), FUZZ (% colour tolerance,
# default 5), MAX_DIFF_PX (pixels allowed to differ, default 50).
set -euo pipefail

cd "$(dirname "$0")/.."
REF_DIR=${REF_DIR:-docs/ui-reference}
OUT_DIR=${OUT_DIR:-app/build/ui-snapshots}
MASK_TOP=${MASK_TOP:-112}
FUZZ=${FUZZ:-5}
MAX_DIFF_PX=${MAX_DIFF_PX:-50}
UPDATE=false
[[ "${1:-}" == "--update" ]] && UPDATE=true

# shot name | demo state | seconds to wait before the screenshot
# The reserve alert shows for 30 s right after entering reserve, so it gets an early shot,
# then a late one once it is gone. "disconnected" waits out the 12 s SEARCHING debounce.
STEPS=(
  "normal|normal|4"
  "low|low|4"
  "max|max|4"
  "charging|charging|4"
  "reserve-alert|reserve|3"
  "reserve|reserve|30"
  "disconnected|disconnected|15"
)

demo() { adb shell am broadcast -a io.github.gitgeshizzle.karoob54.DEMO --es state "$1" >/dev/null; }

adb get-state >/dev/null
mkdir -p "$OUT_DIR/current" "$OUT_DIR/diff" "$REF_DIR"

# Start from a non-reserve state so the one-time reserve alert fires during the run.
demo normal
sleep 4

failed=()
for step in "${STEPS[@]}"; do
  IFS='|' read -r name state wait <<<"$step"
  demo "$state"
  sleep "$wait"
  cur="$OUT_DIR/current/$name.png"
  adb exec-out screencap -p >"$cur"
  echo -n "$name: "

  ref="$REF_DIR/$name.png"
  if $UPDATE || [[ ! -f "$ref" ]]; then
    cp "$cur" "$ref"
    echo "reference saved"
    continue
  fi

  # Black out the status bar (clock, GPS, Karoo battery) on copies of both images, then
  # count differing pixels. compare prints the count on stderr and exits 1 on a difference.
  # Forced to 24-bit RGB: compare miscounts a grayscale PNG against a colour one.
  mask() { magick "$1" -alpha off -fill black -draw "rectangle 0,0 100000,$((MASK_TOP - 1))" "PNG24:$2"; }
  mask "$ref" "$OUT_DIR/diff/.ref.png"
  mask "$cur" "$OUT_DIR/diff/.cur.png"
  diff_px=$(magick compare -metric AE -fuzz "$FUZZ%" \
    "$OUT_DIR/diff/.ref.png" "$OUT_DIR/diff/.cur.png" "$OUT_DIR/diff/$name.png" 2>&1 >/dev/null || true)
  diff_px=${diff_px%% *}
  if [[ "${diff_px%.*}" =~ ^[0-9]+$ ]] && (( ${diff_px%.*} <= MAX_DIFF_PX )); then
    echo "ok ($diff_px px)"
  else
    echo "DIFF ($diff_px px) -> $OUT_DIR/diff/$name.png"
    failed+=("$name")
  fi
done

demo normal
if (( ${#failed[@]} )); then
  echo "Changed: ${failed[*]} — review the diffs; rerun with --update to accept."
  exit 1
fi
echo "All shots match."
