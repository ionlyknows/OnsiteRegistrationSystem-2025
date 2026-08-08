package onsiteeventregistration;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

/**
 * HomeFrame.java
 */
public class HomeFrame extends JFrame {

    // ═══════════════════════════════════════════════════════════════
    //  DESIGN TOKENS
    // ═══════════════════════════════════════════════════════════════
    static final Color C_SIDEBAR      = new Color(0x8B1A4A);
    static final Color C_SIDEBAR_HDR  = new Color(0x6E1238);
    static final Color C_SIDEBAR_ACT  = new Color(0xA31E58);
    static final Color C_SIDEBAR_HOV  = new Color(0x9B1750);
    static final Color C_ACCENT_BAR   = new Color(0xF9A8D4);

    static final Color C_PAGE         = new Color(0xF8FAFC);
    static final Color C_CARD         = Color.WHITE;
    static final Color C_BORDER       = new Color(0xE2E8F0);
    static final Color C_INPUT_BORDER = new Color(0xCBD5E1);
    static final Color C_ROW_DIVIDER  = new Color(0xE5E7EB);

    static final Color C_PRIMARY      = new Color(0x7A0F3D);
    static final Color C_PRIMARY_HOV  = new Color(0x5E0A2E);
    static final Color C_DANGER       = new Color(0xEF4444);
    static final Color C_DANGER_HOV   = new Color(0xDC2626);
    static final Color C_DISABLED     = new Color(0xCBD5E1);

    static final Color C_TEXT         = new Color(0x0F172A);
    static final Color C_TEXT_MUTED   = new Color(0x64748B);
    static final Color C_TEXT_SUBTLE  = new Color(0x94A3B8);

    static final Color C_ROW_HOVER    = new Color(0xF1F5F9);
    static final Color C_ROW_SEL      = new Color(0xE0F2FE);
    static final Color C_ROW_SEL_FG   = new Color(0x0F172A);
    static final Color C_ROW_ALT      = new Color(0xFAFAFB);

    static final Color C_BADGE_BG     = new Color(0xE5E7EB);
    static final Color C_BADGE_FG     = new Color(0x374151);

    static final Color C_FOCUS_BORDER = new Color(0x2563EB);

    static final String FONT = "Segoe UI";

    // ═══════════════════════════════════════════════════════════════
    //  DATA
    // ═══════════════════════════════════════════════════════════════
    private ArrayList<Event> events       = new ArrayList<>();
    private ArrayList<Event> filteredList = new ArrayList<>();

    // ═══════════════════════════════════════════════════════════════
    //  UI COMPONENTS
    // ═══════════════════════════════════════════════════════════════
    private DefaultTableModel tableModel;
    private JTable            eventTable;
    private JButton           btnOpen;
    private JButton           btnEdit;
    private JButton           btnDelete;
    private JTextField        searchField;
    private boolean           placeholderVisible = true;
    private JComboBox<String> sortBox;
    private JLabel            countLabel;
    private ImageIcon         uicLogo;
    private JTextArea         purposeDisplay;


    public HomeFrame() {
        setTitle("Onsite Event Registration System — Event Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        setResizable(true);

        loadLogo();
        events = JsonHandler.loadEvents();
        buildUI();
        applyFilterAndSort();
    }

    // ═══════════════════════════════════════════════════════════════
    //  ASSET LOADING IMAGEICONS
    // ═══════════════════════════════════════════════════════════════
    private void loadLogo() {
        try {
            java.net.URL url = HomeFrame.class.getResource("uiclogo.png");
            if (url == null)
                url = HomeFrame.class.getResource("/onsiteeventregistration/uiclogo.png");
            if (url != null) {
                Image raw = new ImageIcon(url).getImage()
                        .getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                uicLogo = new ImageIcon(raw);
            }
        } catch (Exception ignored) { uicLogo = null; }
    }

    private ImageIcon icon(String file, int w, int h) {
        try {
            java.net.URL url = HomeFrame.class.getResource(file);
            if (url == null) return null;
            return new ImageIcon(
                new ImageIcon(url).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception ignored) { return null; }
    }

    // ═══════════════════════════════════════════════════════════════
    //  ROOT LAYOUT
    // ═══════════════════════════════════════════════════════════════
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMain(),    BorderLayout.CENTER);
        setContentPane(root);
    }

    // ═══════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(C_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, 0));

