#!/usr/bin/env bash
# Wilderness Bound — download ALL plugin jars straight into ./plugins
# Usage:  bash GET-ALL-JARS-LINUX.sh /path/to/server/plugins
set -u
DEST="${1:-plugins}"
mkdir -p "$DEST"
UA="Mozilla/5.0 (X11; Linux x86_64) WildernessBound/1.0"
ok=0; skip=0; fail=0
while IFS=$'\t' read -r name url; do
  case "$name" in \#*|"") continue ;; esac
  if [ "$url" = "KEEP-ALREADY-INSTALLED" ]; then
    echo "KEEP  $name  (no direct URL - already installed)"; continue
  fi
  if [ -s "$DEST/$name" ]; then echo "SKIP  $name"; skip=$((skip+1)); continue; fi
  echo "GET   $name"
  if curl -fsSL -A "$UA" -o "$DEST/$name" "$url"; then ok=$((ok+1)); else
    echo "FAIL  $name  <- $url"; rm -f "$DEST/$name"; fail=$((fail+1)); fi
done < "$(dirname "$0")/ALL-JAR-URLS.txt"
echo "----- done: downloaded=$ok skipped=$skip failed=$fail -----"
