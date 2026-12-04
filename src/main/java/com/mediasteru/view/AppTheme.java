package com.mediasteru.view;

import java.awt.Color;

import javax.swing.UIManager;

/** Shared palette inspired by the Electron client's dark graphite and blue accent. */
public final class AppTheme {
	public static final Color BACKGROUND = new Color(7, 9, 14);
	public static final Color PANEL = new Color(13, 17, 25);
	public static final Color SURFACE = new Color(14, 19, 28);
	public static final Color RAISED = new Color(21, 28, 41);
	public static final Color FIELD = new Color(9, 14, 21);
	public static final Color LINE = new Color(38, 50, 71);
	public static final Color TEXT = new Color(242, 245, 251);
	public static final Color TEXT_SOFT = new Color(190, 200, 216);
	public static final Color MUTED = new Color(120, 134, 155);
	public static final Color ACCENT = new Color(133, 167, 255);
	public static final Color CYAN = new Color(86, 214, 221);
	public static final Color SUCCESS = new Color(99, 217, 154);
	public static final Color WARNING = new Color(239, 188, 104);
	public static final Color ERROR = new Color(255, 111, 131);

	private AppTheme() {
	}

	public static void install() {
		UIManager.put("Panel.background", PANEL);
		UIManager.put("Panel.foreground", TEXT);
		UIManager.put("Label.foreground", TEXT_SOFT);
		UIManager.put("Component.background", FIELD);
		UIManager.put("Component.foreground", TEXT);
		UIManager.put("Component.borderColor", LINE);
		UIManager.put("Component.focusColor", ACCENT);
		UIManager.put("Component.arc", 8);
		UIManager.put("TextComponent.arc", 6);

		UIManager.put("Button.background", RAISED);
		UIManager.put("Button.foreground", TEXT_SOFT);
		UIManager.put("Button.hoverBackground", new Color(27, 38, 55));
		UIManager.put("Button.pressedBackground", new Color(35, 49, 72));
		UIManager.put("Button.default.background", ACCENT);
		UIManager.put("Button.default.foreground", BACKGROUND);
		UIManager.put("Button.arc", 8);

		UIManager.put("TextField.background", FIELD);
		UIManager.put("TextField.foreground", TEXT);
		UIManager.put("TextField.placeholderForeground", MUTED);
		UIManager.put("TextArea.background", FIELD);
		UIManager.put("TextArea.foreground", TEXT_SOFT);
		UIManager.put("TextComponent.selectionBackground", new Color(55, 77, 117));

		UIManager.put("Table.background", SURFACE);
		UIManager.put("Table.foreground", TEXT_SOFT);
		UIManager.put("Table.alternateRowColor", PANEL);
		UIManager.put("Table.selectionBackground", new Color(35, 49, 72));
		UIManager.put("Table.selectionForeground", TEXT);
		UIManager.put("Table.gridColor", LINE);
		UIManager.put("TableHeader.background", PANEL);
		UIManager.put("TableHeader.foreground", MUTED);
		UIManager.put("TitledBorder.titleColor", ACCENT);
		UIManager.put("ProgressBar.background", RAISED);
		UIManager.put("ProgressBar.foreground", ACCENT);
		UIManager.put("ScrollBar.track", PANEL);
		UIManager.put("ScrollBar.thumb", new Color(54, 68, 91));
		UIManager.put("ScrollBar.thumbHover", new Color(77, 96, 126));
	}
}
