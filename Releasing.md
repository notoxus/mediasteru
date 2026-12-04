# Releasing

## Start a release

Push a version tag in `vMAJOR.MINOR.PATCH` format, for example:

```bash
git tag vX.Y.Z
git push origin vX.Y.Z
```

The `Build & Release` workflow runs for tags matching `v*.*.*`. It builds the Java desktop package on native GitHub Actions runners for Windows x64, macOS Intel, macOS Apple Silicon, Linux x64, and Linux ARM64.

## What the workflow does

For each platform, the workflow:

1. Sets the project version from the tag.
2. Synchronizes and verifies the platform's `yt-dlp`, `ffmpeg`, and `deno` binaries using `tools-manifest.json`.
3. Builds the application JAR, detects required Java modules with `jdeps`, and creates a trimmed platform JRE with `jlink`.
4. Assembles the portable app folder and runs the packaged app's `--smoke-test` startup check.
5. Archives the folder and uploads it as a workflow artifact.

After all five platform jobs succeed, the publish job creates the GitHub Release, generates release notes, and attaches the portable archives with their SHA-256 checksums.

## Release archives

| Platform | Archive suffix |
| --- | --- |
| Windows x64 | `Portable-Windows-x64.zip` |
| macOS Intel | `Portable-macOS-Intel-x64.tar.gz` |
| macOS Apple Silicon | `Portable-macOS-Apple-Silicon-arm64.tar.gz` |
| Linux x64 | `Portable-Linux-x64.tar.gz` |
| Linux ARM64 | `Portable-Linux-ARM64.tar.gz` |

Each archive name is prefixed with `MediaSteru-vX.Y.Z-` for the tagged version.