        // ── Brand header ──────────────────────────────────────────
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));
        brand.setBackground(C_SIDEBAR_HDR);
        brand.setBorder(new EmptyBorder(24, 22, 24, 22));
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        JLabel logoLabel;
        if (uicLogo != null) {
            logoLabel = new JLabel(uicLogo);
        } else {
            logoLabel = new JLabel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(255, 255, 255, 35));
                    g2.fillOval(0, 0, 40, 40);
                    g2.setColor(new Color(255, 255, 255, 90));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawOval(1, 1, 38, 38);
                    g2.setFont(new Font(FONT, Font.BOLD, 11));
                    g2.setColor(Color.WHITE);
                    FontMetrics fm = g2.getFontMetrics();
                    String t = "UIC";
                    g2.drawString(t, (40 - fm.stringWidth(t)) / 2,
                            (40 + fm.getAscent() - fm.getDescent()) / 2);
                    g2.dispose();
                }
            };
            logoLabel.setPreferredSize(new Dimension(40, 40));
            logoLabel.setMinimumSize(new Dimension(40, 40));
            logoLabel.setMaximumSize(new Dimension(40, 40));
        }

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setBackground(C_SIDEBAR_HDR);
        brandText.setBorder(new EmptyBorder(0, 12, 0, 0));

        JLabel brandTitle = new JLabel("Event");
        brandTitle.setFont(new Font(FONT, Font.BOLD, 15));
        brandTitle.setForeground(Color.WHITE);

        JLabel brandSub = new JLabel("Registration System");
        brandSub.setFont(new Font(FONT, Font.PLAIN, 10));
        brandSub.setForeground(new Color(255, 200, 225));

        brandText.add(brandTitle);
        brandText.add(Box.createVerticalStrut(3));
        brandText.add(brandSub);

        brand.add(logoLabel);
        brand.add(brandText);
        brand.add(Box.createHorizontalGlue());
        sidebar.add(brand);

        // ── Nav items ─────────────────────────────────────────────
        sidebar.add(navItem("Event Manager", true,  null,              "Manager.png"));
        sidebar.add(navItem("About Us",      false, this::showAboutUs, "about.png"));

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(sideDivider());
        sidebar.add(navItem("Logout", false, this::doLogout, "logout.png"));
        sidebar.add(Box.createVerticalStrut(24));

        return sidebar;
    }

    private JPanel navItem(String text, boolean active, Runnable onClick, String iconFile) {
        JPanel item = new JPanel(new BorderLayout()) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) {
                        if (!active) { hovered = true;  repaint(); }
                    }
                    @Override public void mouseExited(MouseEvent e) {
                        if (!active) { hovered = false; repaint(); }
                    }
                    @Override public void mouseClicked(MouseEvent e) {
                        if (onClick != null) onClick.run();
                    }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                if (active) {
                    g2.setColor(C_SIDEBAR_ACT);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(C_ACCENT_BAR);
                    g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
                } else if (hovered) {
                    g2.setColor(C_SIDEBAR_HOV);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
                g2.dispose();
            }
        };
        item.setBackground(C_SIDEBAR);
        item.setBorder(new EmptyBorder(14, 24, 14, 18));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.X_AXIS));
        inner.setOpaque(false);

        ImageIcon ic = icon(iconFile, 16, 16);
        if (ic != null) {
            JLabel iconLbl = new JLabel(ic);
            iconLbl.setBorder(new EmptyBorder(0, 0, 0, 10));
            inner.add(iconLbl);
        }

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font(FONT, active ? Font.BOLD : Font.PLAIN, 13));
        lbl.setForeground(active ? Color.WHITE : new Color(255, 210, 230));
        inner.add(lbl);

        item.add(inner, BorderLayout.CENTER);
        return item;
    }

    private JPanel sideDivider() {
        JPanel d = new JPanel();
        d.setBackground(new Color(255, 255, 255, 25));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        d.setPreferredSize(new Dimension(0, 1));
        return d;
    }

    // ═══════════════════════════════════════════════════════════════
    //  MAIN CONTENT
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(C_PAGE);
        main.setBorder(new EmptyBorder(24, 28, 24, 28));
        main.add(buildPageHeader(), BorderLayout.NORTH);
        main.add(buildWorkspace(),  BorderLayout.CENTER);
        return main;
    }

    private JPanel buildPageHeader() {
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(C_PAGE);
        hdr.setBorder(new EmptyBorder(0, 0, 22, 0));

        JLabel title = new JLabel("Event Manager");
        title.setFont(new Font(FONT, Font.BOLD, 28));
        title.setForeground(C_TEXT);

        JLabel sub = new JLabel("Manage, organize, and track your events");
        sub.setFont(new Font(FONT, Font.PLAIN, 13));
        sub.setForeground(C_TEXT_MUTED);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(C_PAGE);
        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(sub);
        hdr.add(left, BorderLayout.WEST);
        return hdr;
    }

    private JPanel buildWorkspace() {
        JPanel ws = new JPanel(new BorderLayout(0, 18));
        ws.setBackground(C_PAGE);
        ws.add(buildToolbar(),      BorderLayout.NORTH);
        ws.add(buildTableCard(),    BorderLayout.CENTER);
        ws.add(buildPurposePanel(), BorderLayout.SOUTH);
        return ws;
    }

    // ═══════════════════════════════════════════════════════════════
    //  PURPOSE PANEL
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildPurposePanel() {
        JPanel shadow = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                for (int i = 4; i >= 1; i--) {
                    int alpha = (int)(2.5 * (5 - i));
                    g2.setColor(new Color(15, 23, 42, alpha));
                    g2.fillRoundRect(i / 2, i + 2,
                            getWidth() - i, getHeight() - i - 2, 16, 16);
                }
                g2.dispose();
            }
        };
        shadow.setOpaque(false);
        shadow.setBorder(new EmptyBorder(0, 0, 6, 6));

        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(C_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(10, 24, 10, 24));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.setBorder(new EmptyBorder(0, 0, 6, 0));

        JLabel sectionLabel = new JLabel("Event Purpose");
        sectionLabel.setFont(new Font(FONT, Font.BOLD, 13));
        sectionLabel.setForeground(C_TEXT);

        JLabel hintLabel = new JLabel("Updates on single-click");
        hintLabel.setFont(new Font(FONT, Font.PLAIN, 11));
        hintLabel.setForeground(C_TEXT_SUBTLE);

        headerRow.add(sectionLabel, BorderLayout.WEST);
        headerRow.add(hintLabel,    BorderLayout.EAST);
        card.add(headerRow, BorderLayout.NORTH);

        purposeDisplay = new JTextArea();
        purposeDisplay.setFont(new Font(FONT, Font.PLAIN, 13));
        purposeDisplay.setForeground(C_TEXT_SUBTLE);
        purposeDisplay.setBackground(C_CARD);
        purposeDisplay.setLineWrap(true);
        purposeDisplay.setWrapStyleWord(true);
        purposeDisplay.setEditable(false);
        purposeDisplay.setFocusable(false);
        purposeDisplay.setBorder(new EmptyBorder(4, 0, 4, 0));
        purposeDisplay.setText("Select an event to see its full purpose here.");

        JScrollPane purposeScroll = new JScrollPane(purposeDisplay);
        purposeScroll.setBorder(BorderFactory.createEmptyBorder());
        purposeScroll.setOpaque(false);
        purposeScroll.getViewport().setOpaque(false);
        purposeScroll.getViewport().setBackground(C_CARD);
        purposeScroll.setPreferredSize(new Dimension(0, 44));
        purposeScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        purposeScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        card.add(purposeScroll, BorderLayout.CENTER);
        shadow.add(card, BorderLayout.CENTER);
        return shadow;
    }

    // ═══════════════════════════════════════════════════════════════
    //  TOOLBAR
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildToolbar() {
        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.X_AXIS));
        bar.setBackground(C_PAGE);

        JButton btnCreate = primaryBtn("+ Create Event");
        btnCreate.addActionListener(e -> openCreateEvent());
        bar.add(btnCreate);

        bar.add(Box.createHorizontalStrut(16));

        btnEdit = secondaryBtn("Edit Event");
        btnEdit.setEnabled(false);
        btnEdit.addActionListener(e -> editSelectedEvent());
        bar.add(btnEdit);

        bar.add(Box.createHorizontalStrut(16));

        btnOpen = secondaryBtn("Open Event");
        btnOpen.setEnabled(false);
        btnOpen.addActionListener(e -> openSelectedEvent());
        bar.add(btnOpen);

        bar.add(Box.createHorizontalStrut(20));

        JSeparator vs = new JSeparator(JSeparator.VERTICAL);
        vs.setMaximumSize(new Dimension(1, 32));
        vs.setForeground(C_BORDER);
        bar.add(vs);

        bar.add(Box.createHorizontalStrut(20));

        btnDelete = dangerBtn("Delete Event");
        btnDelete.setEnabled(false);
        btnDelete.addActionListener(e -> deleteSelectedEvent());
        bar.add(btnDelete);

        bar.add(Box.createHorizontalGlue());
        return bar;
    }

    // ── Button factories ──────────────────────────────────────────

    private JButton primaryBtn(String text) {
        return makeFilledBtn(text, C_PRIMARY, C_PRIMARY_HOV, Color.WHITE);
    }

    private JButton secondaryBtn(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg;
                if (!isEnabled())                bg = new Color(0xF1F5F9);
                else if (getModel().isPressed())  bg = new Color(0xE2E8F0);
                else if (getModel().isRollover()) bg = C_ROW_HOVER;
                else                              bg = Color.WHITE;
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(isEnabled() ? C_INPUT_BORDER : C_DISABLED);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f,
                        getWidth() - 1.2f, getHeight() - 1.2f, 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font(FONT, Font.PLAIN, 13));
        btn.setForeground(C_TEXT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 40));
        btn.addPropertyChangeListener("enabled", evt ->
            btn.setForeground((Boolean) evt.getNewValue() ? C_TEXT : C_TEXT_SUBTLE));
        return btn;
    }

    private JButton dangerBtn(String text) {
        return makeFilledBtn(text, C_DANGER, C_DANGER_HOV, Color.WHITE);
    }

    private JButton makeFilledBtn(String text, Color normalBg, Color hovBg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill;
                if (!isEnabled())                fill = C_DISABLED;
                else if (getModel().isPressed())  fill = hovBg;
                else if (getModel().isRollover()) fill = hovBg;
                else                              fill = normalBg;
                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font(FONT, Font.BOLD, 13));
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 40));
        return btn;
    }

    // ═══════════════════════════════════════════════════════════════
    //  TABLE CARD
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildTableCard() {
        JPanel shadow = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                for (int i = 6; i >= 1; i--) {
                    int alpha = (int)(2.5 * (7 - i));
                    g2.setColor(new Color(15, 23, 42, alpha));
                    g2.fillRoundRect(i / 2, i + 2,
                            getWidth() - i, getHeight() - i - 2, 16, 16);
                }
                g2.dispose();
            }
        };
        shadow.setOpaque(false);
        shadow.setBorder(new EmptyBorder(0, 0, 8, 6));

        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(C_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.add(buildCardHeader(), BorderLayout.NORTH);
        card.add(buildTable(),      BorderLayout.CENTER);
        card.add(buildCardFooter(), BorderLayout.SOUTH);

        shadow.add(card, BorderLayout.CENTER);
        return shadow;
    }

    // ═══════════════════════════════════════════════════════════════
    //  CARD HEADER — search bar
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildCardHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(20, 24, 16, 24));

        countLabel = new JLabel("All Events (0)");
        countLabel.setFont(new Font(FONT, Font.BOLD, 15));
        countLabel.setForeground(C_TEXT);
        header.add(countLabel, BorderLayout.WEST);

        // ── Right-side controls ───────────────────────────────────
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.X_AXIS));
        controls.setOpaque(false);

        JLabel sortLbl = new JLabel("Sort by");
        sortLbl.setFont(new Font(FONT, Font.PLAIN, 12));
        sortLbl.setForeground(C_TEXT_MUTED);
        controls.add(sortLbl);
        controls.add(Box.createHorizontalStrut(8));

        sortBox = new JComboBox<>(new String[]{
            "Date Created", "Name A → Z", "Most Registered"
        });
        sortBox.setFont(new Font(FONT, Font.PLAIN, 12));
        sortBox.setPreferredSize(new Dimension(170, 36));
        sortBox.setMaximumSize(new Dimension(170, 36));
        sortBox.setBorder(new LineBorder(C_INPUT_BORDER, 1, true));
        sortBox.setBackground(Color.WHITE);
        sortBox.addActionListener(e -> applyFilterAndSort());
        controls.add(sortBox);

        controls.add(Box.createHorizontalStrut(16));

        // ── Search column ─────────────────────────────────────────
        JPanel searchColumn = new JPanel();
        searchColumn.setLayout(new BoxLayout(searchColumn, BoxLayout.Y_AXIS));
        searchColumn.setOpaque(false);

        JLabel searchLabel = new JLabel("Search Events");
        searchLabel.setFont(new Font(FONT, Font.PLAIN, 11));
        searchLabel.setForeground(C_TEXT_MUTED);
        searchLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchColumn.add(searchLabel);
        searchColumn.add(Box.createVerticalStrut(4));

        // Search field with fixed placeholder + focus ring
        searchField = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (placeholderVisible && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
                    g2.setColor(C_TEXT_SUBTLE);
                    g2.setFont(new Font(FONT, Font.PLAIN, 13));
                    Insets ins = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                    g2.drawString("Search events…", ins.left + 4, y);
                    g2.dispose();
                }
            }

            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                if (isFocusOwner()) {
                    g2.setColor(C_FOCUS_BORDER);
                    g2.setStroke(new BasicStroke(1.8f));
                } else {
                    g2.setColor(C_INPUT_BORDER);
                    g2.setStroke(new BasicStroke(1.2f));
                }
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };

        searchField.setFont(new Font(FONT, Font.PLAIN, 13));
        searchField.setForeground(C_TEXT);
        searchField.setCaretColor(C_TEXT);
        searchField.setBackground(Color.WHITE);
        searchField.setOpaque(true);
        searchField.setBorder(new EmptyBorder(8, 12, 8, 12));
        searchField.setPreferredSize(new Dimension(240, 36));
        searchField.setMaximumSize(new Dimension(240, 36));
        searchField.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchLabel.setLabelFor(searchField);   // accessibility association

        searchField.addFocusListener(new FocusListener() {
            @Override public void focusGained(FocusEvent e) {
                placeholderVisible = false;
                searchField.repaint();
            }
            @Override public void focusLost(FocusEvent e) {
                placeholderVisible = searchField.getText().isEmpty();
                searchField.repaint();
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { applyFilterAndSort(); }
            @Override public void removeUpdate(DocumentEvent e)  { applyFilterAndSort(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilterAndSort(); }
        });

        searchColumn.add(searchField);
        controls.add(searchColumn);
        header.add(controls, BorderLayout.EAST);
        return header;
    }

    // ═══════════════════════════════════════════════════════════════
    //  TABLE
    // ═══════════════════════════════════════════════════════════════
    private JScrollPane buildTable() {
        String[] cols = {"Event Name", "Purpose", "Date Created", "Registered", "Max"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        eventTable = new JTable(tableModel);
        eventTable.setFont(new Font(FONT, Font.PLAIN, 13));
        eventTable.setRowHeight(56);
        eventTable.setShowGrid(false);
        eventTable.setIntercellSpacing(new Dimension(0, 0));
        eventTable.setSelectionBackground(C_ROW_SEL);
        eventTable.setSelectionForeground(C_ROW_SEL_FG);
        eventTable.setBackground(C_CARD);
        eventTable.setFillsViewportHeight(true);
        eventTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader th = eventTable.getTableHeader();
        th.setFont(new Font(FONT, Font.BOLD, 11));
        th.setBackground(new Color(0xF8FAFC));
        th.setForeground(C_TEXT_MUTED);
        th.setBorder(new MatteBorder(0, 0, 1, 0, C_BORDER));
        th.setReorderingAllowed(false);
        th.setPreferredSize(new Dimension(0, 44));
        ((DefaultTableCellRenderer) th.getDefaultRenderer())
                .setBorder(new EmptyBorder(0, 16, 0, 8));

        eventTable.getColumnModel().getColumn(0).setPreferredWidth(240);
        eventTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        eventTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        eventTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        eventTable.getColumnModel().getColumn(4).setPreferredWidth(80);

        eventTable.setDefaultRenderer(Object.class, new HoverRowRenderer(eventTable));
        eventTable.getColumnModel().getColumn(0).setCellRenderer(new BoldNameRenderer(eventTable));
        eventTable.getColumnModel().getColumn(1).setCellRenderer(new BadgeRenderer(eventTable));
        eventTable.getColumnModel().getColumn(3).setCellRenderer(new NumericRenderer(eventTable, true));
        eventTable.getColumnModel().getColumn(4).setCellRenderer(new NumericRenderer(eventTable, false));

        eventTable.setRowSorter(new TableRowSorter<>(tableModel));

        eventTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            updateToolbarState();
            int viewRow = eventTable.getSelectedRow();
            if (viewRow < 0) {
                purposeDisplay.setForeground(C_TEXT_SUBTLE);
                purposeDisplay.setText("Select an event to see its full purpose here.");
            } else {
                int modelRow = eventTable.convertRowIndexToModel(viewRow);
                Object val = tableModel.getValueAt(modelRow, 1);
                String fullPurpose = (val != null) ? val.toString().trim() : "";
                purposeDisplay.setForeground(C_TEXT);
                purposeDisplay.setText(fullPurpose.isEmpty() ? "(No purpose recorded)" : fullPurpose);
                purposeDisplay.setCaretPosition(0);
            }
        });

        eventTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openSelectedEvent();
            }
        });

        eventTable.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int row = eventTable.rowAtPoint(e.getPoint());
                HoverRowRenderer.hoveredRow = row;
                eventTable.repaint();
            }
        });
        eventTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) {
                HoverRowRenderer.hoveredRow = -1;
                eventTable.repaint();
            }
        });

        JScrollPane scroll = new JScrollPane(eventTable);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(C_CARD);
        scroll.setBorder(new MatteBorder(1, 0, 0, 0, C_BORDER));
        return scroll;
    }

    private JPanel buildCardFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        footer.setBackground(new Color(0xF8FAFC));
        footer.setBorder(new MatteBorder(1, 0, 0, 0, C_BORDER));
        JLabel hint = new JLabel(
            "   Double-click a row to open  ·  Select a row to enable Edit / Delete");
        hint.setFont(new Font(FONT, Font.PLAIN, 11));
        hint.setForeground(C_TEXT_SUBTLE);
        footer.add(hint);
        return footer;
    }

    // ═══════════════════════════════════════════════════════════════
    //  CELL RENDERERS
    // ═══════════════════════════════════════════════════════════════

    static class HoverRowRenderer extends DefaultTableCellRenderer {
        static int hoveredRow = -1;
        final JTable table;

        HoverRowRenderer(JTable t) { this.table = t; }

        @Override public Component getTableCellRendererComponent(
                JTable t, Object val, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, val, sel, foc, row, col);
            setFont(new Font(FONT, Font.PLAIN, 13));
            setForeground(C_TEXT);
            Border divider = new MatteBorder(0, 0, 1, 0, C_ROW_DIVIDER);
            Border padding  = new EmptyBorder(0, 16, 0, 8);
            setBorder(new CompoundBorder(divider, padding));
            if (sel)                    setBackground(C_ROW_SEL);
            else if (row == hoveredRow) setBackground(C_ROW_HOVER);
            else                        setBackground(row % 2 == 0 ? Color.WHITE : C_ROW_ALT);
            return this;
        }
    }

    static class BoldNameRenderer extends HoverRowRenderer {
        BoldNameRenderer(JTable t) { super(t); }

        @Override public Component getTableCellRendererComponent(
                JTable t, Object val, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, val, sel, foc, row, col);
            setFont(new Font(FONT, Font.BOLD, 13));
            return this;
        }
    }

    static class BadgeRenderer implements TableCellRenderer {
        private static final int MAX_BADGE_WIDTH = 160;
        final JTable table;

        BadgeRenderer(JTable t) { this.table = t; }

        @Override public Component getTableCellRendererComponent(
                JTable t, Object val, boolean sel, boolean foc, int row, int col) {
            final String rawText = val != null ? val.toString() : "";

            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
                @Override protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.setColor(C_ROW_DIVIDER);
                    g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                }
            };
            cell.setOpaque(true);
            Color rowBg;
            if (sel)                                      rowBg = C_ROW_SEL;
            else if (row == HoverRowRenderer.hoveredRow)  rowBg = C_ROW_HOVER;
            else                                          rowBg = row % 2 == 0 ? Color.WHITE : C_ROW_ALT;
            cell.setBackground(rowBg);
            cell.setBorder(new EmptyBorder(0, 12, 0, 8));

            if (rawText.isEmpty()) return cell;

            JLabel measure = new JLabel(rawText);
            measure.setFont(new Font(FONT, Font.PLAIN, 11));
            FontMetrics fm = measure.getFontMetrics(measure.getFont());
            String display = rawText;
            int available = MAX_BADGE_WIDTH - 20;
            if (fm.stringWidth(display) > available) {
                while (display.length() > 1
                        && fm.stringWidth(display + "…") > available) {
                    display = display.substring(0, display.length() - 1);
                }
                display = display + "…";
            }
            final String displayText = display;

            JLabel pill = new JLabel(displayText) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    Color pillBg = sel ? new Color(0xBFDBFE) : C_BADGE_BG;
                    g2.setColor(pillBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                            getHeight(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setFont(new Font(FONT, Font.PLAIN, 11));
            pill.setForeground(C_BADGE_FG);
            pill.setBorder(new EmptyBorder(4, 10, 4, 10));
            pill.setOpaque(false);

            Dimension ps = pill.getPreferredSize();
            if (ps.width > MAX_BADGE_WIDTH)
                pill.setPreferredSize(new Dimension(MAX_BADGE_WIDTH, ps.height));

            cell.add(pill);
            return cell;
        }
    }

    static class NumericRenderer extends HoverRowRenderer {
        final boolean primary;

        NumericRenderer(JTable t, boolean primary) {
            super(t);
            this.primary = primary;
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override public Component getTableCellRendererComponent(
                JTable t, Object val, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, val, sel, foc, row, col);
            setFont(new Font(FONT, primary ? Font.BOLD : Font.PLAIN, 13));
            if (!sel) setForeground(primary ? C_TEXT : C_TEXT_MUTED);
            Border divider = new MatteBorder(0, 0, 1, 0, C_ROW_DIVIDER);
            Border padding  = new EmptyBorder(0, 8, 0, 8);
            setBorder(new CompoundBorder(divider, padding));
            return this;
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  FILTER + SORT
    // ═══════════════════════════════════════════════════════════════
    public void applyFilterAndSort() {
        String q = (searchField != null && !searchField.getText().isEmpty())
                   ? searchField.getText().trim().toLowerCase()
                   : "";
        int s = sortBox != null ? sortBox.getSelectedIndex() : 0;

        filteredList.clear();

        for (Event ev : events) {
            if (q.isEmpty()) {
                filteredList.add(ev);
            } else {
                int    regCount = JsonHandler.loadAttendees(ev.getAttendeesFileName()).size();
                String maxStr   = ev.getMaxAttendees() > 0
                        ? String.valueOf(ev.getMaxAttendees())
                        : "unlimited";

                String composite = String.join(" ",
                    ev.getEventName()   .toLowerCase(),
                    ev.getEventPurpose().toLowerCase(),
                    ev.getDateCreated() .toLowerCase(),
                    String.valueOf(regCount),
                    maxStr.toLowerCase()
                );
                if (composite.contains(q)) filteredList.add(ev);
            }
        }

        switch (s) {
            case 1 -> filteredList.sort(
                    Comparator.comparing(e -> e.getEventName().toLowerCase()));
            case 2 -> filteredList.sort((a, b) -> {
                int ra = JsonHandler.loadAttendees(a.getAttendeesFileName()).size();
                int rb = JsonHandler.loadAttendees(b.getAttendeesFileName()).size();
                return Integer.compare(rb, ra);
            });
            default -> filteredList.sort(
                    (a, b) -> b.getDateCreated().compareTo(a.getDateCreated()));
        }

        tableModel.setRowCount(0);
        for (Event ev : filteredList) {
            int    reg    = JsonHandler.loadAttendees(ev.getAttendeesFileName()).size();
            String maxStr = ev.getMaxAttendees() > 0
                    ? String.valueOf(ev.getMaxAttendees()) : "Unlimited";
            tableModel.addRow(new Object[]{
                ev.getEventName(), ev.getEventPurpose(),
                ev.getDateCreated(), reg, maxStr
            });
        }

        if (countLabel != null)
            countLabel.setText("All Events (" + filteredList.size() + ")");
        updateToolbarState();
    }

    public void refreshTable() { applyFilterAndSort(); }

    private void updateToolbarState() {
        boolean has = eventTable != null && eventTable.getSelectedRow() >= 0;
        if (btnOpen   != null) { btnOpen.setEnabled(has);   btnOpen.repaint(); }
        if (btnEdit   != null) { btnEdit.setEnabled(has);   btnEdit.repaint(); }
        if (btnDelete != null) { btnDelete.setEnabled(has); btnDelete.repaint(); }
    }

    // ═══════════════════════════════════════════════════════════════
    //  CRUD ACTIONS
    // ═══════════════════════════════════════════════════════════════
    private void openCreateEvent() {
        CreateEventDialog dlg = new CreateEventDialog(this, events);
        dlg.setVisible(true);
        Event created = dlg.getCreatedEvent();
        if (created != null) {
            events.add(created);
            JsonHandler.saveEvents(events);
            JsonHandler.createAttendeeFile(created.getAttendeesFileName());
            applyFilterAndSort();
        }
    }

    private void openSelectedEvent() {
        int row = eventTable.getSelectedRow();
        if (row < 0) { noSelectionMsg("open"); return; }
        int model = eventTable.convertRowIndexToModel(row);
        if (model >= filteredList.size()) return;
        setVisible(false);
        new EventDashboardFrame(filteredList.get(model), this).setVisible(true);
    }

    private void editSelectedEvent() {
        int row = eventTable.getSelectedRow();
        if (row < 0) { noSelectionMsg("edit"); return; }
        int model = eventTable.convertRowIndexToModel(row);
        if (model >= filteredList.size()) return;
        EditEventDialog dlg = new EditEventDialog(this, filteredList.get(model), events);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            JsonHandler.saveEvents(events);
            applyFilterAndSort();
        }
    }

    private void deleteSelectedEvent() {
        int row = eventTable.getSelectedRow();
        if (row < 0) { noSelectionMsg("delete"); return; }
        int model = eventTable.convertRowIndexToModel(row);
        if (model >= filteredList.size()) return;
        Event ev = filteredList.get(model);
        int choice = JOptionPane.showConfirmDialog(this,
                "<html>Delete event <b>\"" + ev.getEventName() + "\"</b>?<br>"
                + "All attendee data will be permanently removed.</html>",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            JsonHandler.deleteAttendeeFile(ev.getAttendeesFileName());
            events.remove(ev);
            JsonHandler.saveEvents(events);
            applyFilterAndSort();
        }
    }

    private void noSelectionMsg(String action) {
        JOptionPane.showMessageDialog(this,
                "Please select an event from the table before clicking " + action + ".",
                "No Event Selected", JOptionPane.INFORMATION_MESSAGE);
    }

    private void doLogout() {
        int ok = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }

    private void showAboutUs() {
        JOptionPane.showMessageDialog(this,
                "<html><div style='font-family:Segoe UI;width:300px'>"
                + "<b style='font-size:14px'>Onsite Event Registration System</b><br><br>"
                + "Finals Project By: Laspiñas, De Mira, Galagar<br>"
                + "Section: BSCS-1A<br>"
                + "UIC — College of Computer Studies<br><br>"
                + "A lightweight offline desktop application for managing<br>"
                + "event registrations and attendee data.<br><br>"
                + "<i>Built with Java Swing &amp; JSON Simple</i>"
                + "</div></html>",
                "About Us", JOptionPane.INFORMATION_MESSAGE);
    }
}


