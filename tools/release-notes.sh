#!/usr/bin/env bash
# Prints the CHANGELOG.md section of a release tag, for the release notes.
#
#   tools/release-notes.sh v1.0.1           # Markdown (GitHub release)
#   tools/release-notes.sh v1.0.1 --plain   # plain text (Karoo manifest "releaseNotes")
#
# Exits 1 if CHANGELOG.md has no (or an empty) "## <tag>" section, so a release can't go
# out without notes.
set -euo pipefail

tag=${1:?usage: release-notes.sh <tag> [--plain]}
cd "$(dirname "$0")/.."

# Lines after "## <tag>" up to the next "## " heading, without leading/trailing blank lines.
notes=$(awk -v h="## $tag" '
  $0 == h { on = 1; next }
  on && /^## / { exit }
  on { print }
' CHANGELOG.md | sed -e '/./,$!d' | sed -e ':a' -e '/^\n*$/{$d;N;ba' -e '}')

if [[ -z "$notes" ]]; then
  echo "CHANGELOG.md has no notes for $tag (expected a '## $tag' section)" >&2
  exit 1
fi

if [[ "${2:-}" == "--plain" ]]; then
  # The Karoo shows plain text on a narrow screen: drop Markdown bold/code markers and unwrap
  # the hard-wrapped source, so each paragraph / "- " item is one line that the Karoo wraps.
  sed -e 's/\*\*//g' -e 's/`//g' <<<"$notes" | awk '
    /^$/    { if (cur != "") print cur; cur = ""; print ""; next }
    /^- /   { if (cur != "") print cur; cur = $0; next }
            { sub(/^ +/, ""); cur = (cur == "" ? $0 : cur " " $0) }
    END     { if (cur != "") print cur }
  '
else
  echo "$notes"
fi
