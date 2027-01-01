#!/usr/bin/env bash
set -euxo pipefail
TAG="preview-${GITHUB_RUN_NUMBER}"
NOTES="$(cat ci/release-notes.md 2>/dev/null || echo 'بناء تلقائي من GitHub Actions')"
if gh release view "$TAG" >/dev/null 2>&1; then
  gh release upload "$TAG" out/* --clobber
else
  gh release create "$TAG" out/* --title "iOS Phone $TAG" --notes "$NOTES"
fi
echo "https://github.com/${GITHUB_REPOSITORY}/releases/download/${TAG}/ios-phone-debug.apk"