// ═══════════════════════════════════════════════════════════════════════════════
//  CREATE EVENT DIALOG
// ═══════════════════════════════════════════════════════════════════════════════
class CreateEventDialog extends JDialog {

    private static final Color ACCENT = new Color(0x7A0F3D);
    private static final Color BORDER = new Color(0xCBD5E1);
    private static final Color C_BG   = new Color(0xF8FAFC);
    private static final String FONT  = "Segoe UI";

    private final ArrayList<Event> existingEvents;
    private JTextField nameField;
    private JTextArea  purposeArea;
    private JTextField maxField;
    private Event      createdEvent;

    CreateEventDialog(JFrame parent, ArrayList<Event> existingEvents) {
        super(parent, "Create New Event", true);
        this.existingEvents = existingEvents;
        setSize(520, 450);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel hdr = new JPanel();
        hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBackground(ACCENT);
        hdr.setBorder(new EmptyBorder(22, 28, 22, 28));
        JLabel title = new JLabel("Create New Event");
        title.setFont(new Font(FONT, Font.BOLD, 17));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Fill in the details for your new event");
        sub.setFont(new Font(FONT, Font.PLAIN, 11));
        sub.setForeground(new Color(255, 200, 225));
        hdr.add(title);
        hdr.add(Box.createVerticalStrut(4));
        hdr.add(sub);
        root.add(hdr, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(24, 28, 12, 28));

        form.add(fLabel("Event Name *"));
        form.add(Box.createVerticalStrut(6));
        nameField = fField("");
        form.add(nameField);
        form.add(Box.createVerticalStrut(20));

        form.add(fLabel("Purpose / Description"));
        form.add(Box.createVerticalStrut(6));
        purposeArea = new JTextArea(3, 30);
        purposeArea.setFont(new Font(FONT, Font.PLAIN, 13));
        purposeArea.setLineWrap(true);
        purposeArea.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(purposeArea);
        sp.setBorder(new LineBorder(BORDER, 1, true));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        form.add(sp);
        form.add(Box.createVerticalStrut(20));

        form.add(fLabel("Maximum Attendees  (0 = Unlimited)"));
        form.add(Box.createVerticalStrut(6));
        maxField = fField("0");
        form.add(maxField);
        form.add(Box.createVerticalStrut(6));
        JLabel hint = new JLabel("Enter 0 to allow unlimited registrations");
        hint.setFont(new Font(FONT, Font.ITALIC, 10));
        hint.setForeground(new Color(0x94A3B8));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(hint);

        root.add(form, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 14));
        btnRow.setBackground(C_BG);
        btnRow.setBorder(new MatteBorder(1, 0, 0, 0, BORDER));
        JButton cancel = plainBtn("Cancel");
        cancel.addActionListener(e -> dispose());
        JButton create = accentBtn("Create Event", ACCENT);
        create.addActionListener(e -> doCreate());
        btnRow.add(cancel);
        btnRow.add(create);
        root.add(btnRow, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(create);
        setContentPane(root);
    }

