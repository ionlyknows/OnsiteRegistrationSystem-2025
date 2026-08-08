package onsiteeventregistration;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

public class EventDashboardFrame extends JFrame {

    // ═══════════════════════════════════════════════════════════════════════════
    //  DESIGN TOKENS
    // ═══════════════════════════════════════════════════════════════════════════

    private static final Color C_PAGE        = new Color(0xF8FAFC);
    private static final Color C_SURFACE     = Color.WHITE;
    private static final Color C_BORDER      = new Color(0xE2E8F0);
    private static final Color C_TABLE_HDR   = new Color(0xF1F5F9);

    private static final Color C_TEXT        = new Color(0x0F172A);
    private static final Color C_TEXT_MID    = new Color(0x334155);
    private static final Color C_MUTED       = new Color(0x64748B);
    private static final Color C_HINT        = new Color(0x94A3B8);

    private static final Color C_BRAND       = new Color(0x7A0F3D);
    private static final Color C_BRAND_HOV   = new Color(0x5E0B2F);
    private static final Color C_BRAND_TINT  = new Color(0xFDF2F6);
    private static final Color C_BRAND_BD    = new Color(0xF0ABCB);

    private static final Color C_SUCCESS     = new Color(0x22C55E);
    private static final Color C_SUCCESS_BG  = new Color(0xF0FDF4);
    private static final Color C_SUCCESS_BD  = new Color(0xBBF7D0);

    private static final Color C_INFO        = new Color(0x3B82F6);
    private static final Color C_INFO_BG     = new Color(0xEFF6FF);
    private static final Color C_INFO_BD     = new Color(0xBFDBFE);

    private static final Color C_DANGER      = new Color(0xEF4444);
    private static final Color C_DANGER_BG   = new Color(0xFEF2F2);
    private static final Color C_DANGER_BD   = new Color(0xFECACA);

    private static final Color C_WARN        = new Color(0xF59E0B);
    private static final Color C_WARN_BG     = new Color(0xFFFBEB);
    private static final Color C_WARN_BD     = new Color(0xFDE68A);

    private static final Color C_CI_BG       = new Color(0xDBEAFE);
    private static final Color C_CI_FG       = new Color(0x1D4ED8);
    private static final Color C_REG_BG      = new Color(0xDCFCE7);
    private static final Color C_REG_FG      = new Color(0x15803D);
    private static final Color C_CAN_BG      = new Color(0xFEE2E2);
    private static final Color C_CAN_FG      = new Color(0xDC2626);

    private static final Color ROW_EVEN      = Color.WHITE;
    private static final Color ROW_ODD       = new Color(0xFAFBFF);
    private static final Color ROW_HOVER     = new Color(0xF1F5F9);
    private static final Color ROW_SEL       = new Color(0xE0F2FE);

    private static final Color RESTORE_SEL_BG = new Color(0x1D4ED8);
    private static final Color RESTORE_SEL_FG = Color.WHITE;

    private static final Color C_DOT_GREY    = new Color(0x94A3B8);
    private static final Color C_DOT_BLUE    = new Color(0x3B82F6);
    private static final Color C_DOT_RED     = new Color(0xEF4444);

    private static final Color PILL_RING_NORMAL = new Color(0xD1D5DB);
    private static final Color PILL_RING_FOCUS  = new Color(0x2563EB);
    private static final Color PILL_BG_FOCUS    = new Color(0xEFF6FF);
    private static final Color PLACEHOLDER_CLR  = new Color(0x9CA3AF);

    private static final String FONT         = "Segoe UI";

    private static final String[] FIELD_FILTER_OPTIONS = {
        "All Fields", "By Full Name", "By Date", "By Ticket Number"
    };
    private static final String[] STATUS_FILTER_OPTIONS = {
        "All Statuses", "Registered", "Checked-In", "Cancelled"
    };

    private static final int COL_STATUS = 5;

    // ═══════════════════════════════════════════════════════════════════════════
    //  DOMAIN DATA
    // ═══════════════════════════════════════════════════════════════════════════
    private final Event         event;
    private final JFrame        parentFrame;
    private ArrayList<Attendee> attendees    = new ArrayList<>();
    private ArrayList<Attendee> filteredList = new ArrayList<>();

    private String activeFieldFilter  = "All Fields";
    private String activeStatusFilter = "All Statuses";

    // ═══════════════════════════════════════════════════════════════════════════
    //  UI REFERENCES
    // ═══════════════════════════════════════════════════════════════════════════
    private DefaultTableModel                 tableModel;
    private JTable                            attendeeTable;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField                        searchField;
    private JButton                           filterOptionsBtn;
    private JPopupMenu                        filterPopup;
    private JLabel                            statRegistered, statCheckedIn, statCancelled;

    private final boolean[] searchFocused = {false};
    private JMenuItem hoveredPopupItem = null;

