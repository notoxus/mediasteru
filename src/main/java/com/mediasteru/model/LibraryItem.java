package com.mediasteru.model;

public class LibraryItem {
	public String sourceUrl;
	public String title;
	public String localPath;
	public String format;
	public String resolution;
	public String downloadedAt;
	public String lastPlayedAt;
	public double playbackPosition;

	public LibraryItem() {
	}

	public LibraryItem(String sourceUrl, String title, String localPath, String format, String resolution,
			String downloadedAt) {
		this.sourceUrl = sourceUrl;
		this.title = title;
		this.localPath = localPath;
		this.format = format;
		this.resolution = resolution;
		this.downloadedAt = downloadedAt;
	}
}
