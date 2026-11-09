# KirinClicker Release Notes

Release notes are separated by release channel and maintained per version.

## Stable

Create a curated note at:

    release-notes/stable/vX.Y.Z.md

The Stable APK workflow reads the version from buildSrc/src/main/kotlin/Version.kt, requires the matching notes file and publishes it as the GitHub Release description.

## Pre-release

Pre-release notes are stored at:

    release-notes/pre-release/vX.Y.Z-pre.N.md

The Pre-release APK workflow uses a matching curated note if one exists. Otherwise, it generates notes from recent Git commits for that build.

## Version source

buildSrc/src/main/kotlin/Version.kt is the single source of truth for the stable major, minor and patch version. Update it before preparing a new stable version.
