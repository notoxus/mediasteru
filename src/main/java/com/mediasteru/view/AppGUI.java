package com.mediasteru.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.DefaultListSelectionModel;
import javax.swing.JButton;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.Icon;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;

import com.mediasteru.controller.AppLogger;
import com.mediasteru.controller.BrowserController;
import com.mediasteru.controller.DownloadManager;
import com.mediasteru.controller.LibraryRepository;
import com.mediasteru.controller.UpdateChecker;
import com.mediasteru.model.LibraryItem;
import com.formdev.flatlaf.util.UIScale;
import com.formdev.flatlaf.icons.FlatSearchIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;

public class AppGUI extends JFrame {
	private static final long serialVersionUID = 1L;
	private JTextField urlInput;
	private JButton btnClipboard, btnHunt, btnImportApi;
	private DefaultTableModel tableModel;
	private JTable queueTable;
	private TableRowSorter<DefaultTableModel> sorter;
	private JTextField searchField;
	private JTextArea consoleLog;
	private JPanel consolePanel;
	private JLabel statusDot, statusLabel;
	private JButton btnToggleDetails;
	private Timer statusResetTimer;
	private Consumer<String> diagnosticLogListener;
	private JButton btnDownloadSelected, btnClearAll;
	private final LibraryRepository libraryRepository = new LibraryRepository();
	private DefaultTableModel libraryModel;
	private JTable libraryTable;
	private TableRowSorter<DefaultTableModel> librarySorter;
	private Process mpvProcess;
	private String playingPath;
	private final String mpvExecutable = findMpv();

	private final DownloadManager manager;

	private int hoveredRow = -1;
	private int hoveredCol = -1;

