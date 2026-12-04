# MediaSteru: Media Manipulation

![Version](https://img.shields.io/github/v/release/notoxus/mediasteru)

> Download, hunt, trim and cue media, all from one desktop engine.

## Main Functions

- **Video/playlist downloader from your clipboard**: Copy any video/playlist link, we will catch them automatically.
- **Hunting Mode:**: Download by browsing the web normally; MediaSteru captures the streams for you.
- **Media Handler**: Video, soundtrack editor minimalist before you download them!!
- **Zero-latency VJ desktop engine** for live performance (cueing). *Still in development.*

## Core Capabilities

| **Feature** | **Description** |
|---|---|
| Real-time VJ Cueing | Uses `mpv` over an IPC socket to cue and switch videos instantly during live performance. |
| Direct Download | YouTube, TikTok, Facebook, Instagram and more, extracted via `yt-dlp`. |
| Clipboard Monitor | A background thread watches your clipboard; paste a URL and it is queued automatically. |
| Browser Hunting | Intercepts HLS/DASH stream URLs as you browse, via an automatically managed Chromium extension. |
| Format & Quality Choice | Download as MP4 or MKV, or extract audio as MP3. Resolutions up to 4K. |
| Media Manipulation | Merge, trim, zoom in/out, etc. before downloading, before importing into VJ Cueing, or from the media editor in your library. |
| Bulk API Import | Send a JSON payload with multiple episodes to queue an entire series at once. |
| Engine Auto-Update | `yt-dlp` and `ffmpeg` update themselves in the background from a pinned manifest, so site extractors keep working. |

## Requirements

- **Java:** JDK 21 or higher
- **Player:** `mpv` installed natively and available in your system `PATH`
- **Browser:** Chromium or Chrome (required for Hunting Mode)
- **Internet:** needed to resolve online media and to download the engine binaries on first run

## Usage

1. Paste a video URL, or just copy it: the Clipboard Monitor queues it automatically.
2. Pick the format and quality, optionally trim a section, then download.
3. For streams that cannot be found by URL, open the Hunting browser and play the media (see below).

> ⚠️ **Caution:** to help you avoid leaking sensitive data or downloading malware, MediaSteru always shows an overlay so you can review captured streams before downloading.

## Trimming

When queuing a video, tick **"Cut a section before downloading"**. The app reads the video length and shows a dual-handle slider.

- **Fast cut (default):** cuts at the nearest keyframe using a stream copy (`-c copy`). Nearly as fast as a normal download.
- **Frame-accurate cut:** re-encodes the clip to start and end at the exact millisecond. Slower, but precise.

## Troubleshooting

- **The Download label does not appear in Hunting Mode**
  Make sure the app is running before you open the capture browser, and that port `8765` is not blocked by a firewall. Widevine/DRM-encrypted streams cannot be extracted.

- **Download fails unexpectedly**
  Some sites require authentication. Open the site normally in the Hunting browser, log in to establish cookies, then reload the video.

- **Player switch delay**
  Make sure `mpv` is launched with `--input-ipc-server`. MediaSteru uses this socket to queue and trigger videos instead of cold-starting the player.

<!-- ## 🗺️ Roadmap

- [ ] Finish Real-time VJ Cueing
- [ ] Image support (WebP, JPEG, PNG): download, convert and basic editing -->

## Third-Party Software

MediaSteru downloads and uses these tools, each under its own license:

- [yt-dlp](https://github.com/yt-dlp/yt-dlp)
- [FFmpeg](https://ffmpeg.org/)
- [mpv](https://mpv.io/)

## Disclaimer

MediaSteru is intended for content you have the right to download. You are responsible for complying with the terms of service of the websites you use and with the copyright laws in your country.

## License

