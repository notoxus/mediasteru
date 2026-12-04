# Installation Guide

## Installing the App

Navigate to the **[Releases](https://github.com/notoxus/mediasteru/releases)** page of this repository.

## 📂 Package Structure (What's Inside)

The Java Portable archive contains:

* **Core App:** `MediaSteru.jar` — the main compiled application.
* **Launcher Script:** `run.bat` (Windows) or `run.sh` (Mac/Linux) — starts the app.
* **Embedded Runtime:** A trimmed JRE 21 tailored for your platform, built automatically by CI using `jdeps` and `jlink`.
* **Engine Tools:** The `tools/` folder contains only the checksum-verified `yt-dlp`, `ffmpeg`, and `deno` binaries selected for the package's OS and CPU architecture. The JRE is packaged separately beside the app.
* **Dependency Manifest:** `tools-manifest.json`, the exact version and hash
  record used by both local development and GitHub release builds.

---

## Run the Application

### For Windows Users

1. Extract the `...-Portable-Windows-x64.zip` archive to any folder.
2. **Double-click `run.bat`** to launch the app.

> The launcher silently checks for the bundled JRE. If it's missing for any reason, it will download and install it automatically before launching.

### For macOS & Linux Users

Unix-based systems require explicit permission to execute launcher scripts.

1. Extract the downloaded `.tar.gz` archive.
2. Open **Terminal** and navigate to the extracted directory:
   ```bash
   cd /path/to/extracted/folder
   ```
3. Grant execution permission:
   ```bash
   chmod +x run.sh
   ```
4. Launch the application:
   ```bash
   ./run.sh
   ```

> Same as Windows — the launcher auto-detects your OS and architecture, checks for the bundled JRE, and downloads it from Adoptium if missing.

#### Linux display scaling

The app uses a 175% interface scale on Linux because some Wayland compositors do not expose fractional DPI correctly to Swing. To override it, launch with a percentage or decimal value:

```bash
MEDIASTERU_UI_SCALE=150% ./run.sh
# or use 1.0 to restore the unscaled size
```

## Docker / Podman Headless Installation

The container runs MediaSteru's headless download service. It includes the Java runtime and platform-specific `yt-dlp`, `ffmpeg`, and `deno` tools; the host needs Docker Compose or Podman Compose and `curl` for the command helper.

```bash
git clone https://github.com/notoxus/mediasteru.git
cd mediasteru
./docker/mediasteru up
./docker/mediasteru status
./docker/mediasteru download "https://example.com/video" mp4 1080
./docker/mediasteru tui
```

Downloads are written to `./downloads`. The service listens on `127.0.0.1:8765` by default; set `MEDIASTERU_HOST_PORT` to use another local port. Use `./docker/mediasteru update` to rebuild and restart, and `./docker/mediasteru down` to stop it.

## Nix Development Environment

The flake provides a development shell for `x86_64-linux` with Java 21, Gradle, mpv, yt-dlp, FFmpeg, and Node.js for synchronizing release tools.

```bash
nix develop
./gradlew run
```

To build the standalone application JAR instead, run:

```bash
./gradlew clean jar
```

---

## 🔄 Updating the App

When a new version is available, the app will notify you on launch. You can:
- **Download for my system** — automatically downloads the correct package for your OS/architecture into your Downloads folder.
- **Skip this version** — suppresses the notification for that release.
- **Remind me later** — dismissed until next launch.

After downloading, extract the new archive and replace your old installation folder.
