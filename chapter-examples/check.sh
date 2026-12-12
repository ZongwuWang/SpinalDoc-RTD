#!/bin/sh
# Run from any directory. Each chapter owns its entire build.
set -eu
cd "$(dirname "$0")"

case "${1:-all}" in
  all|rtl|test) mode=${1:-all} ;;
  *) echo "Usage: $0 [all|rtl|test] [01 ... 16]" >&2; exit 2 ;;
esac
if [ "$#" -gt 0 ]; then shift; fi
if [ "$#" -eq 0 ]; then
  set -- 01 02 03 04 05 06 07 08 09 10 11 12 13 14 15 16
fi
for id in "$@"; do
  case "$id" in
    0[1-9]|1[0-6]) ;;
    *) echo "Invalid chapter: $id (use 01 through 16)" >&2; exit 2 ;;
  esac
done

for id in "$@"; do
  (
    cd "$id"-*
    echo "==> ${PWD##*/} ($mode)"
    case "$mode" in
      all) sbt -batch run test ;;
      rtl) sbt -batch run ;;
      test) sbt -batch test ;;
    esac
  )
done
echo "Completed $# chapter(s) ($mode)"
