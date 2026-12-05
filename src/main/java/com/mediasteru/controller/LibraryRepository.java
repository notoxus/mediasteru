package com.mediasteru.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mediasteru.model.LibraryItem;

public final class LibraryRepository {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private final Path file;
	private final List<LibraryItem> items;

	public LibraryRepository() {
		this.file = resolveFile();
		this.items = load();
	}

	public synchronized List<LibraryItem> list() {
		return items.stream().sorted(Comparator.comparing((LibraryItem item) -> item.downloadedAt,
				Comparator.nullsLast(Comparator.reverseOrder()))).toList();
	}

	public synchronized void recordDownload(String sourceUrl, String localPath, String format, String quality) {
		Path path = Path.of(localPath).toAbsolutePath().normalize();
		String title = path.getFileName() == null ? localPath : path.getFileName().toString();
		int dot = title.lastIndexOf('.');
		if (dot > 0) title = title.substring(0, dot);
		String resolution = "mp3".equalsIgnoreCase(format) || quality == null || "best".equalsIgnoreCase(quality)
				? null : quality + "p";
		LibraryItem item = items.stream().filter(existing -> path.toString().equals(existing.localPath)).findFirst()
				.orElse(null);
		if (item == null) {
			items.add(new LibraryItem(sourceUrl, title, path.toString(), format, resolution, Instant.now().toString()));
		} else {
			item.sourceUrl = sourceUrl;
			item.title = title;
			item.format = format;
			item.resolution = resolution;
			item.downloadedAt = Instant.now().toString();
		}
		save();
	}

	public synchronized void markPlayed(LibraryItem item) {
		item.lastPlayedAt = Instant.now().toString();
		save();
	}

	private List<LibraryItem> load() {
		try {
			if (Files.isRegularFile(file)) {
				List<LibraryItem> loaded = GSON.fromJson(Files.readString(file), new TypeToken<List<LibraryItem>>() {}.getType());
				return loaded == null ? new ArrayList<>() : new ArrayList<>(loaded);
			}
		} catch (Exception e) {
			System.err.println("[Library] Could not read library: " + e.getMessage());
		}
		return new ArrayList<>();
	}

	private void save() {
		try {
			Files.createDirectories(file.getParent());
			Path temp = file.resolveSibling(file.getFileName() + ".tmp");
			Files.writeString(temp, GSON.toJson(items));
			try {
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (IOException unsupportedAtomicMove) {
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			System.err.println("[Library] Could not save library: " + e.getMessage());
		}
	}

	private static Path resolveFile() {
		String os = System.getProperty("os.name", "").toLowerCase();
		String home = System.getProperty("user.home");
		String appData = System.getenv("APPDATA");
		if (os.contains("win") && appData != null) return Path.of(appData, "MediaSteru", "library.json");
		if (os.contains("mac")) return Path.of(home, "Library", "Application Support", "MediaSteru", "library.json");
		return Path.of(home, ".local", "share", "MediaSteru", "library.json");
	}
}