    // ═══════════════════════════════════════════════════════════════════════════
    //  CONSTRUCTOR
    // ═══════════════════════════════════════════════════════════════════════════
    public EventDashboardFrame(Event event, JFrame parentFrame) {
        this.event       = event;
        this.parentFrame = parentFrame;
        setTitle("Onsite Event Registration — " + event.getEventName());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1260, 760);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);
        setResizable(true);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { goBack(); }
        });
        attendees = JsonHandler.loadAttendees(event.getAttendeesFileName());
        setJMenuBar(buildMenuBar());
        buildUI();
        refreshTable("");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ASSET LOADER
    // ═══════════════════════════════════════════════════════════════════════════
    private ImageIcon icon(String file, int w, int h) {
        try {
            java.net.URL url = EventDashboardFrame.class.getResource(file);
            if (url == null) return null;
            return new ImageIcon(
                new ImageIcon(url).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception ignored) { return null; }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  MENU BAR
    // ═══════════════════════════════════════════════════════════════════════════
    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(C_SURFACE);
        bar.setBorder(new MatteBorder(0, 0, 1, 0, C_BORDER));

        JMenu regMenu = new JMenu("Registration");
        regMenu.setMnemonic(KeyEvent.VK_R);
        regMenu.setFont(new Font(FONT, Font.PLAIN, 13));
        JMenuItem miReg  = menuItem("Register Walk-In Attendee", "register.png",
                KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK),
                e -> registerAttendee());
        JMenuItem miEdit = menuItem("Edit Selected Registration", "edit.png", null,
                e -> editAttendee());
        regMenu.add(miReg); regMenu.addSeparator(); regMenu.add(miEdit);
        bar.add(regMenu);

        JMenu actMenu = new JMenu("Actions");
        actMenu.setMnemonic(KeyEvent.VK_A);
        actMenu.setFont(new Font(FONT, Font.PLAIN, 13));
        JMenuItem miCI   = menuItem("Check-In Selected",               "checkin.png",
                KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK),
                e -> checkInSelected());
        JMenuItem miCan  = menuItem("Mark Selected as Cancelled",      "cancel.png",  null, e -> cancelSelected());
        JMenuItem miUndo = menuItem("Undo Cancellation",               "undo.png",
                KeyStroke.getKeyStroke(KeyEvent.VK_U, InputEvent.CTRL_DOWN_MASK),
                e -> undoCancellation());
        JMenuItem miDel  = menuItem("Delete Selected Registration(s)", "delete.png",  null, e -> deleteSelected());
        actMenu.add(miCI); actMenu.add(miCan); actMenu.add(miUndo);
        actMenu.addSeparator(); actMenu.add(miDel);
        bar.add(actMenu);

        JMenu navMenu = new JMenu("Navigate");
        navMenu.setFont(new Font(FONT, Font.PLAIN, 13));
        JMenuItem miBack = menuItem("Back to Event Manager", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_B, InputEvent.CTRL_DOWN_MASK),
                e -> goBack());
        navMenu.add(miBack);
        bar.add(navMenu);

        return bar;
    }

    private JMenuItem menuItem(String text, String iconFile, KeyStroke accel, ActionListener al) {
        JMenuItem item = new JMenuItem(text, icon(iconFile, 16, 16));
        item.setFont(new Font(FONT, Font.PLAIN, 13));
        if (accel != null) item.setAccelerator(accel);
        item.addActionListener(al);
        return item;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ROOT UI
    // ═══════════════════════════════════════════════════════════════════════════
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_PAGE);
        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildBody(),    BorderLayout.CENTER);
        root.add(buildFooter(),  BorderLayout.SOUTH);
        setContentPane(root);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HEADER
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C_SURFACE);
        header.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(12, 24, 12, 24)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);

        ImageIcon logoIcon = icon("uiclogo.png", 36, 36);
        if (logoIcon != null) {
            JLabel logoLbl = new JLabel(logoIcon);
            logoLbl.setBorder(new EmptyBorder(0, 0, 0, 12));
            left.add(logoLbl);
        }

        JButton backBtn = mkFilledBtn("\u2190  Back to Events", C_BRAND, C_BRAND_HOV, Color.WHITE);
        backBtn.setPreferredSize(new Dimension(158, 36));
        backBtn.addActionListener(e -> goBack());

        JSeparator vsep = new JSeparator(SwingConstants.VERTICAL);
        vsep.setPreferredSize(new Dimension(1, 26));
        vsep.setForeground(C_BORDER);

        JLabel titleLbl = new JLabel(event.getEventName());
        titleLbl.setFont(new Font(FONT, Font.BOLD, 20));
        titleLbl.setForeground(C_TEXT);

        // ── Capacity indicator chip ───────────────────────────────────────────
        int max = event.getMaxAttendees();
        if (max > 0) {
            int active = activeCount(attendees);
            String capacityText = active + " / " + max;
            Color chipBg = active >= max ? C_DANGER_BG : (active >= max * 0.8 ? C_WARN_BG : C_SUCCESS_BG);
            Color chipFg = active >= max ? C_DANGER    : (active >= max * 0.8 ? C_WARN    : C_SUCCESS);

            JLabel capacityChip = new JLabel(capacityText) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(chipBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            capacityChip.setFont(new Font(FONT, Font.BOLD, 11));
            capacityChip.setForeground(chipFg);
            capacityChip.setOpaque(false);
            capacityChip.setBorder(new EmptyBorder(4, 10, 4, 10));
            capacityChip.setToolTipText("Active registrations / Max capacity");

            left.add(backBtn);
            left.add(Box.createHorizontalStrut(14));
            left.add(vsep);
            left.add(Box.createHorizontalStrut(16));
            left.add(titleLbl);
            left.add(Box.createHorizontalStrut(10));
            left.add(capacityChip);
        } else {
            left.add(backBtn);
            left.add(Box.createHorizontalStrut(14));
            left.add(vsep);
            left.add(Box.createHorizontalStrut(16));
            left.add(titleLbl);
        }

        header.add(left, BorderLayout.WEST);
        return header;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BODY
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setBackground(C_PAGE);
        body.setBorder(new EmptyBorder(20, 24, 8, 24));
        JPanel sidebar = buildSidebar();
        sidebar.setPreferredSize(new Dimension(238, 0));
        body.add(buildTableSection(), BorderLayout.CENTER);
        body.add(sidebar,             BorderLayout.EAST);
        return body;
    }

    private JPanel buildTableSection() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.add(buildSearchBar(), BorderLayout.NORTH);
        panel.add(buildTableCard(), BorderLayout.CENTER);
        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SEARCH BAR
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildSearchBar() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);

        JLabel searchLabel = new JLabel("Search Attendees");
        searchLabel.setFont(new Font(FONT, Font.BOLD, 12));
        searchLabel.setForeground(C_TEXT_MID);
        wrapper.add(searchLabel, BorderLayout.NORTH);

        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);
        wrapper.add(bar, BorderLayout.CENTER);

        final int ARC = 46;

        JPanel pill = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(searchFocused[0] ? PILL_BG_FOCUS : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(searchFocused[0] ? PILL_RING_FOCUS : PILL_RING_NORMAL);
                g2.setStroke(new BasicStroke(searchFocused[0] ? 1.8f : 1.0f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        pill.setOpaque(false);
        pill.setPreferredSize(new Dimension(0, 46));
        pill.setBorder(new EmptyBorder(0, 14, 0, 10));

        JLabel iconLbl = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(searchFocused[0] ? PILL_RING_FOCUS : C_HINT);
                g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(3, 5, 11, 11);
                g2.drawLine(12, 14, 16, 18);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        iconLbl.setPreferredSize(new Dimension(26, 46));

        final String PLACEHOLDER = "Search by name, ticket, date\u2026";

        searchField = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !searchFocused[0]) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(PLACEHOLDER_CLR);
                    g2.setFont(new Font(FONT, Font.PLAIN, 13));
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                    g2.drawString(PLACEHOLDER, 2, y);
                    g2.dispose();
                }
            }
            @Override public boolean isOpaque() { return false; }
        };
        searchField.setOpaque(false);
        searchField.setFont(new Font(FONT, Font.PLAIN, 13));
        searchField.setForeground(C_TEXT);
        searchField.setCaretColor(C_TEXT);
        searchField.setBorder(new EmptyBorder(0, 8, 0, 0));

        searchField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { searchFocused[0] = true;  pill.repaint(); }
            @Override public void focusLost(FocusEvent e)   { searchFocused[0] = false; pill.repaint(); }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void onChange() { applySearch(); pill.repaint(); }
            @Override public void insertUpdate(DocumentEvent e)  { onChange(); }
            @Override public void removeUpdate(DocumentEvent e)  { onChange(); }
            @Override public void changedUpdate(DocumentEvent e) { onChange(); }
        });

        pill.add(iconLbl,     BorderLayout.WEST);
        pill.add(searchField, BorderLayout.CENTER);

        filterPopup = new JPopupMenu();
        filterPopup.setBorder(new CompoundBorder(
            new LineBorder(new Color(0xE5E7EB), 1, true),
            new EmptyBorder(4, 0, 4, 0)));
        filterPopup.setBackground(C_SURFACE);

        filterPopup.add(makeSectionLabel("Search field:"));
        for (String opt : FIELD_FILTER_OPTIONS) {
            filterPopup.add(makeFilterItem(opt, () -> activeFieldFilter.equals(opt), () -> {
                activeFieldFilter = opt;
                updateFilterBtnLabel();
                applySearch();
                filterPopup.repaint();
                filterOptionsBtn.repaint();
            }));
            if ("All Fields".equals(opt)) filterPopup.add(makeThinSeparator());
        }

        filterPopup.add(Box.createVerticalStrut(4));
        filterPopup.add(makeThinSeparator());
        filterPopup.add(Box.createVerticalStrut(4));
        filterPopup.add(makeSectionLabel("Filter by status:"));

        for (String opt : STATUS_FILTER_OPTIONS) {
            filterPopup.add(makeFilterItem(opt, () -> activeStatusFilter.equals(opt), () -> {
                activeStatusFilter = opt;
                updateFilterBtnLabel();
                applySearch();
                filterPopup.repaint();
                filterOptionsBtn.repaint();
            }));
            if ("All Statuses".equals(opt)) filterPopup.add(makeThinSeparator());
        }

        filterOptionsBtn = new JButton("\u25BC  Filter Options") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean filtered = isAnyFilterActive();
                Color bg = filtered
                        ? C_BRAND_TINT
                        : (getModel().isRollover() ? new Color(0xF5F7FA) : C_SURFACE);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(filtered ? C_BRAND : new Color(0xD1D5DB));
                g2.setStroke(new BasicStroke(filtered ? 1.6f : 1.0f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        filterOptionsBtn.setFont(new Font(FONT, Font.PLAIN, 13));
        filterOptionsBtn.setForeground(C_TEXT);
        filterOptionsBtn.setContentAreaFilled(false);
        filterOptionsBtn.setBorderPainted(false);
        filterOptionsBtn.setFocusPainted(false);
        filterOptionsBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        filterOptionsBtn.setBorder(new EmptyBorder(0, 16, 0, 16));
        filterOptionsBtn.setPreferredSize(new Dimension(172, 46));
        filterOptionsBtn.addActionListener(e ->
            filterPopup.show(filterOptionsBtn, 0, filterOptionsBtn.getHeight() + 4));

        JPanel rightRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightRow.setOpaque(false);
        rightRow.add(filterOptionsBtn);

        bar.add(pill,     BorderLayout.CENTER);
        bar.add(rightRow, BorderLayout.EAST);

        return wrapper;
    }

    // ── Popup item factory ────────────────────────────────────────────────────
    private JMenuItem makeFilterItem(String label,
                                     java.util.function.BooleanSupplier isActive,
                                     Runnable onSelect) {
        final Color ACTIVE_TINT = C_BRAND_TINT;
        final Color ACTIVE_FG   = C_BRAND;
        final Color HOVER_TINT  = new Color(0xFDF4F7);

        JMenuItem item = new JMenuItem() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                boolean active  = isActive.getAsBoolean();
                boolean hovered = (hoveredPopupItem == this);

                if (active)        g2.setColor(ACTIVE_TINT);
                else if (hovered)  g2.setColor(HOVER_TINT);
                else               g2.setColor(C_SURFACE);
                g2.fillRect(0, 0, getWidth(), getHeight());

                if (active) {
                    g2.setColor(ACTIVE_FG);
                    g2.setFont(new Font(FONT, Font.BOLD, 13));
                    g2.drawString("\u2713", 10, getHeight() / 2 + 5);
                }

                g2.setColor(active ? ACTIVE_FG : C_TEXT);
                g2.setFont(new Font(FONT, active ? Font.BOLD : Font.PLAIN, 13));
                g2.drawString(label, 30, getHeight() / 2 + 5);
                g2.dispose();
            }
        };
        item.setPreferredSize(new Dimension(210, 34));
        item.setOpaque(false);
        item.setBorderPainted(false);
        item.setContentAreaFilled(false);
        item.setFocusPainted(false);
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        item.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hoveredPopupItem = item; item.repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hoveredPopupItem = null; item.repaint(); }
        });

        item.addActionListener(e -> onSelect.run());
        return item;
    }

    private JMenuItem makeSectionLabel(String text) {
        JMenuItem lbl = new JMenuItem(text) {
            @Override public boolean isEnabled() { return false; }
        };
        lbl.setFont(new Font(FONT, Font.BOLD, 10));
        lbl.setForeground(C_MUTED);
        lbl.setBorder(new EmptyBorder(4, 12, 2, 12));
        lbl.setBackground(C_SURFACE);
        lbl.setOpaque(true);
        return lbl;
    }

    private JSeparator makeThinSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0xE8ECF0));
        return sep;
    }

    private boolean isAnyFilterActive() {
        return !"All Fields".equals(activeFieldFilter)
            || !"All Statuses".equals(activeStatusFilter);
    }

    private void updateFilterBtnLabel() {
        boolean fieldOn  = !"All Fields".equals(activeFieldFilter);
        boolean statusOn = !"All Statuses".equals(activeStatusFilter);
        String lbl;
        if (fieldOn && statusOn)
            lbl = "\u25BC  " + activeFieldFilter.replace("By ", "") + " \u00B7 " + activeStatusFilter;
        else if (fieldOn)
            lbl = "\u25BC  " + activeFieldFilter;
        else if (statusOn)
            lbl = "\u25BC  " + activeStatusFilter;
        else
            lbl = "\u25BC  Filter Options";
        filterOptionsBtn.setText(lbl);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  TABLE CARD
    // ═══════════════════════════════════════════════════════════════════════════
    private JScrollPane buildTableCard() {
        String[] cols = {
            "Ticket Number", "Full Name", "College / Course",
            "Registration Date", "Registration Time", "Status"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c)       { return String.class; }
        };

        attendeeTable = new JTable(tableModel);
        attendeeTable.setFont(new Font(FONT, Font.PLAIN, 13));
        attendeeTable.setRowHeight(56);
        attendeeTable.setShowHorizontalLines(true);
        attendeeTable.setShowVerticalLines(false);
        attendeeTable.setGridColor(new Color(0xF1F5F9));
        attendeeTable.setIntercellSpacing(new Dimension(0, 0));
        attendeeTable.setBackground(ROW_EVEN);
        attendeeTable.setSelectionBackground(ROW_SEL);
        attendeeTable.setSelectionForeground(C_TEXT);
        attendeeTable.setFillsViewportHeight(true);
        attendeeTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        rowSorter = new TableRowSorter<>(tableModel);
        attendeeTable.setRowSorter(rowSorter);
        for (int i = 0; i < cols.length; i++) rowSorter.setSortable(i, false);

        int[] widths = {130, 175, 215, 130, 105, 130};
        TableColumnModel tcm = attendeeTable.getColumnModel();
        for (int i = 0; i < widths.length; i++)
            tcm.getColumn(i).setPreferredWidth(widths[i]);

        attendeeTable.setDefaultRenderer(Object.class, new HoverAltRowRenderer(attendeeTable));
        tcm.getColumn(0).setCellRenderer(new TicketRenderer(attendeeTable));
        tcm.getColumn(1).setCellRenderer(new BoldNameRenderer(attendeeTable));
        tcm.getColumn(5).setCellRenderer(new StatusBadgeRenderer(attendeeTable));

        JTableHeader th = attendeeTable.getTableHeader();
        th.setDefaultRenderer(new TableHeaderRenderer());
        th.setBackground(C_TABLE_HDR);
        th.setBorder(new MatteBorder(0, 0, 1, 0, C_BORDER));
        th.setPreferredSize(new Dimension(0, 44));
        th.setReorderingAllowed(false);

        bindCtrlASelectAll();

        JScrollPane scroll = new JScrollPane(attendeeTable);
        scroll.setBorder(new CompoundBorder(
            new RoundBorder(C_BORDER, 12),
            BorderFactory.createEmptyBorder()));
        scroll.getViewport().setBackground(ROW_EVEN);
        scroll.setBackground(ROW_EVEN);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    private void bindCtrlASelectAll() {
        KeyStroke ctrlA = KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK);
        attendeeTable.getInputMap(JComponent.WHEN_FOCUSED).put(ctrlA, "selectAllRows");
        attendeeTable.getActionMap().put("selectAllRows", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                int n = attendeeTable.getRowCount();
                if (n > 0) attendeeTable.setRowSelectionInterval(0, n - 1);
            }
        });
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(C_SURFACE);
        sb.setBorder(new CompoundBorder(
            new RoundBorder(C_BORDER, 12),
            new EmptyBorder(18, 14, 18, 14)));

        JLabel title = label("Quick Actions", Font.BOLD, 15, C_TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = label("Manage event attendees", Font.PLAIN, 12, C_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(2, 0, 14, 0));
        sb.add(title); sb.add(sub);

        sb.add(groupLabel("Actions"));
        sb.add(Box.createVerticalStrut(6));
        sb.add(mkFilledSbBtn("Register Walk-In",
                C_BRAND, C_BRAND_HOV, Color.WHITE, e -> registerAttendee()));
        sb.add(Box.createVerticalStrut(6));
        sb.add(mkOutlineSbBtn("Edit Registration",
                C_BRAND, C_BRAND_TINT, e -> editAttendee()));
        sb.add(Box.createVerticalStrut(6));
        sb.add(mkOutlineSbBtn("Check-In Selected",
                C_BRAND, C_BRAND_TINT, e -> checkInSelected()));
        sb.add(Box.createVerticalStrut(6));
        sb.add(mkOutlineSbBtn("Undo Cancellation",
                C_BRAND, C_BRAND_TINT, e -> undoCancellation()));

        sb.add(Box.createVerticalStrut(16));
        JSeparator sep = new JSeparator();
        sep.setForeground(C_BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        sb.add(sep);
        sb.add(Box.createVerticalStrut(14));

        sb.add(groupLabel("Danger Zone"));
        sb.add(Box.createVerticalStrut(6));
        sb.add(mkTintSbBtn("Cancel Selected",
                C_DANGER, C_DANGER_BG, C_DANGER_BD, e -> cancelSelected()));
        sb.add(Box.createVerticalStrut(6));
        sb.add(mkTintSbBtn("Delete Selected",
                C_DANGER, C_DANGER_BG, C_DANGER_BD, e -> deleteSelected()));

        sb.add(Box.createVerticalStrut(16));
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(C_BORDER);
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep2.setAlignmentX(Component.LEFT_ALIGNMENT);
        sb.add(sep2);
        sb.add(Box.createVerticalStrut(14));

        sb.add(mkGhostSbBtn("Backup Data", e -> backupData()));
        sb.add(Box.createVerticalGlue());

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(sb, BorderLayout.NORTH);
        return wrap;
    }

    private JLabel groupLabel(String text) {
        JLabel lbl = new JLabel(text.toUpperCase());
        lbl.setFont(new Font(FONT, Font.BOLD, 10));
        lbl.setForeground(C_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 2, 0, 0));
        return lbl;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BUTTON FACTORIES
    // ═══════════════════════════════════════════════════════════════════════════
    private JButton mkFilledBtn(String text, Color bg, Color hov, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? hov : bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleBtn(btn, bg, fg, new Font(FONT, Font.BOLD, 13));
        return btn;
    }

    private JButton mkFilledSbBtn(String text, Color bg, Color hov, Color fg, ActionListener al) {
        JButton btn = mkFilledBtn(text, bg, hov, fg);
        btn.addActionListener(al);
        applySbSize(btn);
        return btn;
    }

    private JButton mkOutlineSbBtn(String text, Color brandClr, Color hoverBg, ActionListener al) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? hoverBg : C_SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(brandClr);
                g2.setStroke(new BasicStroke(1.3f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleBtn(btn, C_SURFACE, brandClr, new Font(FONT, Font.PLAIN, 13));
        btn.addActionListener(al);
        applySbSize(btn);
        return btn;
    }

    private JButton mkTintSbBtn(String text, Color fg, Color bg, Color ring, ActionListener al) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.darker() : bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(ring);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleBtn(btn, bg, fg, new Font(FONT, Font.PLAIN, 13));
        btn.addActionListener(al);
        applySbSize(btn);
        return btn;
    }

    private JButton mkGhostSbBtn(String text, ActionListener al) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(0xF1F5F9) : C_SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(C_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleBtn(btn, C_SURFACE, C_MUTED, new Font(FONT, Font.PLAIN, 13));
        btn.addActionListener(al);
        applySbSize(btn);
        return btn;
    }

    private void styleBtn(JButton btn, Color bg, Color fg, Font font) {
        btn.setBackground(bg); btn.setForeground(fg); btn.setFont(font);
        btn.setContentAreaFilled(false); btn.setBorderPainted(false);
        btn.setFocusPainted(false); btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 12, 0, 12));
    }

    private void applySbSize(JButton btn) {
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(210, 40));
    }

    private JLabel label(String text, int style, int size, Color fg) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, style, size));
        l.setForeground(fg);
        return l;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  FOOTER
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        footer.setBackground(C_PAGE);
        footer.setBorder(new EmptyBorder(8, 24, 14, 24));
        statRegistered = new JLabel();
        statCheckedIn  = new JLabel();
        statCancelled  = new JLabel();
        for (JLabel l : new JLabel[]{statRegistered, statCheckedIn, statCancelled})
            l.setFont(new Font(FONT, Font.PLAIN, 13));
        footer.add(buildStatChip(C_DOT_GREY, statRegistered));
        footer.add(buildStatChip(C_DOT_BLUE, statCheckedIn));
        footer.add(buildStatChip(C_DOT_RED,  statCancelled));
        return footer;
    }

    private JPanel buildStatChip(Color dotColor, JLabel lbl) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setOpaque(false);
        JLabel dot = new JLabel("\u25CF");
        dot.setFont(new Font(FONT, Font.PLAIN, 10));
        dot.setForeground(dotColor);
        lbl.setForeground(C_TEXT_MID);
        p.add(dot); p.add(lbl);
        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CELL RENDERERS
    // ═══════════════════════════════════════════════════════════════════════════
    static class HoverAltRowRenderer extends DefaultTableCellRenderer {
        private final JTable table;
        private int lastHoveredRow = -1;

        HoverAltRowRenderer(JTable t) {
            this.table = t;
            t.addMouseMotionListener(new MouseMotionAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    int row = t.rowAtPoint(e.getPoint());
                    if (row != lastHoveredRow) { lastHoveredRow = row; t.repaint(); }
                }
            });
            t.addMouseListener(new MouseAdapter() {
                @Override public void mouseExited(MouseEvent e) {
                    lastHoveredRow = -1; t.repaint();
                }
            });
        }

        protected Color rowBg(boolean sel, int row) {
            if (sel) return ROW_SEL;
            if (row == lastHoveredRow) return ROW_HOVER;
            return row % 2 == 0 ? ROW_EVEN : ROW_ODD;
        }

        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            setFont(new Font(FONT, Font.PLAIN, 13));
            setForeground(sel ? t.getSelectionForeground() : C_TEXT_MID);
            setBackground(rowBg(sel, r));
            setBorder(new EmptyBorder(0, 10, 0, 8));
            return this;
        }
    }

    static class TicketRenderer extends HoverAltRowRenderer {
        TicketRenderer(JTable t) { super(t); }
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            setFont(new Font("Consolas", Font.PLAIN, 12));
            setForeground(sel ? t.getSelectionForeground() : C_MUTED);
            setBorder(new EmptyBorder(0, 14, 0, 8));
            return this;
        }
    }

    static class BoldNameRenderer extends HoverAltRowRenderer {
        BoldNameRenderer(JTable t) { super(t); }
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            setFont(new Font(FONT, Font.BOLD, 13));
            setForeground(sel ? t.getSelectionForeground() : C_TEXT);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }
    }

    static class StatusBadgeRenderer implements TableCellRenderer {
        private final HoverAltRowRenderer hoverBase;
        StatusBadgeRenderer(JTable t) { hoverBase = new HoverAltRowRenderer(t); }

        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String status = v == null ? "" : v.toString();

            final Color badgeBg, badgeFg;
            switch (status) {
                case "Checked-In" -> { badgeBg = C_CI_BG;  badgeFg = C_CI_FG;  }
                case "Registered" -> { badgeBg = C_REG_BG; badgeFg = C_REG_FG; }
                case "Cancelled"  -> { badgeBg = C_CAN_BG; badgeFg = C_CAN_FG; }
                default -> { badgeBg = new Color(0xF3F4F6); badgeFg = C_MUTED; }
            }

            JPanel cell = new JPanel(new GridBagLayout());
            cell.setOpaque(true);
            cell.setBackground(hoverBase.rowBg(sel, r));

            JLabel pill = new JLabel(status) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(badgeBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setForeground(badgeFg);
            pill.setFont(new Font(FONT, Font.BOLD, 11));
            pill.setOpaque(false);
            pill.setBorder(new EmptyBorder(5, 12, 5, 12));
            pill.setHorizontalAlignment(SwingConstants.CENTER);

            cell.add(pill, new GridBagConstraints());
            return cell;
        }
    }

    class TableHeaderRenderer implements TableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JPanel cell = new JPanel(new BorderLayout());
            cell.setBackground(C_TABLE_HDR);
            cell.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, C_BORDER),
                new EmptyBorder(0, c == 0 ? 14 : 10, 0, 8)));
            JLabel lbl = new JLabel(v == null ? "" : v.toString());
            lbl.setFont(new Font(FONT, Font.BOLD, 12));
            lbl.setForeground(C_MUTED);
            cell.add(lbl, BorderLayout.CENTER);
            return cell;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SEARCH & FILTER LOGIC
    // ═══════════════════════════════════════════════════════════════════════════
    private void applySearch() {
        refreshTable(searchField != null ? searchField.getText().trim() : "");
    }

    void refreshTable(String query) {
        filteredList.clear();
        filteredList.addAll(attendees);
        tableModel.setRowCount(0);
        for (Attendee a : attendees) {
            tableModel.addRow(new Object[]{
                "TKT-" + String.format("%03d", a.getTicketNumber()),
                a.getFullName(),
                a.getCollegeCourse(),
                a.getRegistrationDate(),
                a.getRegistrationTime(),
                a.getStatus()
            });
        }
        applyRowFilter(query);
        if (filterOptionsBtn != null) filterOptionsBtn.repaint();
        updateStats();
    }

    private void applyRowFilter(String query) {
        List<RowFilter<DefaultTableModel, Integer>> filters = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            String q = java.util.regex.Pattern.quote(query.trim());
            RowFilter<DefaultTableModel, Integer> f;
            switch (activeFieldFilter) {
                case "By Full Name"     -> f = RowFilter.regexFilter("(?i)" + q, 1);
                case "By Date"          -> f = RowFilter.regexFilter("(?i)" + q, 3);
                case "By Ticket Number" -> f = RowFilter.regexFilter("(?i)" + q, 0);
                default                 -> f = RowFilter.regexFilter("(?i)" + q);
            }
            filters.add(f);
        }

        if (!"All Statuses".equals(activeStatusFilter)) {
            filters.add(RowFilter.regexFilter(
                "^" + java.util.regex.Pattern.quote(activeStatusFilter) + "$",
                COL_STATUS));
        }

        if (filters.isEmpty())
            rowSorter.setRowFilter(null);
        else if (filters.size() == 1)
            rowSorter.setRowFilter(filters.get(0));
        else
            rowSorter.setRowFilter(RowFilter.andFilter(filters));

        filteredList.clear();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            try {
                attendeeTable.convertRowIndexToView(i);
                String ticket  = (String) tableModel.getValueAt(i, 0);
                int    tickNum = Integer.parseInt(ticket.replace("TKT-", ""));
                for (Attendee a : attendees)
                    if (a.getTicketNumber() == tickNum) { filteredList.add(a); break; }
            } catch (Exception ignored) { }
        }
    }

    void refreshTable() { refreshTable(""); }

    private void updateStats() {
        long reg = 0, ci = 0, can = 0;
        for (Attendee a : attendees) {
            switch (a.getStatus()) {
                case "Registered" -> reg++;
                case "Checked-In" -> ci++;
                case "Cancelled"  -> can++;
            }
        }
        int max = event.getMaxAttendees();
        String totalText = "Total Registered: " + attendees.size();
        if (max > 0) totalText += "  (capacity: " + activeCount(attendees) + "/" + max + ")";
        if (statRegistered != null) statRegistered.setText(totalText);
        if (statCheckedIn  != null) statCheckedIn .setText("Checked-In: " + ci);
        if (statCancelled  != null) statCancelled .setText("Cancelled: " + can);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  VALIDATION HELPERS
    // ═══════════════════════════════════════════════════════════════════════════
    private int activeCount(List<Attendee> list) {
        int count = 0;
        for (Attendee a : list)
            if (!"Cancelled".equals(a.getStatus())) count++;
        return count;
    }

    private boolean isCapacityFull(List<Attendee> list, int max) {
        return max > 0 && activeCount(list) >= max;
    }

    private int getRemainingSlots(List<Attendee> list, int max) {
        if (max <= 0) return Integer.MAX_VALUE;
        return Math.max(0, max - activeCount(list));
    }

    private int enforceCapacityCeiling(ArrayList<Attendee> list, int max) {
        if (max <= 0) return 0;
        int removed = 0;
        for (int i = list.size() - 1; i >= 0 && activeCount(list) > max; i--) {
            if (!"Cancelled".equals(list.get(i).getStatus())) {
                list.remove(i);
                removed++;
            }
        }
        return removed;
    }

    private boolean isDuplicate(String name, List<Attendee> list) {
        if (name == null || name.trim().isEmpty()) return false;
        String normalised = name.trim().toLowerCase();
        for (Attendee a : list)
            if (a.getFullName() != null && a.getFullName().trim().toLowerCase().equals(normalised))
                return true;
        return false;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DATA HELPERS
    // ═══════════════════════════════════════════════════════════════════════════
    private void saveData() {
        JsonHandler.saveAttendees(attendees, event.getAttendeesFileName());
    }

    private int nextTicket() {
        int max = 0;
        for (Attendee a : attendees) if (a.getTicketNumber() > max) max = a.getTicketNumber();
        return max + 1;
    }

    private List<Attendee> getSelectedAttendees() {
        int[] viewRows = attendeeTable.getSelectedRows();
        List<Attendee> sel = new ArrayList<>();
        for (int vr : viewRows) {
            int mr = attendeeTable.convertRowIndexToModel(vr);
            String ticket  = (String) tableModel.getValueAt(mr, 0);
            int    tickNum = Integer.parseInt(ticket.replace("TKT-", ""));
            for (Attendee a : attendees)
                if (a.getTicketNumber() == tickNum) { sel.add(a); break; }
        }
        return sel;
    }

    private Attendee getSingleSelectedAttendee() {
        int count = attendeeTable.getSelectedRowCount();
        if (count == 0) {
            JOptionPane.showMessageDialog(this, "Please select an attendee first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        if (count > 1) {
            JOptionPane.showMessageDialog(this,
                    "This action works on one attendee at a time.",
                    "Multiple Selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        List<Attendee> sel = getSelectedAttendees();
        return sel.isEmpty() ? null : sel.get(0);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CRUD HANDLERS
    // ═══════════════════════════════════════════════════════════════════════════


   
    private void registerAttendee() {
        int max = event.getMaxAttendees();

        // 1. Hard capacity block (checked before opening the dialog)
        if (isCapacityFull(attendees, max)) {
            showCapacityFullDialog(max);
            return;
        }

        // 2. Near-capacity advisory
        int remaining = getRemainingSlots(attendees, max);
        if (remaining == 1) {
            JOptionPane.showMessageDialog(this,
                    "<html><b>Almost Full:</b> Only <b>1 slot</b> remaining for this event.<br>"
                    + "This will be the last registration accepted.</html>",
                    "Almost Full", JOptionPane.WARNING_MESSAGE);
        } else if (remaining <= 3 && remaining > 1) {
            JOptionPane.showMessageDialog(this,
                    "<html><b>Nearly Full:</b> Only <b>" + remaining + " slots</b> remaining.</html>",
                    "Nearly Full", JOptionPane.INFORMATION_MESSAGE);
        }

        RegisterAttendeeDialog dlg = new RegisterAttendeeDialog(this, event, nextTicket());


        dlg.setOnRegisteredCallback(() -> {
            Attendee created = dlg.getCreatedAttendee();
            if (created == null) return;

            String name = created.getFullName();

    
            if (name == null || name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Attendee name cannot be empty.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Re-check capacity: the user might have taken a while to fill the form
            // and another registration could have arrived in the meantime.
            if (isCapacityFull(attendees, max)) {
                showCapacityFullDialog(max);
                return;
            }

            // 4. Duplicate name guard
            if (isDuplicate(name, attendees)) {
                JOptionPane.showMessageDialog(this,
                        "<html>Duplicate attendee detected.<br>"
                        + "<b>" + name.trim() + "</b> is already registered for this event.</html>",
                        "Duplicate Attendee", JOptionPane.WARNING_MESSAGE);
                return;
            }

            attendees.add(created);
            saveData();
            applySearch();
        });

        dlg.setVisible(true); // non-blocking for JFrame — callback fires when the
                              // user completes registration inside the window
    }

    /**
     * Shows a standardised "event is full" dialog.
     */
    private void showCapacityFullDialog(int max) {
        JOptionPane.showMessageDialog(this,
                "<html><b>Cannot register attendee. Event is already full.</b><br><br>"
                + (max > 0
                    ? "This event has reached its maximum capacity of <b>" + max + " attendees</b>.<br>"
                      + "To add more attendees, cancel an existing registration first."
                    : "The event has reached its capacity limit.")
                + "</html>",
                "Event Full", JOptionPane.WARNING_MESSAGE);
    }


    private void editAttendee() {
        Attendee a = getSingleSelectedAttendee();
        if (a == null) return;

        EditAttendeeDialog dlg = new EditAttendeeDialog(this, a);


        dlg.setOnSavedCallback(() -> {
            saveData();
            applySearch();
        });

        dlg.setVisible(true); // non-blocking for JFrame — callback fires on save
    }

    private void checkInSelected() {
        List<Attendee> sel = getSelectedAttendees();
        if (sel.isEmpty()) { noSel(); return; }
        if (sel.size() == 1) {
            Attendee a = sel.get(0);
            if ("Cancelled".equals(a.getStatus()))  { info("Cannot check-in a cancelled registration."); return; }
            if ("Checked-In".equals(a.getStatus())) { info(a.getFullName() + " is already checked in."); return; }
            a.setStatus("Checked-In"); saveData(); applySearch();
            info(a.getFullName() + " checked in successfully!");
        } else {
            List<Attendee> eligible = new ArrayList<>();
            int alreadyCI = 0, cancelled = 0;
            for (Attendee a : sel) {
                if ("Checked-In".equals(a.getStatus()))    alreadyCI++;
                else if ("Cancelled".equals(a.getStatus())) cancelled++;
                else eligible.add(a);
            }
            if (eligible.isEmpty()) { info("<html>No eligible attendees. Already CI: <b>"
                    + alreadyCI + "</b>  Cancelled: <b>" + cancelled + "</b></html>"); return; }
            if (confirm("<html>Check-in <b>" + eligible.size() + " attendee(s)</b>?</html>")) {
                for (Attendee a : eligible) a.setStatus("Checked-In");
                saveData(); applySearch();
                info("<html><b>" + eligible.size() + " attendee(s)</b> checked in.</html>");
            }
        }
    }

    private void cancelSelected() {
        List<Attendee> sel = getSelectedAttendees();
        if (sel.isEmpty()) { noSel(); return; }
        if (sel.size() == 1) {
            Attendee a = sel.get(0);
            if ("Cancelled".equals(a.getStatus())) { info(a.getFullName() + " is already cancelled."); return; }
            if (confirm("<html>Cancel registration for <b>" + a.getFullName() + "</b>?</html>")) {
                a.setStatus("Cancelled"); saveData(); applySearch();
            }
        } else {
            List<Attendee> eligible = new ArrayList<>();
            for (Attendee a : sel) if (!"Cancelled".equals(a.getStatus())) eligible.add(a);
            if (eligible.isEmpty()) { info("All selected are already Cancelled."); return; }
            if (confirm("<html>Cancel <b>" + eligible.size() + " attendee(s)</b>?</html>")) {
                for (Attendee a : eligible) a.setStatus("Cancelled");
                saveData(); applySearch();
                info("<html><b>" + eligible.size() + " attendee(s)</b> marked Cancelled.</html>");
            }
        }
    }

    private void deleteSelected() {
        List<Attendee> sel = getSelectedAttendees();
        if (sel.isEmpty()) { noSel(); return; }
        String msg = sel.size() == 1
                ? "<html>Delete registration for <b>" + sel.get(0).getFullName() + "</b>?</html>"
                : "<html>Permanently delete <b>" + sel.size()
                  + " registration(s)</b>?<br><font color='red'>This cannot be undone.</font></html>";
        if (confirm(msg)) {
            attendees.removeAll(sel); saveData(); applySearch();
            if (sel.size() > 1) info("<html><b>" + sel.size() + " registration(s)</b> deleted.</html>");
        }
    }

    private void undoCancellation() {
        List<Attendee> sel = getSelectedAttendees();
        if (sel.isEmpty()) { noSel(); return; }
        int max = event.getMaxAttendees();

        if (sel.size() == 1) {
            Attendee a = sel.get(0);
            if (!"Cancelled".equals(a.getStatus())) {
                info("<html><b>" + a.getFullName() + "</b> is not cancelled.</html>"); return;
            }
            if (isCapacityFull(attendees, max)) {
                showCapacityFullDialog(max);
                return;
            }
            if (confirm("<html>Restore <b>" + a.getFullName() + "</b> to <b>Registered</b>?</html>")) {
                a.setStatus("Registered"); saveData(); applySearch();
            }
        } else {
            List<Attendee> eligible = new ArrayList<>();
            for (Attendee a : sel) if ("Cancelled".equals(a.getStatus())) eligible.add(a);
            if (eligible.isEmpty()) { info("None of the selected attendees are Cancelled."); return; }

            int remaining = getRemainingSlots(attendees, max);
            int canRestore = (max > 0) ? Math.min(eligible.size(), remaining) : eligible.size();

            if (max > 0 && remaining == 0) {
                showCapacityFullDialog(max);
                return;
            }
            if (max > 0 && eligible.size() > remaining) {
                JOptionPane.showMessageDialog(this,
                        "<html><b>Partial restore only:</b> Only <b>" + remaining + " slot(s)</b> available.<br>"
                        + "Only the first <b>" + remaining + "</b> of <b>" + eligible.size()
                        + " selected</b> attendees can be restored.</html>",
                        "Capacity Limit", JOptionPane.WARNING_MESSAGE);
            }

            if (confirm("<html>Restore <b>" + canRestore + " attendee(s)</b> to <b>Registered</b>?</html>")) {
                for (int i = 0; i < canRestore; i++) eligible.get(i).setStatus("Registered");
                saveData(); applySearch();
                info("<html><b>" + canRestore + " attendee(s)</b> restored to Registered.</html>");
            }
        }
    }

    private void noSel() { info("Please select at least one attendee."); }
    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BACKUP / RESTORE
    // ═══════════════════════════════════════════════════════════════════════════
    private void backupData() {
        Object[] options = {"Create Backup", "Restore from Backup", "Delete a Backup", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
                "<html><b>Backup / Restore</b><br>Event: <b>" + event.getEventName() + "</b></html>",
                "Backup & Restore", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == 0)      doCreateBackup();
        else if (choice == 1) doRestoreBackup();
        else if (choice == 2) doDeleteBackup();
    }

    private void doCreateBackup() {
        String ts       = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String safeName = event.getEventName().replaceAll("[^a-zA-Z0-9_]", "_");
        String dir      = "data/backups/" + safeName + "_" + ts;
        try {
            Files.createDirectories(Paths.get(dir));
            Path src = Paths.get("data/" + event.getAttendeesFileName());
            Path dst = Paths.get(dir + "/attendees.json");
            if (Files.exists(src)) Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
            else Files.writeString(dst, "[]");
            Path evPath = Paths.get("data/events.json");
            if (Files.exists(evPath))
                Files.copy(evPath, Paths.get(dir + "/events.json"), StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(Paths.get(dir + "/backup_info.txt"), buildBackupSummary(ts));
            info("<html><b>Backup complete!</b><br>Location: <i>" + dir + "</i></html>");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Backup failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DELETE BACKUP
    // ═══════════════════════════════════════════════════════════════════════════
    private void doDeleteBackup() {
        File backupRoot = new File("data/backups");
        if (!backupRoot.exists()) { info("No backups found."); return; }
        File[] allDirs = backupRoot.listFiles(File::isDirectory);
        if (allDirs == null || allDirs.length == 0) { info("No backups found to delete."); return; }

        java.util.Arrays.sort(allDirs, (a, b) -> b.getName().compareTo(a.getName()));
        ArrayList<Event> allEvents = JsonHandler.loadEvents();
        java.util.LinkedHashMap<String, String> safeToReal = new java.util.LinkedHashMap<>();
        for (Event ev : allEvents)
            safeToReal.put(ev.getEventName().replaceAll("[^a-zA-Z0-9_]", "_"), ev.getEventName());

        DefaultListModel<String> listModel = new DefaultListModel<>();
        java.util.LinkedHashMap<String, File> labelToDir = new java.util.LinkedHashMap<>();

        for (File d : allDirs) {
            String fn  = d.getName();
            String ts  = fn.length() >= 15 ? fn.substring(fn.length() - 15) : fn;
            String pfx = fn.length() >= 16 ? fn.substring(0, fn.length() - 16) : fn;
            String realName = safeToReal.getOrDefault(pfx, pfx.replace("_", " "));

            String formattedTs = ts;
            if (ts.matches("\\d{8}_\\d{6}"))
                formattedTs = ts.substring(0, 4) + "-" + ts.substring(4, 6) + "-" + ts.substring(6, 8)
                        + "  " + ts.substring(9, 11) + ":" + ts.substring(11, 13) + ":" + ts.substring(13, 15);

            File af  = new File(d, "attendees.json");
            int  cnt = af.exists() ? JsonHandler.loadAttendeesFromPath(af.getPath()).size() : 0;

            String label = realName + "  —  " + formattedTs + "  (" + cnt + " attendees)";
            listModel.addElement(label);
            labelToDir.put(label, d);
        }

        JList<String> backupList = new JList<>(listModel);
        backupList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        backupList.setFont(new Font(FONT, Font.PLAIN, 13));
        backupList.setFixedCellHeight(32);
        backupList.setBackground(new Color(0xF8F9FC));
        backupList.setSelectionBackground(C_DANGER);
        backupList.setSelectionForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(backupList);
        scroll.setPreferredSize(new Dimension(560, 260));
        scroll.setBorder(new LineBorder(C_BORDER, 1, true));

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);

        JPanel warningBanner = new JPanel(new BorderLayout());
        warningBanner.setBackground(C_DANGER_BG);
        warningBanner.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 1, 0, C_DANGER_BD),
                new EmptyBorder(8, 14, 8, 14)));
        JLabel warningLbl = new JLabel(
                "<html><b>\u26A0  Warning:</b> Deleted backups cannot be recovered. "
                + "Select one or more backups to permanently delete.</html>");
        warningLbl.setFont(new Font(FONT, Font.PLAIN, 12));
        warningLbl.setForeground(C_DANGER);
        warningBanner.add(warningLbl, BorderLayout.CENTER);

        JLabel instLbl = new JLabel("Select backup(s) to delete (Ctrl+Click for multiple):");
        instLbl.setFont(new Font(FONT, Font.BOLD, 12));
        instLbl.setForeground(C_TEXT);

        panel.add(warningBanner, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(10), BorderLayout.CENTER);
        panel.add(scroll, BorderLayout.SOUTH);

        JPanel mid = new JPanel(new BorderLayout(0, 6));
        mid.setOpaque(false);
        mid.add(instLbl, BorderLayout.NORTH);
        mid.add(scroll, BorderLayout.CENTER);
        panel.remove(scroll);
        panel.add(mid, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                this, panel,
                "Delete Backups",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        List<String> selected = backupList.getSelectedValuesList();
        if (selected.isEmpty()) {
            info("No backups selected.");
            return;
        }

        String confirmMsg = selected.size() == 1
                ? "<html>Permanently delete this backup?<br><b>" + selected.get(0) + "</b></html>"
                : "<html>Permanently delete <b>" + selected.size() + " backups</b>?<br>"
                  + "<font color='red'>This cannot be undone.</font></html>";

        if (!confirm(confirmMsg)) return;

        int deleted = 0;
        List<String> failed = new ArrayList<>();
        for (String lbl : selected) {
            File dir = labelToDir.get(lbl);
            if (dir != null) {
                try {
                    deleteDirectoryRecursively(dir.toPath());
                    deleted++;
                } catch (IOException ex) {
                    failed.add(dir.getName() + ": " + ex.getMessage());
                }
            }
        }

        if (failed.isEmpty()) {
            info("<html><b>" + deleted + " backup(s)</b> deleted successfully.</html>");
        } else {
            StringBuilder sb = new StringBuilder("<html><b>" + deleted + " deleted.</b><br>Failed:<br>");
            for (String f : failed) sb.append("&bull; ").append(f).append("<br>");
            sb.append("</html>");
            JOptionPane.showMessageDialog(this, sb.toString(), "Partial Delete", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteDirectoryRecursively(Path path) throws IOException {
        if (Files.isDirectory(path)) {
            try (java.util.stream.Stream<Path> entries = Files.walk(path)) {
                entries.sorted(java.util.Comparator.reverseOrder())
                       .forEach(p -> {
                           try { Files.delete(p); }
                           catch (IOException ex) { throw new RuntimeException(ex); }
                       });
            }
        } else {
            Files.deleteIfExists(path);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  RESTORE BACKUP
    // ═══════════════════════════════════════════════════════════════════════════
    private void doRestoreBackup() {
        File backupRoot = new File("data/backups");
        if (!backupRoot.exists()) { info("No backups found."); return; }
        File[] allDirs = backupRoot.listFiles(File::isDirectory);
        if (allDirs == null || allDirs.length == 0) { info("No backups found."); return; }

        java.util.LinkedHashMap<String, ArrayList<File>> byEvent = new java.util.LinkedHashMap<>();
        for (File d : allDirs) {
            String name = d.getName();
            int ti = name.length() >= 15 ? name.lastIndexOf('_', name.length() - 7) : -1;
            String key = ti > 0 ? name.substring(0, ti) : name;
            byEvent.computeIfAbsent(key, k -> new ArrayList<>()).add(d);
        }
        for (ArrayList<File> list : byEvent.values())
            list.sort((a, b) -> b.getName().compareTo(a.getName()));

        ArrayList<Event> allEvents = JsonHandler.loadEvents();
        java.util.LinkedHashMap<String, String> safeToReal = new java.util.LinkedHashMap<>();
        for (Event ev : allEvents)
            safeToReal.put(ev.getEventName().replaceAll("[^a-zA-Z0-9_]", "_"), ev.getEventName());

        String   curSafe = event.getEventName().replaceAll("[^a-zA-Z0-9_]", "_");
        String[] srcKeys = byEvent.keySet().toArray(new String[0]);
        String[] srcLbls = new String[srcKeys.length];
        int defSrc = 0;
        for (int i = 0; i < srcKeys.length; i++) {
            String real = safeToReal.getOrDefault(srcKeys[i], srcKeys[i].replace("_", " "));
            int cnt = byEvent.get(srcKeys[i]).size();
            srcLbls[i] = real + "  (" + cnt + " backup" + (cnt == 1 ? "" : "s") + ")";
            if (srcKeys[i].equals(curSafe)) defSrc = i;
        }

        final String[]                                         fKeys = srcKeys;
        final java.util.LinkedHashMap<String, ArrayList<File>> fBy   = byEvent;

        JDialog dlg = new JDialog(this, "Restore from Backup", true);
        dlg.setSize(820, 680);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_SURFACE);

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(C_BRAND);
        hdr.setBorder(new EmptyBorder(14, 20, 14, 20));
        JPanel hdrStack = new JPanel();
        hdrStack.setLayout(new BoxLayout(hdrStack, BoxLayout.Y_AXIS));
        hdrStack.setOpaque(false);
        JLabel hdrTitle = new JLabel("Restore from Backup");
        hdrTitle.setFont(new Font(FONT, Font.BOLD, 15));
        hdrTitle.setForeground(Color.WHITE);
        JLabel hdrSub = new JLabel("Browse snapshots — restore selected attendees to any event.");
        hdrSub.setFont(new Font(FONT, Font.PLAIN, 11));
        hdrSub.setForeground(new Color(255, 200, 220));
        hdrStack.add(hdrTitle);
        hdrStack.add(Box.createVerticalStrut(2));
        hdrStack.add(hdrSub);
        hdr.add(hdrStack, BorderLayout.CENTER);

        JPanel step0 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        step0.setBackground(C_BRAND_TINT);
        step0.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, C_BRAND_BD),
                new EmptyBorder(2, 8, 2, 8)));
        JLabel lbSrc = new JLabel("Source event:");
        lbSrc.setFont(new Font(FONT, Font.BOLD, 12));
        lbSrc.setForeground(C_BRAND);
        step0.add(lbSrc);
        JComboBox<String> srcBox = new JComboBox<>(srcLbls);
        srcBox.setSelectedIndex(defSrc);
        srcBox.setFont(new Font(FONT, Font.PLAIN, 12));
        srcBox.setPreferredSize(new Dimension(340, 30));
        step0.add(srcBox);

        JPanel topStack = new JPanel(new BorderLayout());
        topStack.add(hdr,   BorderLayout.NORTH);
        topStack.add(step0, BorderLayout.SOUTH);
        root.add(topStack, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 10, 0));
        content.setBackground(C_SURFACE);
        content.setBorder(new EmptyBorder(12, 16, 8, 16));

        DefaultListModel<String> bkModel = new DefaultListModel<>();
        JList<String>            bkList  = new JList<>(bkModel);
        bkList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bkList.setFont(new Font(FONT, Font.PLAIN, 12));
        bkList.setFixedCellHeight(30);
        bkList.setBackground(new Color(0xF8F9FC));
        bkList.setSelectionBackground(RESTORE_SEL_BG);
        bkList.setSelectionForeground(RESTORE_SEL_FG);

        JPanel lp = new JPanel(new BorderLayout(0, 6));
        lp.setBackground(C_SURFACE);
        JLabel lbBk = new JLabel("Select Snapshot:");
        lbBk.setFont(new Font(FONT, Font.BOLD, 12));
        lp.add(lbBk, BorderLayout.NORTH);
        lp.add(new JScrollPane(bkList), BorderLayout.CENTER);
        content.add(lp);

        DefaultListModel<String> attModel = new DefaultListModel<>();
        JList<String>            attList  = new JList<>(attModel);
        attList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        attList.setFont(new Font(FONT, Font.PLAIN, 12));
        attList.setFixedCellHeight(28);
        attList.setBackground(new Color(0xF8F9FC));
        attList.setSelectionBackground(RESTORE_SEL_BG);
        attList.setSelectionForeground(RESTORE_SEL_FG);

        KeyStroke ctrlA = KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK);
        attList.getInputMap(JComponent.WHEN_FOCUSED).put(ctrlA, "selectAllAttendees");
        attList.getActionMap().put("selectAllAttendees", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                int sz = attModel.getSize();
                if (sz > 0) attList.setSelectionInterval(0, sz - 1);
            }
        });

        JPanel rp = new JPanel(new BorderLayout(0, 6));
        rp.setBackground(C_SURFACE);
        JLabel lbAtt = new JLabel("Select Attendees (Ctrl+A = all, Ctrl+Click = multi):");
        lbAtt.setFont(new Font(FONT, Font.BOLD, 12));
        rp.add(lbAtt, BorderLayout.NORTH);
        rp.add(new JScrollPane(attList), BorderLayout.CENTER);
        content.add(rp);

        root.add(content, BorderLayout.CENTER);

        @SuppressWarnings("unchecked")
        final ArrayList<File>[]               curFiles = new ArrayList[]{new ArrayList<>()};
        @SuppressWarnings("unchecked")
        final ArrayList<ArrayList<Attendee>>[] curAtts  = new ArrayList[]{new ArrayList<>()};

        Runnable loadBk = () -> {
            int si = srcBox.getSelectedIndex();
            if (si < 0) return;
            ArrayList<File> bFiles = fBy.getOrDefault(fKeys[si], new ArrayList<>());
            curFiles[0] = bFiles;
            ArrayList<ArrayList<Attendee>> aLists = new ArrayList<>();
            for (File bf : bFiles) {
                File af = new File(bf, "attendees.json");
                aLists.add(af.exists()
                        ? JsonHandler.loadAttendeesFromPath(af.getPath())
                        : new ArrayList<>());
            }
            curAtts[0] = aLists;
            bkModel.clear();
            attModel.clear();
            for (File bf : bFiles) {
                String fn = bf.getName(), ts = fn;
                int us = fn.lastIndexOf('_', fn.length() - 7);
                if (us > 0) ts = fn.substring(us + 1);
                if (ts.matches("\\d{8}_\\d{6}"))
                    ts = ts.substring(0, 4) + "-" + ts.substring(4, 6) + "-" + ts.substring(6, 8)
                            + "  " + ts.substring(9, 11) + ":" + ts.substring(11, 13) + ":" + ts.substring(13, 15);
                File af  = new File(bf, "attendees.json");
                int  cnt = af.exists() ? JsonHandler.loadAttendeesFromPath(af.getPath()).size() : 0;
                bkModel.addElement("  " + ts + "   (" + cnt + " attendees)");
            }
            if (!bFiles.isEmpty()) bkList.setSelectedIndex(0);
        };

        Runnable loadAtt = () -> {
            int bi = bkList.getSelectedIndex();
            attModel.clear();
            if (bi < 0 || bi >= curAtts[0].size()) return;
            for (Attendee a : curAtts[0].get(bi))
                attModel.addElement(String.format("  #%-4d  %-28s  %-6s  [%s]",
                        a.getTicketNumber(), a.getFullName(), a.getCollegeCourse(), a.getStatus()));
        };

        srcBox.addActionListener(e -> loadBk.run());
        bkList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadAtt.run(); });
        loadBk.run();

        JPanel targetBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        targetBar.setBackground(new Color(0xFDF4F7));
        targetBar.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, C_BORDER),
                new EmptyBorder(4, 6, 4, 6)));
        JLabel lbTgt = new JLabel("Restore INTO:");
        lbTgt.setFont(new Font(FONT, Font.BOLD, 12));
        targetBar.add(lbTgt);
        String[] evNames = new String[allEvents.size()];
        int curIdx = 0;
        for (int i = 0; i < allEvents.size(); i++) {
            evNames[i] = allEvents.get(i).getEventName();
            if (allEvents.get(i).getEventName().equals(event.getEventName())) curIdx = i;
        }
        JComboBox<String> tgtBox = new JComboBox<>(evNames);
        tgtBox.setSelectedIndex(curIdx);
        tgtBox.setFont(new Font(FONT, Font.PLAIN, 12));
        tgtBox.setPreferredSize(new Dimension(240, 30));
        targetBar.add(tgtBox);

        JLabel lbMode = new JLabel("  Mode:");
        lbMode.setFont(new Font(FONT, Font.BOLD, 12));
        targetBar.add(lbMode);
        JComboBox<String> modeBox = new JComboBox<>(
                new String[]{"Merge (add to existing)", "Replace (overwrite all)"});
        modeBox.setFont(new Font(FONT, Font.PLAIN, 12));
        modeBox.setPreferredSize(new Dimension(200, 30));
        targetBar.add(modeBox);

        JLabel capacityInfoLbl = new JLabel();
        capacityInfoLbl.setFont(new Font(FONT, Font.ITALIC, 11));
        capacityInfoLbl.setForeground(C_MUTED);
        targetBar.add(capacityInfoLbl);

        Runnable updateCapacityInfo = () -> {
            int ti = tgtBox.getSelectedIndex();
            if (ti < 0 || ti >= allEvents.size()) { capacityInfoLbl.setText(""); return; }
            Event tgt    = allEvents.get(ti);
            int   tgtMax = tgt.getMaxAttendees();
            if (tgtMax <= 0) {
                capacityInfoLbl.setText("  Unlimited capacity");
                capacityInfoLbl.setForeground(C_INFO);
            } else {
                ArrayList<Attendee> tgtAtts = JsonHandler.loadAttendees(tgt.getAttendeesFileName());
                int active    = activeCount(tgtAtts);
                int remaining = getRemainingSlots(tgtAtts, tgtMax);
                String text = "  Capacity: " + active + "/" + tgtMax + " used  (" + remaining + " slot(s) free)";
                capacityInfoLbl.setText(text);
                capacityInfoLbl.setForeground(remaining == 0 ? C_DANGER : (remaining <= 3 ? C_WARN : C_INFO));
            }
        };
        tgtBox.addActionListener(e -> updateCapacityInfo.run());
        updateCapacityInfo.run();

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        btnRow.setBackground(C_SURFACE);
        btnRow.setBorder(new MatteBorder(1, 0, 0, 0, C_BORDER));

        JButton cancelDlgBtn = new JButton("Cancel");
        cancelDlgBtn.setFont(new Font(FONT, Font.PLAIN, 12));
        cancelDlgBtn.addActionListener(e -> dlg.dispose());

        JButton selAllBtn = new JButton("Select All");
        selAllBtn.setFont(new Font(FONT, Font.PLAIN, 12));
        selAllBtn.addActionListener(e -> {
            int sz = attModel.getSize();
            if (sz > 0) attList.setSelectionInterval(0, sz - 1);
        });

        JButton restBtn = new JButton("Restore Selected \u2192") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? C_BRAND_HOV : C_BRAND);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        restBtn.setFont(new Font(FONT, Font.BOLD, 12));
        restBtn.setForeground(Color.WHITE);
        restBtn.setContentAreaFilled(false);
        restBtn.setBorderPainted(false);
        restBtn.setFocusPainted(false);
        restBtn.setOpaque(false);
        restBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        restBtn.setBorder(new EmptyBorder(6, 16, 6, 16));

        restBtn.addActionListener(ev -> {
            int bi = bkList.getSelectedIndex();
            if (bi < 0) { info("Select a snapshot."); return; }

            int[] selectedIndices = attList.getSelectedIndices();
            if (selectedIndices.length == 0) {
                info("Select at least one attendee to restore.");
                return;
            }

            int ti = tgtBox.getSelectedIndex();
            if (ti < 0) { info("Select a target event."); return; }

            Event   tgtEv   = allEvents.get(ti);
            int     tgtMax  = tgtEv.getMaxAttendees();
            boolean replace = modeBox.getSelectedIndex() == 1;

            ArrayList<Attendee> bkAtts    = curAtts[0].get(bi);
            ArrayList<Attendee> toRestore = new ArrayList<>();
            for (int r : selectedIndices) toRestore.add(bkAtts.get(r));

            if (tgtMax > 0) {
                ArrayList<Attendee> baseList;
                if (replace) {
                    baseList = new ArrayList<>();
                } else {
                    baseList = JsonHandler.loadAttendees(tgtEv.getAttendeesFileName());
                }
                int available = getRemainingSlots(baseList, tgtMax);

                long validCount = toRestore.stream()
                        .filter(a -> a.getFullName() != null && !a.getFullName().trim().isEmpty())
                        .count();

                if (available == 0) {
                    JOptionPane.showMessageDialog(dlg,
                            "<html><b>Cannot restore. Event is already full.</b><br><br>"
                            + "The target event <b>" + tgtEv.getEventName() + "</b> has reached "
                            + "its maximum capacity of <b>" + tgtMax + " attendees</b>.<br>"
                            + "No attendees can be added.</html>",
                            "Event Full", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (validCount > available) {
                    int proceed = JOptionPane.showConfirmDialog(dlg,
                            "<html><b>Capacity Warning</b><br><br>"
                            + "You selected <b>" + validCount + " attendee(s)</b> to restore,<br>"
                            + "but only <b>" + available + " slot(s)</b> are available in <b>"
                            + tgtEv.getEventName() + "</b>.<br><br>"
                            + "Only <b>" + available + " attendee(s)</b> can be restored for this event.<br>"
                            + "The remaining <b>" + (validCount - available) + "</b> will be skipped.<br><br>"
                            + "Do you want to proceed with a partial restore?</html>",
                            "Capacity Limit", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (proceed != JOptionPane.YES_OPTION) return;
                }
            }

            if (!confirm("<html>Restore <b>" + toRestore.size() + " attendee(s)</b> into <b>"
                    + tgtEv.getEventName() + "</b>?<br>Mode: <b>"
                    + (replace ? "REPLACE" : "MERGE") + "</b></html>")) return;

            try {
                ArrayList<Attendee> tgtAtts;
                List<String> duplicateNames  = new ArrayList<>();
                int          capacityBlocked = 0;

                if (replace) {
                    tgtAtts = new ArrayList<>();
                    for (Attendee orig : toRestore) {
                        String name = orig.getFullName();
                        if (name == null || name.trim().isEmpty()) continue;

                        if (isCapacityFull(tgtAtts, tgtMax)) {
                            capacityBlocked++;
                            continue;
                        }

                        if (isDuplicate(name, tgtAtts)) {
                            duplicateNames.add(name.trim());
                            continue;
                        }

                        tgtAtts.add(new Attendee(
                                orig.getTicketNumber(), orig.getFullName(),
                                orig.getCollegeCourse(), orig.getRegistrationDate(),
                                orig.getRegistrationTime(), "Registered"));
                    }

                } else {
                    tgtAtts = JsonHandler.loadAttendees(tgtEv.getAttendeesFileName());
                    int maxTicket = 0;
                    for (Attendee a : tgtAtts)
                        if (a.getTicketNumber() > maxTicket) maxTicket = a.getTicketNumber();

                    for (Attendee orig : toRestore) {
                        String name = orig.getFullName();
                        if (name == null || name.trim().isEmpty()) continue;

                        if (isCapacityFull(tgtAtts, tgtMax)) {
                            capacityBlocked++;
                            continue;
                        }

                        if (isDuplicate(name, tgtAtts)) {
                            duplicateNames.add(name.trim());
                            continue;
                        }

                        maxTicket++;
                        tgtAtts.add(new Attendee(
                                maxTicket, orig.getFullName(),
                                orig.getCollegeCourse(), orig.getRegistrationDate(),
                                orig.getRegistrationTime(), "Registered"));
                    }
                }

                int trimmed = enforceCapacityCeiling(tgtAtts, tgtMax);
                if (trimmed > 0) {
                    capacityBlocked += trimmed;
                    JOptionPane.showMessageDialog(dlg,
                            "<html><b>Internal safety check triggered.</b><br><br>"
                            + trimmed + " extra attendee(s) were removed before saving<br>"
                            + "to keep the event within its capacity of <b>" + tgtMax + "</b>.<br><br>"
                            + "Please report this to your system administrator.</html>",
                            "Overflow Prevented", JOptionPane.WARNING_MESSAGE);
                }

                int finalActiveCount = activeCount(tgtAtts);
                if (tgtMax > 0 && finalActiveCount > tgtMax) {
                    JOptionPane.showMessageDialog(dlg,
                            "<html><b>Critical: Capacity overflow detected.</b><br>"
                            + "Save aborted. Active count (" + finalActiveCount
                            + ") exceeds max (" + tgtMax + ").<br>"
                            + "No data was written. Please try again.</html>",
                            "Save Aborted", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (capacityBlocked > 0) {
                    JOptionPane.showMessageDialog(dlg,
                            "<html><b>Capacity limit reached during restore.</b><br><br>"
                            + "The event <b>" + tgtEv.getEventName() + "</b> is now at "
                            + "capacity (max: <b>" + tgtMax + "</b>).<br>"
                            + "<b>" + capacityBlocked + " attendee(s)</b> were skipped because "
                            + "there were not enough slots.</html>",
                            "Capacity Reached", JOptionPane.WARNING_MESSAGE);
                }

                if (!duplicateNames.isEmpty()) {
                    StringBuilder sb = new StringBuilder(
                            "<html><b>Duplicate attendees skipped:</b><br><br>");
                    for (String n : duplicateNames)
                        sb.append("&bull; ").append(n).append("<br>");
                    sb.append("<br>These names already exist in the target event.</html>");
                    JOptionPane.showMessageDialog(dlg, sb.toString(),
                            "Duplicates Skipped", JOptionPane.WARNING_MESSAGE);
                }

                JsonHandler.saveAttendees(tgtAtts, tgtEv.getAttendeesFileName());

                if (tgtEv.getEventName().equals(event.getEventName())) {
                    attendees = tgtAtts;
                    applySearch();
                }

                int added = toRestore.size() - capacityBlocked - duplicateNames.size();
                added = Math.max(0, added);

                dlg.dispose();
                info("<html>Restore complete!<br>"
                        + "<b>" + added + " attendee(s)</b> added to <b>"
                        + tgtEv.getEventName() + "</b>."
                        + (tgtMax > 0
                            ? "<br>Current capacity: <b>" + finalActiveCount + "/" + tgtMax + "</b>."
                            : "")
                        + (capacityBlocked > 0
                            ? "<br><font color='#D97706'>" + capacityBlocked + " skipped (capacity limit).</font>"
                            : "")
                        + (duplicateNames.size() > 0
                            ? "<br><font color='#64748B'>" + duplicateNames.size() + " skipped (duplicate name).</font>"
                            : "")
                        + "</html>");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Restore failed: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRow.add(selAllBtn);
        btnRow.add(cancelDlgBtn);
        btnRow.add(restBtn);

        JPanel south = new JPanel(new BorderLayout());
        south.add(targetBar, BorderLayout.NORTH);
        south.add(btnRow,    BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private String buildBackupSummary(String ts) {
        StringBuilder sb = new StringBuilder("=== EVENT BACKUP ===\n\n");
        sb.append("Event   : ").append(event.getEventName()).append("\n");
        sb.append("Purpose : ").append(event.getEventPurpose()).append("\n");
        sb.append("Created : ").append(event.getDateCreated()).append("\n");
        sb.append("Max     : ").append(event.getMaxAttendees() > 0
                ? event.getMaxAttendees() : "Unlimited").append("\n");
        sb.append("Time    : ").append(ts).append("\n");
        sb.append("Total   : ").append(attendees.size()).append("\n\n--- ATTENDEES ---\n");
        long reg = 0, ci = 0, can = 0;
        for (Attendee a : attendees) {
            sb.append(String.format("#%-4d | %-30s | %-6s | %s\n",
                    a.getTicketNumber(), a.getFullName(), a.getCollegeCourse(), a.getStatus()));
            switch (a.getStatus()) {
                case "Registered" -> reg++;
                case "Checked-In" -> ci++;
                case "Cancelled"  -> can++;
            }
        }
        sb.append("\n--- STATS ---\n")
          .append("Registered : ").append(reg).append("\n")
          .append("Checked-In : ").append(ci).append("\n")
          .append("Cancelled  : ").append(can).append("\n");
        return sb.toString();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  UTILITY — rounded border for card panels
    // ═══════════════════════════════════════════════════════════════════════════
    static class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int   radius;
        RoundBorder(Color c, int r) { color = c; radius = r; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c, Insets ins) {
            ins.set(radius / 4, radius / 4, radius / 4, radius / 4);
            return ins;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═══════════════════════════════════════════════════════════════════════════
    private void goBack() {
        parentFrame.setVisible(true);
        if (parentFrame instanceof HomeFrame) ((HomeFrame) parentFrame).refreshTable();
        dispose();
    }
}