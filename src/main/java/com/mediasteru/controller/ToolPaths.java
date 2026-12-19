package com.mediasteru.controller;

import java.io.File;
import java.util.List;

public final class ToolPaths {

	private ToolPaths() {
	}

	public static String get(String toolType) {
		String os = System.getProperty("os.name").toLowerCase();
		String arch = System.getProperty("os.arch").toLowerCase();
		boolean arm64 = arch.contains("aarch64") || arch.contains("arm64");
		List<String> fileNames;
		if (toolType.equals("ytdlp")) {
			if (os.contains("win"))
				fileNames = List.of("yt-dlp.exe");
			else if (os.contains("mac"))
				fileNames = List.of("yt-dlp-macos");
			else
				fileNames = List.of(arm64 ? "yt-dlp-linux-arm64" : "yt-dlp-linux-x64", "yt-dlp");
		} else if (toolType.equals("ffmpeg")) {
			if (os.contains("win"))
				fileNames = List.of("ffmpeg-win-x64.exe", "ffmpeg.exe");
			else if (os.contains("mac"))
				fileNames = List.of(arm64 ? "ffmpeg-macos-arm64" : "ffmpeg-macos-x64", "ffmpeg-macos");
			else if (arm64)
				fileNames = List.of("ffmpeg-linux-arm64");
			else
				fileNames = List.of("ffmpeg-linux-x64");
		} else if (toolType.equals("deno")) {
			if (os.contains("win"))
				fileNames = List.of("deno-win-x64.exe", "deno.exe");
			else if (os.contains("mac"))
				fileNames = List.of(arm64 ? "deno-macos-arm64" : "deno-macos-x64", "deno-macos");
			else
				fileNames = List.of(arm64 ? "deno-linux-arm64" : "deno-linux-x64", "deno");
		} else {
			throw new IllegalArgumentException("Unknown tool type: " + toolType);
		}

		String projectRoot = System.getProperty("user.dir");
		String jarDir = projectRoot;
		try {
			File jarPath = new File(
					ToolPaths.class.getProtectionDomain().getCodeSource().getLocation().toURI());
			jarDir = jarPath.getParent();
		} catch (Exception ignored) {
		}

		File packagedTools = new File(jarDir, "tools");
		for (String fileName : fileNames) {
			File packagedTool = new File(packagedTools, fileName);
			if (packagedTool.isFile()) {
				return packagedTool.getAbsolutePath();
			}
		}

		File devTools = new File(projectRoot, "tools");
		for (String fileName : fileNames) {
			File devTool = new File(devTools, fileName);
			if (devTool.isFile()) {
				return devTool.getAbsolutePath();
			}
		}
		for (String fileName : fileNames) {
			File legacyTool = new File(jarDir, fileName);
			if (legacyTool.isFile()) {
				return legacyTool.getAbsolutePath();
			}
		}
		File destinationDirectory = devTools.isDirectory() ? devTools : packagedTools;
		return new File(destinationDirectory, fileNames.get(0)).getAbsolutePath();
	}
}
