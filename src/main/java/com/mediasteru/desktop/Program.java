package com.mediasteru.desktop;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.formdev.flatlaf.FlatDarculaLaf;
import com.formdev.flatlaf.FlatSystemProperties;
import com.formdev.flatlaf.util.UIScale;
import com.mediasteru.controller.AppLogger;
import com.mediasteru.controller.DependencyManager;
import com.mediasteru.controller.DownloadManager;
import com.mediasteru.controller.LocalHttpServer;
import com.mediasteru.controller.NecessaryToolsAdapter;
import com.mediasteru.controller.ToolPaths;
import com.mediasteru.view.AppGUI;
import com.mediasteru.view.AppTheme;

public class Program {
	private static final String APP_UI_SCALE_PROPERTY = "mediasteru.uiScale";
	private static final String APP_UI_SCALE_ENV = "MEDIASTERU_UI_SCALE";

	public static void main(String[] args) {
		AppLogger.install();
		if (args.length == 1 && "--server".equals(args[0])) {
			System.setProperty("java.awt.headless", "true");
			startHeadlessServer();
			return;
		}
		if (args.length == 1 && "--dependency-smoke-test".equals(args[0])) {
			verifyPackagedTools();
			return;
		}

		FlatDarculaLaf.setup();
		AppTheme.install();
		configureUiScale();

		if (args.length == 1 && "--smoke-test".equals(args[0])) {
			runSmokeTest();
			return;
		}

		DependencyManager.checkAndDownloadDependencies();

		DesktopUpdatePresenter.checkAndPromptUpdate();

		SwingUtilities.invokeLater(() -> {
			DownloadManager manager = new DownloadManager();
			DesktopUiBridge uiBridge = new DesktopUiBridge();
			manager.setUiBridge(uiBridge);

			AppGUI gui = new AppGUI(manager);
			uiBridge.setGui(gui);

			manager.setStrategy(new NecessaryToolsAdapter());
			new LocalHttpServer(manager).start();

			Thread clipboardThread = new Thread(new ClipboardMonitor(manager), "clipboard-monitor");
			clipboardThread.setDaemon(true);
			clipboardThread.start();

			gui.setVisible(true);
		});
	}

	private static void startHeadlessServer() {
		DownloadManager manager = new DownloadManager();
		manager.setStrategy(new NecessaryToolsAdapter());
		new LocalHttpServer(manager, true).start();
		System.out.println("[Server] Headless download service is ready.");
	}

	private static void runSmokeTest() {
		Thread watchdog = new Thread(() -> {
			try {
				Thread.sleep(20_000);
				System.err.println("[Smoke test] Timed out while starting the desktop window.");
				System.exit(1);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
			}
		}, "smoke-test-watchdog");
		watchdog.setDaemon(true);
		watchdog.start();

		SwingUtilities.invokeLater(() -> {
			try {
				DownloadManager manager = new DownloadManager();
				AppGUI gui = new AppGUI(manager);
				gui.setVisible(true);
				new Timer(1_000, event -> {
					gui.dispose();
					System.out.println("[Smoke test] Desktop window started successfully.");
					System.exit(0);
				}).start();
			} catch (Throwable error) {
				System.err.println("[Smoke test] Desktop window failed to start.");
				error.printStackTrace();
				System.exit(1);
			}
		});
	}

	private static void verifyPackagedTools() {
		List<List<String>> tools = List.of(
				List.of("ytdlp", "--version"),
				List.of("ffmpeg", "-version"),
				List.of("deno", "--version"));

		for (List<String> tool : tools) {
			String toolName = tool.get(0);
			File executable = new File(ToolPaths.get(toolName));
			if (!executable.isFile()) {
				throw new IllegalStateException("Packaged tool is missing: " + executable);
			}

			List<String> command = new ArrayList<>();
			command.add(executable.getAbsolutePath());
			command.addAll(tool.subList(1, tool.size()));
			try {
				Process process = new ProcessBuilder(command)
						.redirectErrorStream(true)
						.redirectOutput(ProcessBuilder.Redirect.DISCARD)
						.start();
				if (!process.waitFor(30, TimeUnit.SECONDS)) {
					process.destroyForcibly();
					throw new IllegalStateException("Packaged tool timed out: " + executable);
				}
				if (process.exitValue() != 0) {
					throw new IllegalStateException("Packaged tool failed to start: " + executable);
				}
				System.out.println("[Dependency smoke test] OK: " + toolName);
			} catch (InterruptedException error) {
				Thread.currentThread().interrupt();
				throw new IllegalStateException("Interrupted while checking packaged tool: " + executable, error);
			} catch (java.io.IOException error) {
				throw new IllegalStateException("Could not run packaged tool: " + executable, error);
			}
		}
	}

	private static void configureUiScale() {
		String configuredScale = System.getProperty(APP_UI_SCALE_PROPERTY);
		if (configuredScale == null || configuredScale.isBlank()) {
			configuredScale = System.getenv(APP_UI_SCALE_ENV);
		}

		Float zoom = parseScale(configuredScale);
		if (zoom == null) {
			String flatLafScale = System.getProperty(FlatSystemProperties.UI_SCALE);
			if (flatLafScale != null) {
				System.out.println("[UI] Interface scale managed by flatlaf.uiScale=" + flatLafScale);
				return;
			}
			zoom = isLinux() ? 1.75f : 1f;
		}

		UIScale.setZoomFactor(zoom);
		System.out.printf("[UI] Interface scale: %.0f%%%n", zoom * 100);
	}

	private static Float parseScale(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			String normalized = value.trim();
			boolean percent = normalized.endsWith("%");
			if (percent) {
				normalized = normalized.substring(0, normalized.length() - 1).trim();
			}
			float scale = Float.parseFloat(normalized);
			if (percent) {
				scale /= 100f;
			}
			if (!Float.isFinite(scale)) {
				throw new NumberFormatException("scale must be finite");
			}
			return Math.max(0.75f, Math.min(scale, 2.5f));
		} catch (NumberFormatException e) {
			System.err.println("[UI] Ignoring invalid " + APP_UI_SCALE_ENV + " value: " + value);
			return null;
		}
	}

	private static boolean isLinux() {
		return System.getProperty("os.name", "").toLowerCase().contains("linux");
	}
}