	public AppGUI(DownloadManager manager) {
		this.manager = manager;
		AppLogger.install();

		setTitle("MediaSteru - " + UpdateChecker.getCurrentVersion());
		try {
			URL iconUrl = getClass().getResource("/logo.png");
			if (iconUrl != null) {
				setIconImage(Toolkit.getDefaultToolkit().getImage(iconUrl));
			}
		} catch (Exception e) {
			// Ignore
		}
		setInitialWindowSize();
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				if (mpvProcess != null && mpvProcess.isAlive())
					mpvProcess.destroy();
			}
		});
		setLocationRelativeTo(null);
		getContentPane().setBackground(AppTheme.BACKGROUND);
		setLayout(new BorderLayout(0, 0));

		JPanel topPanel = new JPanel(new BorderLayout(0, 14));
		topPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));
		Color subtleBorder = UIManager.getColor("Component.borderColor");
		if (subtleBorder == null) {
			subtleBorder = new Color(55, 65, 81);
		}
		float thinStroke = 1f / UIScale.getUserScaleFactor();

		JPanel brandPanel = new JPanel(new BorderLayout(10, 0));
		brandPanel.setOpaque(true);
		brandPanel.setBackground(AppTheme.PANEL);
		brandPanel.putClientProperty("FlatLaf.style", "arc: 12");
		brandPanel.setBorder(new FlatLineBorder(new Insets(6, 10, 6, 14), subtleBorder, thinStroke, 12));

		URL brandIconUrl = getClass().getResource("/logo.png");
		if (brandIconUrl != null) {
			ImageIcon logo = new ImageIcon(Toolkit.getDefaultToolkit().getImage(brandIconUrl)
					.getScaledInstance(UIScale.scale(32), UIScale.scale(32), Image.SCALE_SMOOTH));
			JLabel logoLabel = new JLabel(logo);
			brandPanel.add(logoLabel, BorderLayout.WEST);
		}

		JPanel brandText = new JPanel(new GridLayout(2, 1, 0, 0));
		brandText.setOpaque(false);
		JLabel brandName = new JLabel("Media Steru");
		brandName.setFont(brandName.getFont().deriveFont(Font.BOLD, 28f));
		brandName.setForeground(AppTheme.TEXT);
		JLabel brandSubtitle = new JLabel("— メディアステル —");
		brandSubtitle.setFont(brandSubtitle.getFont().deriveFont(16f));
		brandSubtitle.setForeground(AppTheme.MUTED);
		brandText.add(brandName);
		brandText.add(brandSubtitle);
		brandPanel.add(brandText, BorderLayout.CENTER);

		JPanel brandWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		brandWrapper.setOpaque(false);
		brandWrapper.add(brandPanel);
		topPanel.add(brandWrapper, BorderLayout.NORTH);

		JPanel inputPanel = new JPanel(new BorderLayout(UIScale.scale(10), 0));
		JLabel urlLabel = new JLabel(new Icon() {
			@Override
			public int getIconWidth() {
				return UIScale.scale(12);
			}

			@Override
			public int getIconHeight() {
				return UIScale.scale(20);
			}

			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(AppTheme.CYAN);
				g2.setStroke(new BasicStroke(Math.max(2f, UIScale.scale(2.2f)),
						BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				int w = UIScale.scale(6);
				int h = UIScale.scale(12);
				int left = x + (getIconWidth() - w) / 2;
				int top = y + (getIconHeight() - h) / 2;
				g2.drawLine(left, top, left + w, top + h / 2);
				g2.drawLine(left + w, top + h / 2, left, top + h);
				g2.dispose();
			}
		});
		
		urlLabel.setFont(urlLabel.getFont().deriveFont(Font.BOLD, 24f));
		urlLabel.setForeground(AppTheme.CYAN);
		urlLabel.setBorder(BorderFactory.createEmptyBorder(0, UIScale.scale(6), 0, 0));
		inputPanel.add(urlLabel, BorderLayout.WEST);
		urlInput = new JTextField();
		urlInput.putClientProperty("JTextField.placeholderText", "Paste a video or playlist URL…");
		urlInput.putClientProperty("JTextField.showClearButton", true);
		urlInput.setToolTipText("Paste a video URL here, or leave empty to open a capture browser");
		inputPanel.add(urlInput, BorderLayout.CENTER);

		JPanel commandRow = new JPanel(new BorderLayout(10, 0));
		JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		btnImportApi = new JButton("Import List");
		btnImportApi.setToolTipText("Import a JSON episode list for bulk downloads");
		btnClipboard = new JButton("Paste");
		btnClipboard.setToolTipText("Parse video URLs from clipboard content");

		btnHunt = new JButton("Download");
		btnHunt.setToolTipText("Detect stream URL via browser extension, or download directly");
		btnHunt.putClientProperty("JButton.buttonType", "roundRect");
		btnHunt.setBackground(AppTheme.ACCENT);
		btnHunt.setForeground(AppTheme.BACKGROUND);
		btnHunt.setFont(btnHunt.getFont().deriveFont(Font.BOLD));
		btnPanel.add(btnImportApi);
		btnPanel.add(btnClipboard);
		btnPanel.add(btnHunt);

		commandRow.add(inputPanel, BorderLayout.CENTER);
		commandRow.add(btnPanel, BorderLayout.EAST);
		topPanel.add(commandRow, BorderLayout.CENTER);

		JPanel queuePanel = new JPanel(new BorderLayout(0, 10));
		queuePanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(6, 20, 8, 20),
				BorderFactory.createCompoundBorder(
						BorderFactory.createTitledBorder("\u00a0\u00a0Download activity\u00a0\u00a0"),
						BorderFactory.createEmptyBorder(8, 10, 10, 10))));

		JPanel searchPanel = new JPanel(new BorderLayout());
		searchPanel.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));

		searchField = new JTextField();
		searchField.putClientProperty("JTextField.placeholderText", "Search by name or link...");
		searchField.putClientProperty("JTextField.leadingIcon", new FlatSearchIcon());
		searchField.putClientProperty("JTextField.showClearButton", true);
		searchField.setToolTipText("Filter the download queue");

		searchPanel.add(searchField, BorderLayout.CENTER);
		queuePanel.add(searchPanel, BorderLayout.NORTH);

		String[] columns = { "#", "NAME/LINK", "FORMAT", "STATUS", "PROGRESS", "ACTIONS" };
		tableModel = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		queueTable = new JTable(tableModel) {
			@Override
			public String getToolTipText(MouseEvent e) {
				int r = rowAtPoint(e.getPoint());
				int c = columnAtPoint(e.getPoint());
				if (r >= 0 && c == 1) {
					Object v = getValueAt(r, c);
					return v == null ? null : v.toString();
				}
				return super.getToolTipText(e);
			}
		};

		queueTable.setSelectionModel(new DefaultListSelectionModel() {
			private static final long serialVersionUID = 1L;

			@Override
			public void setSelectionInterval(int index0, int index1) {
				if (super.isSelectedIndex(index0)) {
					super.removeSelectionInterval(index0, index1);
				} else {
					super.addSelectionInterval(index0, index1);
				}
			}
		});

		sorter = new TableRowSorter<>(tableModel);
		for (int i = 0; i < tableModel.getColumnCount(); i++) {
			sorter.setSortable(i, false);
		}
		queueTable.setRowSorter(sorter);

		searchField.getDocument().addDocumentListener(new DocumentListener() {
			private void applyFilter() {
				String query = searchField.getText().trim();
				if (query.isEmpty()) {
					sorter.setRowFilter(null);
				} else {
					sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(query), 1));
				}
			}

			@Override
			public void insertUpdate(DocumentEvent e) {
				applyFilter();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				applyFilter();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				applyFilter();
			}
		});

		queueTable.setRowHeight(UIScale.scale(42));
		queueTable.setShowHorizontalLines(false);
		queueTable.setShowVerticalLines(false);
		queueTable.setIntercellSpacing(new Dimension(0, 1));
		queueTable.setFillsViewportHeight(true);
		queueTable.getTableHeader().setReorderingAllowed(false);

		queueTable.getColumnModel().getColumn(0).setPreferredWidth(UIScale.scale(50));
		queueTable.getColumnModel().getColumn(0).setMaxWidth(UIScale.scale(50));
		DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
		centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

		TableCellRenderer baseHeaderRenderer = queueTable.getTableHeader().getDefaultRenderer();
		TableCellRenderer centerHeaderRenderer = (table, value, isSelected, hasFocus, row, column) -> {
			Component c = baseHeaderRenderer.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
					column);
			if (c instanceof JLabel) {
				((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
			}
			return c;
		};

		queueTable.getColumnModel().getColumn(0).setPreferredWidth(UIScale.scale(50));
		queueTable.getColumnModel().getColumn(0).setMaxWidth(UIScale.scale(50));
		queueTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
		queueTable.getColumnModel().getColumn(0).setHeaderRenderer(centerHeaderRenderer);

		queueTable.getColumnModel().getColumn(2).setMinWidth(UIScale.scale(85));
		queueTable.getColumnModel().getColumn(2).setPreferredWidth(UIScale.scale(95));
		queueTable.getColumnModel().getColumn(2).setMaxWidth(UIScale.scale(105));
		queueTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
		queueTable.getColumnModel().getColumn(2).setHeaderRenderer(centerHeaderRenderer);

		ProgressRenderer progressRenderer = new ProgressRenderer();
		queueTable.getColumnModel().getColumn(4).setCellRenderer(progressRenderer);

		queueTable.getColumnModel().getColumn(5).setPreferredWidth(UIScale.scale(130));
		queueTable.getColumnModel().getColumn(5).setMaxWidth(UIScale.scale(130));
		ActionButtonsRenderer actionBtnRenderer = new ActionButtonsRenderer();
		queueTable.getColumnModel().getColumn(5).setCellRenderer(actionBtnRenderer);

		queueTable.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				int row = queueTable.rowAtPoint(e.getPoint());
				int col = queueTable.columnAtPoint(e.getPoint());

				if (row != hoveredRow || col != hoveredCol || col == 5) {
					int oldRow = hoveredRow;
					int oldCol = hoveredCol;

					hoveredRow = row;
					hoveredCol = col;

					if (row >= 0 && col == 5) {
						java.awt.Rectangle cellRect = queueTable.getCellRect(row, col, false);
						int xInCell = e.getX() - cellRect.x;
						actionBtnRenderer.updateHoverState(row, col, xInCell);
					} else {
						actionBtnRenderer.updateHoverState(-1, -1, -1);
					}

					if (oldRow >= 0 && oldCol == 5) {
						queueTable.repaint(queueTable.getCellRect(oldRow, oldCol, false));
					}
					if (hoveredRow >= 0 && hoveredCol == 5) {
						queueTable.repaint(queueTable.getCellRect(hoveredRow, hoveredCol, false));
					}
				}
			}
		});

		queueTable.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseExited(MouseEvent e) {
				int oldRow = hoveredRow;
				int oldCol = hoveredCol;

				hoveredRow = -1;
				hoveredCol = -1;
				actionBtnRenderer.updateHoverState(-1, -1, -1);

				if (oldRow >= 0 && oldCol == 5) {
					queueTable.repaint(queueTable.getCellRect(oldRow, oldCol, false));
				}
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				int column = queueTable.columnAtPoint(e.getPoint());
				int viewRow = queueTable.rowAtPoint(e.getPoint());

				if (viewRow >= 0 && viewRow < queueTable.getRowCount() && column != 5 && e.getClickCount() == 2) {
					int row = queueTable.convertRowIndexToModel(viewRow);
					String status = tableModel.getValueAt(row, 3).toString();
					if (!status.equals("Downloading...") && !status.equals("Loading...")
							&& !status.equals("Completed")) {
						manager.configurePendingTask(row);
					}
					return;
				}

				if (viewRow < queueTable.getRowCount() && viewRow >= 0 && column == 5) {
					int row = queueTable.convertRowIndexToModel(viewRow);
					String status = tableModel.getValueAt(row, 3).toString();
					if (status.equals("Downloading...") || status.equals("Loading...")) {
						logToConsole("=> [System] Cannot modify an active download!");
						return;
					}

					Rectangle cellRect = queueTable.getCellRect(viewRow, column, false);
					int xInCell = e.getX() - cellRect.x;
					int mid = cellRect.width / 2;

					if (xInCell < mid) {
						// A captured stream must be configured before it can be downloaded.
						if (status.equals("Captured")) {
							manager.configurePendingTask(row);
						} else {
							manager.openTrimDialog(row);
						}
					} else {
						// Clicked Remove
						manager.removePendingTask(row);
						tableModel.removeRow(row);

						for (int i = 0; i < tableModel.getRowCount(); i++) {
							tableModel.setValueAt(i + 1, i, 0);
						}
						logToConsole("=> [System] Removed item from queue.");

						hoveredRow = -1;
						hoveredCol = -1;
						actionBtnRenderer.updateHoverState(-1, -1, -1);
					}
				}
			}
		});

		JScrollPane tableScroll = new JScrollPane(queueTable);
		queuePanel.add(tableScroll, BorderLayout.CENTER);

		JPanel bottomContainer = new JPanel(new BorderLayout(0, 10));
		bottomContainer.setBorder(BorderFactory.createEmptyBorder(6, 20, 16, 20));

		consolePanel = new JPanel(new BorderLayout(0, 4));
		consolePanel.setBorder(BorderFactory.createTitledBorder("Details"));
		consoleLog = new JTextArea(7, 50);
		consoleLog.setEditable(false);
		consoleLog.setBackground(AppTheme.FIELD);
		consoleLog.setForeground(AppTheme.TEXT_SOFT);
		Font defaultFont = UIManager.getFont("defaultFont");
		int consoleFontSize = defaultFont == null ? UIScale.scale(12) : defaultFont.getSize();
		consoleLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, consoleFontSize));
		consoleLog.setMargin(new Insets(4, 6, 4, 6));
		consolePanel.add(new JScrollPane(consoleLog), BorderLayout.CENTER);

		JButton btnCopyDetails = new JButton("Copy details");
		JButton btnOpenLogs = new JButton("Open log folder");
		JPanel detailActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		detailActions.add(btnCopyDetails);
		detailActions.add(btnOpenLogs);
		consolePanel.add(detailActions, BorderLayout.SOUTH);
		consolePanel.setVisible(false);

		JPanel actionPanel = new JPanel(new BorderLayout(0, 10));
		JPanel statusPanel = new JPanel(new BorderLayout(8, 0));
		statusPanel.setBorder(BorderFactory.createEmptyBorder(3, 4, 3, 0));
		statusDot = new JLabel("●");
		statusLabel = new JLabel("Ready");
		btnToggleDetails = new JButton("Show details");
		btnToggleDetails.setToolTipText("Show technical logs for troubleshooting");
		statusPanel.add(statusDot, BorderLayout.WEST);
		statusPanel.add(statusLabel, BorderLayout.CENTER);
		statusPanel.add(btnToggleDetails, BorderLayout.EAST);
		setStatusAppearance(NoticeType.INFO);

		btnDownloadSelected = new JButton("Start Selected");
		btnDownloadSelected.setToolTipText("Start downloading all selected items in the queue");
		btnDownloadSelected.putClientProperty("JButton.buttonType", "roundRect");
		btnDownloadSelected.setBackground(AppTheme.ACCENT);
		btnDownloadSelected.setForeground(AppTheme.BACKGROUND);
		btnDownloadSelected.setFont(btnDownloadSelected.getFont().deriveFont(Font.BOLD));

		btnClearAll = new JButton("Clear All");
		btnClearAll.setToolTipText("Remove every item from the queue (active downloads are kept)");
		btnClearAll.putClientProperty("JButton.buttonType", "roundRect");

		JPanel actionButtons = new JPanel(new GridLayout(1, 2, 12, 0));
		actionButtons.add(btnClearAll);
		actionButtons.add(btnDownloadSelected);
		actionPanel.add(statusPanel, BorderLayout.CENTER);
		actionPanel.add(actionButtons, BorderLayout.SOUTH);

		bottomContainer.add(consolePanel, BorderLayout.CENTER);
		bottomContainer.add(actionPanel, BorderLayout.SOUTH);

		consoleLog.setText(AppLogger.getRecentText());
		diagnosticLogListener = this::appendDiagnosticLine;
		AppLogger.addListener(diagnosticLogListener);

		btnToggleDetails.addActionListener(e -> {
			boolean show = !consolePanel.isVisible();
			consolePanel.setVisible(show);
			btnToggleDetails.setText(show ? "Hide details" : "Show details");
			bottomContainer.revalidate();
			bottomContainer.repaint();
		});
		btnCopyDetails.addActionListener(e -> copyDiagnosticDetails());
		btnOpenLogs.addActionListener(e -> openLogFolder());

		add(topPanel, BorderLayout.NORTH);
		CardLayout viewLayout = new CardLayout();
		JPanel views = new JPanel(viewLayout);
		views.add(queuePanel, "downloads");
		views.add(createLibraryPanel(), "library");
		JToggleButton downloadsView = createViewButton("Downloads", false);
		JToggleButton libraryView = createViewButton("Library", true);
		ButtonGroup viewGroup = new ButtonGroup();
		viewGroup.add(downloadsView);
		viewGroup.add(libraryView);
		downloadsView.setSelected(true);
		JPanel viewNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
		viewNav.setOpaque(false);
		viewNav.add(downloadsView);
		viewNav.add(libraryView);
		brandPanel.add(viewNav, BorderLayout.EAST);
		downloadsView.addActionListener(e -> viewLayout.show(views, "downloads"));
		libraryView.addActionListener(e -> viewLayout.show(views, "library"));
		add(views, BorderLayout.CENTER);
		add(bottomContainer, BorderLayout.SOUTH);

		btnHunt.addActionListener(e -> startHunting());

		urlInput.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					startHunting();
				}
			}
		});

		btnDownloadSelected.addActionListener(e -> {
			int[] selectedRows = queueTable.getSelectedRows();
			if (selectedRows.length == 0) {
				JOptionPane.showMessageDialog(this, "Select at least one item to download.", "Nothing selected",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			logToConsole("=> Starting " + selectedRows.length + " selected items...");

			for (int viewRow : selectedRows) {
				int row = queueTable.convertRowIndexToModel(viewRow);
				String status = tableModel.getValueAt(row, 3).toString();
				if (status.equals("Downloading...") || status.equals("Loading...") || status.equals("Completed")) {
					continue;
				}
				if (manager.enqueuePendingTask(row)) {
					updateQueueItemStatus(row, "In Queue", "0%");
				}
			}
			queueTable.clearSelection();
		});

		btnClearAll.addActionListener(e -> {
			if (tableModel.getRowCount() == 0) {
				logToConsole("=> [System] Queue is already empty.");
				return;
			}
			int confirm = JOptionPane.showConfirmDialog(this,
					"Remove all items from the queue?\n(Active downloads will be kept)", "Clear All",
					JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
			if (confirm != JOptionPane.YES_OPTION) {
				return;
			}

			int removed = 0;
			for (int row = tableModel.getRowCount() - 1; row >= 0; row--) {
				String status = tableModel.getValueAt(row, 3).toString();
				if (status.equals("Downloading...") || status.equals("Loading...")) {
					continue;
				}
				manager.removePendingTask(row);
				tableModel.removeRow(row);
				removed++;
			}
			for (int i = 0; i < tableModel.getRowCount(); i++) {
				tableModel.setValueAt(i + 1, i, 0);
			}
			logToConsole("=> [System] Cleared " + removed + " item(s) from queue.");
		});

		btnImportApi.addActionListener(e -> {
			JTextArea jsonArea = new JTextArea(15, 60);
			jsonArea.setLineWrap(true);
			JScrollPane scrollPane = new JScrollPane(jsonArea);

			int result = JOptionPane.showConfirmDialog(this, scrollPane, "Import video list",
					JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

			if (result == JOptionPane.OK_OPTION) {
				String jsonContent = jsonArea.getText().trim();
				if (!jsonContent.isEmpty()) {
					logToConsole("=> [System] Parsing API JSON...");
					manager.processApiJson(jsonContent);
				}
			}
		});

		btnClipboard.addActionListener(e -> {
			try {
				Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
				if (clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
					String data = (String) clipboard.getData(DataFlavor.stringFlavor);
					if (data != null && !data.trim().isEmpty()) {
						Matcher m = Pattern.compile("(?i)https?://[^\\s]+").matcher(data);
						boolean found = false;
						while (m.find()) {
							found = true;
							String url = m.group();
							logToConsole("=> [Clipboard] Manual catch: " + url);
							manager.processLink(url);
						}

						if (!found) {
							String preview = data.length() > 30 ? data.substring(0, 30) + "..." : data;
							logToConsole("=> [Clipboard] No valid link found. Copied text was: '" + preview + "'");
						}
					} else {
						logToConsole("=> [Clipboard] Clipboard is empty.");
					}
				}
			} catch (Exception ex) {
				logToConsole("=> [Error] Cannot access clipboard: " + ex.getMessage());
			}
		});
	}

	private JPanel createLibraryPanel() {
		JPanel panel = new JPanel(new BorderLayout(8, 8));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
		JPanel heading = new JPanel(new BorderLayout(8, 0));
		JTextField filter = new JTextField();
		filter.putClientProperty("JTextField.placeholderText", "Search title or path...");
		filter.putClientProperty("JTextField.leadingIcon", new FlatSearchIcon());
		filter.putClientProperty("JTextField.showClearButton", true);
		filter.setToolTipText("Filter the downloaded library");
		heading.add(filter, BorderLayout.CENTER);
		panel.add(heading, BorderLayout.NORTH);

		libraryModel = new DefaultTableModel(new String[] { "#", "TITLE", "PATH", "FORMAT", "DOWNLOADED" }, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		libraryTable = new JTable(libraryModel);
		DefaultTableCellRenderer libCenterRenderer = new DefaultTableCellRenderer();
		libCenterRenderer.setHorizontalAlignment(SwingConstants.CENTER);

		TableCellRenderer libBaseHeader = libraryTable.getTableHeader().getDefaultRenderer();
		TableCellRenderer libCenterHeader = (table, value, isSelected, hasFocus, row, column) -> {
			Component c = libBaseHeader.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			if (c instanceof JLabel) {
				((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
			}
			return c;
		};

		libraryTable.getColumnModel().getColumn(0).setPreferredWidth(UIScale.scale(50));
		libraryTable.getColumnModel().getColumn(0).setMaxWidth(UIScale.scale(55));
		libraryTable.getColumnModel().getColumn(0).setCellRenderer(libCenterRenderer);
		libraryTable.getColumnModel().getColumn(0).setHeaderRenderer(libCenterHeader);

		libraryTable.getColumnModel().getColumn(1).setPreferredWidth(UIScale.scale(220));

		libraryTable.getColumnModel().getColumn(3).setMinWidth(UIScale.scale(110));
		libraryTable.getColumnModel().getColumn(3).setPreferredWidth(UIScale.scale(125));
		libraryTable.getColumnModel().getColumn(3).setMaxWidth(UIScale.scale(145));
		libraryTable.getColumnModel().getColumn(3).setCellRenderer(libCenterRenderer);
		libraryTable.getColumnModel().getColumn(3).setHeaderRenderer(libCenterHeader);

		libraryTable.getColumnModel().getColumn(4).setPreferredWidth(UIScale.scale(150));
		libraryTable.getColumnModel().getColumn(4).setMaxWidth(UIScale.scale(180));
		filter.getDocument().addDocumentListener(new DocumentListener() {
			private void apply() {
				String query = filter.getText().trim();
				librarySorter.setRowFilter(
						query.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(query), 1, 2));
			}

			@Override
			public void insertUpdate(DocumentEvent e) {
				apply();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				apply();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				apply();
			}
		});
		panel.add(new JScrollPane(libraryTable), BorderLayout.CENTER);

		JButton play = new JButton("Play");
		play.setEnabled(mpvExecutable != null);
		play.setToolTipText(
				mpvExecutable == null ? "Install mpv to enable playback" : "Play or stop the selected media in mpv");
		JButton folder = new JButton("Folder");
		JButton copy = new JButton("Copy path");
		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		actions.add(play);
		actions.add(folder);
		actions.add(copy);
		panel.add(actions, BorderLayout.SOUTH);
		play.addActionListener(e -> playSelectedLibraryItem());
		folder.addActionListener(e -> withSelectedLibraryItem(item -> {
			try {
				Desktop.getDesktop().open(Path.of(item.localPath).getParent().toFile());
			} catch (Exception ex) {
				logToConsole("[Error] Cannot open media folder: " + ex.getMessage());
			}
		}));
		copy.addActionListener(e -> withSelectedLibraryItem(item -> {
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(item.localPath), null);
			logToConsole("=> [Library] Copied file path.");
		}));
		refreshLibraryTable();
		return panel;
	}

	private JToggleButton createViewButton(String label, boolean library) {
		JToggleButton button = new JToggleButton(label, new NavigationIcon(library));
		button.setIconTextGap(UIScale.scale(6));
		button.setToolTipText("Show " + label.toLowerCase());
		button.putClientProperty("JButton.buttonType", "roundRect");
		button.setFocusable(false);
		button.setBackground(AppTheme.PANEL);
		button.setForeground(AppTheme.TEXT_SOFT);
		button.setBorder(BorderFactory.createEmptyBorder(UIScale.scale(6), UIScale.scale(10), UIScale.scale(6),
				UIScale.scale(10)));
		button.addChangeListener(e -> {
			button.setBackground(button.isSelected() ? AppTheme.RAISED : AppTheme.PANEL);
			button.setForeground(button.isSelected() ? AppTheme.ACCENT : AppTheme.TEXT_SOFT);
		});
		return button;
	}

	private static final class NavigationIcon implements Icon {
		private final boolean library;

		private NavigationIcon(boolean library) {
			this.library = library;
		}

		@Override
		public int getIconWidth() {
			return UIScale.scale(16);
		}

		@Override
		public int getIconHeight() {
			return UIScale.scale(16);
		}

		@Override
		public void paintIcon(java.awt.Component component, Graphics graphics, int x, int y) {
			Graphics2D g = (Graphics2D) graphics.create();
			g.setColor(component.getForeground());
			g.setStroke(new java.awt.BasicStroke(Math.max(1f, UIScale.scale(1.4f)), java.awt.BasicStroke.CAP_ROUND,
					java.awt.BasicStroke.JOIN_ROUND));
			int s = UIScale.scale(13);
			int left = x + (getIconWidth() - s) / 2;
			int top = y + (getIconHeight() - s) / 2;
			if (library) {
				g.drawRoundRect(left + 1, top, s - 2, s, 2, 2);
				g.drawLine(left + 4, top + 4, left + s - 4, top + 4);
				g.drawLine(left + 4, top + 7, left + s - 4, top + 7);
				g.drawLine(left + 4, top + 10, left + s - 6, top + 10);
			} else {
				g.drawRoundRect(left, top + 1, s, s - 2, 2, 2);
				g.drawLine(left + 1, top + 4, left + 5, top + 7);
				g.drawLine(left + 5, top + 7, left + 9, top + 4);
			}
			g.dispose();
		}
	}

	private void refreshLibraryTable() {
		if (libraryModel == null)
			return;
		libraryModel.setRowCount(0);
		int row = 1;
		for (LibraryItem item : libraryRepository.list()) {
			libraryModel.addRow(new Object[] { row++, item.title, item.localPath,
					(item.format == null ? "" : item.format.toUpperCase())
							+ (item.resolution == null ? "" : " · " + item.resolution),
					item.downloadedAt });
		}
	}

	public void addLibraryItem(String sourceUrl, String savedPath, String format, String quality) {
		try {
			libraryRepository.recordDownload(sourceUrl, savedPath, format, quality);
			refreshLibraryTable();
		} catch (Exception e) {
			logToConsole("[Library] Could not index download: " + e.getMessage());
		}
	}

	private void withSelectedLibraryItem(Consumer<LibraryItem> action) {
		int viewRow = libraryTable.getSelectedRow();
		if (viewRow < 0) {
			logToConsole("=> [Library] Select a media item first.");
			return;
		}
		int row = libraryTable.convertRowIndexToModel(viewRow);
		String path = libraryModel.getValueAt(row, 2).toString();
		libraryRepository.list().stream().filter(item -> path.equals(item.localPath)).findFirst().ifPresent(action);
	}

	private void playSelectedLibraryItem() {
		withSelectedLibraryItem(item -> {
			try {
				if (mpvProcess != null && mpvProcess.isAlive() && item.localPath.equals(playingPath)) {
					mpvProcess.destroy();
					mpvProcess = null;
					playingPath = null;
					logToConsole("=> [Library] Playback stopped.");
					return;
				}
				if (!Files.isRegularFile(Path.of(item.localPath)))
					throw new IllegalStateException("The media file no longer exists.");
				if (mpvProcess != null && mpvProcess.isAlive())
					mpvProcess.destroy();
				boolean audio = "mp3".equalsIgnoreCase(item.format);
				List<LibraryItem> items = libraryRepository.list();
				List<String> command = new java.util.ArrayList<>();
				command.add(mpvExecutable);
				command.add("--");
				command.add(item.localPath);
				for (LibraryItem candidate : items) {
					if (candidate.localPath.equals(item.localPath))
						continue;
					if (audio == "mp3".equalsIgnoreCase(candidate.format))
						command.add(candidate.localPath);
				}
				mpvProcess = new ProcessBuilder(command).start();
				playingPath = item.localPath;
				libraryRepository.markPlayed(item);
				logToConsole("=> [Library] Opened in mpv.");
			} catch (Exception ex) {
				logToConsole("[Error] " + ex.getMessage());
			}
		});
	}

	private static String findMpv() {
		String executable = System.getProperty("os.name", "").toLowerCase().contains("win") ? "mpv.exe" : "mpv";
		String path = System.getenv("PATH");
		if (path != null) {
			for (String directory : path.split(java.util.regex.Pattern.quote(File.pathSeparator))) {
				Path candidate = Path.of(directory, executable);
				if (Files.isRegularFile(candidate) && Files.isExecutable(candidate))
					return candidate.toString();
			}
		}
		List<Path> roots = new java.util.ArrayList<>();
		roots.add(Path.of(System.getProperty("user.dir"), "tools"));
		try {
			Path code = Path.of(AppGUI.class.getProtectionDomain().getCodeSource().getLocation().toURI());
			Path base = Files.isDirectory(code) ? code : code.getParent();
			if (base != null)
				roots.add(base.resolve("tools"));
		} catch (Exception ignored) {
		}
		for (Path root : roots) {
			Path candidate = root.resolve(executable);
			if (Files.isRegularFile(candidate) && Files.isExecutable(candidate))
				return candidate.toString();
		}
		return null;
	}

	private void setInitialWindowSize() {
		Dimension preferred = UIScale.scale(new Dimension(1050, 660));
		Rectangle usableScreen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
		int margin = UIScale.scale(32);
		int width = Math.min(preferred.width, Math.max(320, usableScreen.width - margin));
		int height = Math.min(preferred.height, Math.max(240, usableScreen.height - margin));
		setSize(width, height);
	}

	private void startHunting() {
		String movieUrl = urlInput.getText().trim();
		String lowerUrl = movieUrl.toLowerCase();

		if (movieUrl.isEmpty()) {
			logToConsole("=> [Hunter] Opening the capture browser for manual browsing...");
			BrowserController.openCaptureBrowser("");
			return;
		}

		if (lowerUrl.contains("youtube.com") || lowerUrl.contains("youtu.be") || lowerUrl.contains("tiktok.com")
				|| lowerUrl.contains("facebook.com") || lowerUrl.contains("instagram.com")) {
			logToConsole("=> [System] Detected native platform. Direct download...");
			manager.processLink(movieUrl);
		} else {
			logToConsole("=> [Hunter] Opening the capture browser...");
			BrowserController.openCaptureBrowser(movieUrl);
		}

		urlInput.setText("");
	}

	public void logToConsole(String message) {
		System.out.println(message);
		showNotice(toUserFacingMessage(message), inferNoticeType(message));
	}

	private void appendDiagnosticLine(String line) {
		SwingUtilities.invokeLater(() -> {
			consoleLog.append(line + "\n");
			int excess = consoleLog.getDocument().getLength() - 100_000;
			if (excess > 0) {
				try {
					consoleLog.getDocument().remove(0, excess);
				} catch (javax.swing.text.BadLocationException ignored) {
				}
			}
			consoleLog.setCaretPosition(consoleLog.getDocument().getLength());
		});
	}

	private void showNotice(String message, NoticeType type) {
		if (!SwingUtilities.isEventDispatchThread()) {
			SwingUtilities.invokeLater(() -> showNotice(message, type));
			return;
		}
		statusLabel.setText(message == null || message.isBlank() ? "Ready" : message);
		setStatusAppearance(type);
		if (type == NoticeType.ERROR && !consolePanel.isVisible()) {
			btnToggleDetails.setText("View error details");
		}
		if (statusResetTimer != null) {
			statusResetTimer.stop();
		}
		statusResetTimer = new Timer(type == NoticeType.ERROR ? 10_000 : 6_000, e -> {
			statusLabel.setText("Ready");
			setStatusAppearance(NoticeType.INFO);
			btnToggleDetails.setText(consolePanel.isVisible() ? "Hide details" : "Show details");
		});
		statusResetTimer.setRepeats(false);
		statusResetTimer.start();
	}

	private void setStatusAppearance(NoticeType type) {
		Color color = switch (type) {
		case SUCCESS -> AppTheme.SUCCESS;
		case WARNING -> AppTheme.WARNING;
		case ERROR -> AppTheme.ERROR;
		case INFO -> AppTheme.ACCENT;
		};
		statusDot.setForeground(color);
		statusLabel.setForeground(color);
	}

	private static NoticeType inferNoticeType(String message) {
		String lower = message == null ? "" : message.toLowerCase();
		if (lower.contains("error") || lower.contains("failed") || lower.contains("cannot")) {
			return NoticeType.ERROR;
		}
		if (lower.contains("completed") || lower.contains("success")) {
			return NoticeType.SUCCESS;
		}
		if (lower.contains("warning") || lower.contains("no valid") || lower.contains("canceled")
				|| lower.contains("skip")) {
			return NoticeType.WARNING;
		}
		return NoticeType.INFO;
	}

	private static String toUserFacingMessage(String message) {
		String value = message == null ? "" : message.trim();
		String lower = value.toLowerCase();
		if (lower.contains("download completed")) {
			return "Download completed. The file is ready.";
		}
		if (lower.contains("download failed") || lower.contains("queue error")) {
			return "The download could not be completed. Open Details for more information.";
		}
		if (lower.contains("added captured link")) {
			return "Captured video added to the queue.";
		}
		if (lower.contains("handling link")) {
			return "Preparing the selected download...";
		}
		if (lower.contains("detected native platform")) {
			return "Analyzing the link...";
		}
		if (lower.contains("opening the capture browser") || lower.contains("launching")) {
			return "Opening the capture browser...";
		}
		if (lower.contains("parsing api json")) {
			return "Reading the imported video list...";
		}
		if (lower.contains("manual catch")) {
			return "A video link was found in the clipboard.";
		}
		if (lower.contains("no valid link")) {
			return "The clipboard does not contain a supported link.";
		}

		String cleaned = value.replaceFirst("^\\s*(?:=>|>>)?\\s*", "");
		while (cleaned.matches("^\\[[^]]+]\\s*.*")) {
			cleaned = cleaned.replaceFirst("^\\[[^]]+]\\s*", "");
		}
		if (cleaned.length() > 160) {
			cleaned = cleaned.substring(0, 157) + "...";
		}
		return cleaned.isBlank() ? "Ready" : cleaned;
	}

	private void copyDiagnosticDetails() {
		String details = consoleLog.getText();
		if (details.isBlank()) {
			showNotice("There are no technical details to copy.", NoticeType.WARNING);
			return;
		}
		try {
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(details), null);
			showNotice("Technical details copied to the clipboard.", NoticeType.SUCCESS);
		} catch (Exception e) {
			System.err.println("[UI] Could not copy technical details: " + e.getMessage());
			showNotice("Could not copy the technical details.", NoticeType.ERROR);
		}
	}

	private void openLogFolder() {
		File logFile = AppLogger.getLogFile();
		try {
			if (!Desktop.isDesktopSupported() || logFile.getParentFile() == null) {
				throw new IllegalStateException("Opening folders is not supported on this system");
			}
			Desktop.getDesktop().open(logFile.getParentFile());
			showNotice("Log folder opened.", NoticeType.SUCCESS);
		} catch (Exception e) {
			System.err.println("[UI] Could not open log folder " + logFile.getParent() + ": " + e.getMessage());
			showNotice("Could not open the folder. Log: " + logFile.getAbsolutePath(), NoticeType.ERROR);
		}
	}

	@Override
	public void dispose() {
		AppLogger.removeListener(diagnosticLogListener);
		super.dispose();
	}

	private enum NoticeType {
		INFO, SUCCESS, WARNING, ERROR
	}

	public int addQueueItem(String url, String format, String status) {
		int stt = tableModel.getRowCount() + 1;
		tableModel.addRow(new Object[] { stt, url, format, status, "0%", "" });
		return tableModel.getRowCount() - 1;
	}

	public void updateQueueItemName(int rowIndex, String name) {
		SwingUtilities.invokeLater(() -> {
			if (rowIndex >= 0 && rowIndex < tableModel.getRowCount() && name != null && !name.isBlank()) {
				tableModel.setValueAt(name, rowIndex, 1);
			}
		});
	}

	public void updateQueueItemStatus(int rowIndex, String status, String progress) {
		SwingUtilities.invokeLater(() -> {
			if (rowIndex >= 0 && rowIndex < tableModel.getRowCount()) {
				tableModel.setValueAt(status, rowIndex, 3);
				tableModel.setValueAt(progress, rowIndex, 4);
			}
		});
	}

	public void updateQueueItemFormat(int rowIndex, String format) {
		SwingUtilities.invokeLater(() -> {
			if (rowIndex >= 0 && rowIndex < tableModel.getRowCount()) {
				tableModel.setValueAt(format, rowIndex, 2);
			}
		});
	}

	public int getRowCount() {
		return tableModel.getRowCount();
	}

}