    private JLabel fLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font(FONT, Font.PLAIN, 12));
        l.setForeground(new Color(0x475569));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField fField(String val) {
        JTextField tf = new JTextField(val);
        tf.setFont(new Font(FONT, Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(8, 12, 8, 12)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    private JButton plainBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg;
                if (getModel().isPressed())       bg = new Color(0xE2E8F0);
                else if (getModel().isRollover())  bg = new Color(0xF1F5F9);
                else                              bg = Color.WHITE;
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(new Color(0xCBD5E1));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f,
                        getWidth() - 1.2f, getHeight() - 1.2f, 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font(FONT, Font.PLAIN, 13));
        b.setForeground(new Color(0x374151));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton accentBtn(String text, Color bg) {
        Color hov = bg.darker();
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() || getModel().isRollover() ? hov : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font(FONT, Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void doCreate() {
        String name    = nameField.getText().trim();
        String purpose = purposeArea.getText().trim();
        String maxStr  = maxField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Event Name is required.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus(); return;
        }
        for (Event e : existingEvents) {
            if (e.getEventName().trim().equalsIgnoreCase(name)) {
                JOptionPane.showMessageDialog(this,
                        "<html>An event named <b>\"" + name + "\"</b> already exists.<br>"
                        + "Please use a different name.</html>",
                        "Duplicate Name", JOptionPane.WARNING_MESSAGE);
                nameField.requestFocus(); return;
            }
        }
        int max = 0;
        try {
            max = Integer.parseInt(maxStr);
            if (max < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Maximum Attendees must be a non-negative number (0 = Unlimited).",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            maxField.requestFocus(); return;
        }
        createdEvent = new Event(name, purpose,
                java.time.LocalDate.now().toString(), max);
        dispose();
    }

    public Event getCreatedEvent() { return createdEvent; }
}


// ═══════════════════════════════════════════════════════════════════════════════
//  EDIT EVENT DIALOG
// ═══════════════════════════════════════════════════════════════════════════════
class EditEventDialog extends JDialog {

    private static final Color EDIT_COLOR = new Color(0xD97706);
    private static final Color BORDER     = new Color(0xCBD5E1);
    private static final Color C_BG       = new Color(0xF8FAFC);
    private static final String FONT      = "Segoe UI";

    private final Event            event;
    private final ArrayList<Event> allEvents;
    private boolean saved = false;

    private JTextField nameField;
    private JTextArea  purposeArea;
    private JTextField dateField;
    private JTextField maxField;

    EditEventDialog(JFrame parent, Event event, ArrayList<Event> allEvents) {
        super(parent, "Edit Event", true);
        this.event     = event;
        this.allEvents = allEvents;
        setSize(520, 510);
        setLocationRelativeTo(parent);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel hdr = new JPanel();
        hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBackground(EDIT_COLOR);
        hdr.setBorder(new EmptyBorder(22, 28, 22, 28));
        JLabel title = new JLabel("Edit Event");
        title.setFont(new Font(FONT, Font.BOLD, 17));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Modifying: " + event.getEventName());
        sub.setFont(new Font(FONT, Font.PLAIN, 11));
        sub.setForeground(new Color(255, 240, 200));
        hdr.add(title);
        hdr.add(Box.createVerticalStrut(4));
        hdr.add(sub);
        root.add(hdr, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(24, 28, 12, 28));

        form.add(fLabel("Event Name *"));
        form.add(Box.createVerticalStrut(6));
        nameField = fField(event.getEventName());
        form.add(nameField);
        form.add(Box.createVerticalStrut(20));

        form.add(fLabel("Purpose / Description"));
        form.add(Box.createVerticalStrut(6));
        purposeArea = new JTextArea(event.getEventPurpose(), 3, 30);
        purposeArea.setFont(new Font(FONT, Font.PLAIN, 13));
        purposeArea.setLineWrap(true);
        purposeArea.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(purposeArea);
        sp.setBorder(new LineBorder(BORDER, 1, true));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        form.add(sp);
        form.add(Box.createVerticalStrut(20));

        form.add(fLabel("Date Created  (YYYY-MM-DD) *"));
        form.add(Box.createVerticalStrut(6));
        dateField = fField(event.getDateCreated());
        form.add(dateField);
        form.add(Box.createVerticalStrut(20));

        form.add(fLabel("Maximum Attendees  (0 = Unlimited)"));
        form.add(Box.createVerticalStrut(6));
        maxField = fField(String.valueOf(event.getMaxAttendees()));
        form.add(maxField);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(Color.WHITE);
        root.add(formScroll, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 14));
        btnRow.setBackground(C_BG);
        btnRow.setBorder(new MatteBorder(1, 0, 0, 0, BORDER));
        JButton cancel = plainBtn("Cancel");
        cancel.addActionListener(e -> dispose());
        JButton save = accentBtn("Save Changes", EDIT_COLOR);
        save.addActionListener(e -> doSave());
        btnRow.add(cancel);
        btnRow.add(save);
        root.add(btnRow, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
        setContentPane(root);
    }

    private JLabel fLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font(FONT, Font.PLAIN, 12));
        l.setForeground(new Color(0x475569));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField fField(String val) {
        JTextField tf = new JTextField(val);
        tf.setFont(new Font(FONT, Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(8, 12, 8, 12)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    private JButton plainBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg;
                if (getModel().isPressed())       bg = new Color(0xE2E8F0);
                else if (getModel().isRollover())  bg = new Color(0xF1F5F9);
                else                              bg = Color.WHITE;
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(new Color(0xCBD5E1));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f,
                        getWidth() - 1.2f, getHeight() - 1.2f, 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font(FONT, Font.PLAIN, 13));
        b.setForeground(new Color(0x374151));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton accentBtn(String text, Color bg) {
        Color hov = bg.darker();
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() || getModel().isRollover() ? hov : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font(FONT, Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void doSave() {
        String name    = nameField.getText().trim();
        String purpose = purposeArea.getText().trim();
        String date    = dateField.getText().trim();
        String maxStr  = maxField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Event Name is required.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus(); return;
        }
        for (Event e : allEvents) {
            if (e != event && e.getEventName().trim().equalsIgnoreCase(name)) {
                JOptionPane.showMessageDialog(this,
                        "<html>An event named <b>\"" + name + "\"</b> already exists.</html>",
                        "Duplicate Name", JOptionPane.WARNING_MESSAGE);
                nameField.requestFocus(); return;
            }
        }
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this,
                    "Date must be in YYYY-MM-DD format  (e.g. 2026-03-19).",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            dateField.requestFocus(); return;
        }
        int max = 0;
        try {
            max = Integer.parseInt(maxStr);
            if (max < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Maximum Attendees must be a non-negative number.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            maxField.requestFocus(); return;
        }

        event.setEventName(name);
        event.setEventPurpose(purpose);
        event.setDateCreated(date);
        event.setMaxAttendees(max);
        saved = true;
        JOptionPane.showMessageDialog(this, "Event updated successfully.",
                "Saved", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    public boolean isSaved() { return saved; }
}