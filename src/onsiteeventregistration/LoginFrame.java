package onsiteeventregistration;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;


//Login Frame
public class LoginFrame extends JFrame {

    // ── Credentials (unchanged) ────────────────────────────────────────────
    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "admin123";

    // ── Design Tokens ─────────────────────────────────────────────────────
    // Primary palette — deep navy-blue accent
    static final Color PRIMARY        = new Color(59,  89, 182);
    static final Color PRIMARY_DARK   = new Color(40,  60, 140);
    static final Color PRIMARY_HOVER  = new Color(70, 100, 200);
    static final Color PRIMARY_GLOW   = new Color(59,  89, 182, 40);

    // Text
    static final Color TEXT_DARK      = new Color(15,  20,  40);
    static final Color TEXT_BODY      = new Color(50,  58,  80);
    static final Color TEXT_MUTED     = new Color(110, 118, 140);
    static final Color TEXT_LABEL     = new Color(75,  83, 105);

    // Fields
    static final Color FIELD_BG       = new Color(248, 249, 252);
    static final Color FIELD_BORDER   = new Color(210, 215, 228);
    static final Color FIELD_FOCUS    = new Color(59,  89, 182);
    static final Color FIELD_HOVER    = new Color(180, 190, 215);
    static final Color ICON_INACTIVE  = new Color(175, 182, 200);
    static final Color ICON_ACTIVE    = new Color(59,  89, 182);

    // Surface
    static final Color CARD_BG        = Color.WHITE;
    static final Color ERROR_RED      = new Color(210,  45,  55);
    static final Color ERROR_BG       = new Color(255, 242, 243);

    // ── Fonts ──────────────────────────────────────────────────────────────
    static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD,   20);
    static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.PLAIN,  11);
    static final Font FONT_LABEL      = new Font("Segoe UI", Font.BOLD,   11);
    static final Font FONT_INPUT      = new Font("Segoe UI", Font.PLAIN,  16);
    static final Font FONT_BTN_PRI    = new Font("Segoe UI", Font.BOLD,   14);
    static final Font FONT_BTN_SEC    = new Font("Segoe UI", Font.PLAIN,  13);
    static final Font FONT_CHECKBOX   = new Font("Segoe UI", Font.PLAIN,  11);
    static final Font FONT_ERROR      = new Font("Segoe UI", Font.PLAIN,  11);

    // ── Components (unchanged names) ───────────────────────────────────────
    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JLabel         errorLabel;
    private JButton        loginButton;
    private JButton        clearButton;
    private JCheckBox      showPasswordBox;

    // ── Assets ────────────────────────────────────────────────────────────
    private BufferedImage bgImage;
    private ImageIcon     logoIcon;

    // ── Focus-state tracking (drives icon color + border repaint) ─────────
    private boolean usernameFocused = false;
    private boolean passwordFocused = false;
    private JPanel  usernameWrap, passwordWrap;
    private JLabel  userIconLabel, passIconLabel;

    // ─────────────────────────────────────────────────────────────────────
    public LoginFrame() {
        setTitle("Onsite Event Registration System — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 720);
        setLocationRelativeTo(null);
        setResizable(true);
        loadAssets();
        buildMenuBar();
        buildUI();
    }

    // ── Load assets 
    private void loadAssets() {
        try {
            java.net.URL url = LoginFrame.class.getResource("uicbgk.jpg");
            if (url == null) url = LoginFrame.class.getResource("UICbg.jpg");
            if (url != null) bgImage = ImageIO.read(url);
        } catch (Exception ignored) { bgImage = null; }

        try {
            java.net.URL url = LoginFrame.class.getResource("uiclogo.png");
            if (url == null) url = LoginFrame.class.getResource("/onsiteeventregistration/uiclogo.png");
            if (url != null) logoIcon = new ImageIcon(url);
            else             logoIcon = new ImageIcon("uiclogo.png");
            Image scaled = logoIcon.getImage().getScaledInstance(72, 72, Image.SCALE_SMOOTH);
            logoIcon = new ImageIcon(scaled);
        } catch (Exception ignored) { logoIcon = null; }
    }

    // ── Menu bar 
    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setMnemonic(KeyEvent.VK_X);
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.ALT_DOWN_MASK));
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Onsite Event Registration System\nUniversity of the Immaculate Conception\n\nCredentials:  admin / admin123",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    // ── Root background panel ──────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                if (bgImage != null) {
                    g2.drawImage(bgImage, 0, 0, getWidth(), getHeight(), null);
                    // Richer overlay: vignette-style gradient darkening
                    g2.setColor(new Color(0, 0, 0, 100));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    // Bottom-heavy gradient for depth
                    GradientPaint vignette = new GradientPaint(
                            0, 0, new Color(0,0,0,0),
                            0, getHeight(), new Color(0,0,0,80));
                    g2.setPaint(vignette);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    GradientPaint gp = new GradientPaint(
                            0, 0, new Color(35, 55, 120),
                            getWidth(), getHeight(), new Color(15, 25, 60));
                    g2.setPaint(gp);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
                g2.dispose();
            }
        };
        root.setOpaque(true);
        root.add(buildCardWrapper(), new GridBagConstraints());
        setContentPane(root);
    }

    // ── Card with improved multi-layer shadow ──────────────────────────────
    private JPanel buildCardWrapper() {
        // Shadow insets: extra bottom-right weight mimics natural light source
        final int SH = 20; // shadow spread
        JPanel wrapper = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                // Layer 1: wide ambient shadow (soft, reduced opacity)
                for (int i = SH; i >= 1; i--) {
                    float alpha = 2.0f * (SH - i + 1) / SH;
                    g2.setColor(new Color(10, 20, 60, (int) Math.min(alpha * 2, 8)));
                    g2.fillRoundRect(i, i + 2,
                            getWidth() - i * 2,
                            getHeight() - i * 2, 28, 28);
                }
                // Layer 2: subtle key shadow (slightly offset down-right)
                g2.setColor(new Color(10, 20, 60, 16));
                g2.fillRoundRect(6, 10, getWidth() - 10, getHeight() - 10, 26, 26);
                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(SH, SH, SH + 8, SH + 6));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        wrapper.add(buildCard(), gbc);
        return wrapper;
    }

    // ── Main card panel ────────────────────────────────────────────────────
    private JPanel buildCard() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                // White fill
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                // Subtle inner border (glass edge feel)
                g2.setColor(new Color(220, 225, 240, 160));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(460, 612));
        // More generous, vertically-balanced padding
        card.setBorder(new EmptyBorder(40, 52, 40, 52));

        // ── NORTH: Logo + Title + Subtitle ───────────────────────
        card.add(buildCardHeader(), BorderLayout.NORTH);

        // ── CENTER: Form ─────────────────────────────────────────
        card.add(buildForm(), BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);
        return card;
    }

    // ── Header: logo + title + subtitle ───────────────────────────────────
    private JPanel buildCardHeader() {
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        // Logo
        JLabel logoLabel;
        if (logoIcon != null) {
            logoLabel = new JLabel(logoIcon);
        } else {
            logoLabel = buildFallbackLogo();
        }
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(logoLabel);
        top.add(Box.createVerticalStrut(18));

        // Title — bigger, bolder, more prominent
        JLabel title = new JLabel(
                "<html><div style='text-align:center;line-height:1.35'>Onsite Event Registration<br>System</div></html>");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        top.add(title);
        top.add(Box.createVerticalStrut(6));

        // Subtitle — clearly subordinate
        JLabel sub = new JLabel("University of the Immaculate Conception");
        sub.setFont(FONT_SUBTITLE);
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(sub);

        // Thin divider below header
        top.add(Box.createVerticalStrut(24));
        top.add(buildDivider());
        top.add(Box.createVerticalStrut(4));

        return top;
    }

    private JPanel buildDivider() {
        JPanel div = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(210,215,230,0),
                        getWidth()/2f, 0, new Color(210,215,230,200));
                GradientPaint gp2 = new GradientPaint(
                        getWidth()/2f, 0, new Color(210,215,230,200),
                        getWidth(), 0, new Color(210,215,230,0));
                g2.setPaint(gp);  g2.fillRect(0, 0, getWidth()/2, 1);
                g2.setPaint(gp2); g2.fillRect(getWidth()/2, 0, getWidth()/2, 1);
                g2.dispose();
            }
        };
        div.setOpaque(false);
        div.setPreferredSize(new Dimension(0, 1));
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return div;
    }

    private JLabel buildFallbackLogo() {
        JLabel lbl = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(180, 30, 50));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(4, 4, getWidth() - 8, getHeight() - 8);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                String t = "UIC";
                g2.drawString(t, (getWidth()-fm.stringWidth(t))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        lbl.setPreferredSize(new Dimension(72, 72));
        lbl.setMinimumSize(new Dimension(72, 72));
        lbl.setMaximumSize(new Dimension(72, 72));
        return lbl;
    }

    // ── Form: labeled fields + checkbox + error + buttons ─────────────────
    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 0, 0, 0));

        GridBagConstraints c = new GridBagConstraints();
        c.fill    = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.gridx   = 0;

        // ── Username label + field ────────────────────────────────
        c.gridy = 0; c.insets = new Insets(0, 0, 2, 0);
        form.add(buildFieldLabel("Username"), c);

        c.gridy = 1; c.insets = new Insets(0, 0, 20, 0);
        usernameField = new JTextField();
        userIconLabel = buildPersonIcon(ICON_INACTIVE);
        usernameWrap  = buildStyledField(usernameField, userIconLabel, false);
        wireFieldFocus(usernameField, true);
        form.add(usernameWrap, c);

        // ── Password label + field ────────────────────────────────
        c.gridy = 2; c.insets = new Insets(0, 0, 2, 0);
        form.add(buildFieldLabel("Password"), c);

        c.gridy = 3; c.insets = new Insets(0, 0, 10, 0);
        passwordField = new JPasswordField();
        passIconLabel = buildLockIcon(ICON_INACTIVE);
        passwordWrap  = buildStyledField(passwordField, passIconLabel, false);
        wireFieldFocus(passwordField, false);
        form.add(passwordWrap, c);

        // ── Show Password checkbox — flush left with field content ─
        showPasswordBox = new JCheckBox("Show Password");
        showPasswordBox.setFont(FONT_CHECKBOX);
        showPasswordBox.setForeground(TEXT_MUTED);
        showPasswordBox.setOpaque(false);
        showPasswordBox.setFocusPainted(false);
        showPasswordBox.setBorder(new EmptyBorder(0, 2, 0, 0));
        showPasswordBox.addActionListener(e -> togglePasswordVisibility());
        c.gridy = 4; c.insets = new Insets(0, 0, 14, 0);
        form.add(showPasswordBox, c);

        // ── Error label ───────────────────────────────────────────
        errorLabel = new JLabel(" ");
        errorLabel.setFont(FONT_ERROR);
        errorLabel.setForeground(ERROR_RED);
        errorLabel.setPreferredSize(new Dimension(0, 18));
        errorLabel.setBorder(new EmptyBorder(0, 2, 0, 0));
        c.gridy = 5; c.insets = new Insets(0, 0, 12, 0);
        form.add(errorLabel, c);

        // ── Login button (primary) ────────────────────────────────
        loginButton = buildPrimaryButton("Login");
        loginButton.addActionListener(e -> attemptLogin());
        c.gridy = 6; c.insets = new Insets(0, 0, 10, 0);
        form.add(loginButton, c);

        // ── Clear button (secondary/ghost) ────────────────────────
        clearButton = buildSecondaryButton("Clear");
        clearButton.addActionListener(e -> clearFields());
        c.gridy = 7; c.insets = new Insets(0, 0, 0, 0);
        form.add(clearButton, c);

        return form;
    }

    // ── Field label with uppercase tracking ───────────────────────────────
    private JLabel buildFieldLabel(String text) {
        JLabel lbl = new JLabel(text.toUpperCase());
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_LABEL);
        lbl.setBorder(new EmptyBorder(0, 2, 0, 0));
        return lbl;
    }

    /**
     * Styled input field wrapper with:
     *   - Light background, rounded corners
     *   - Stronger 1.5px border (inactive: cool gray, focus: primary blue)
     *   - Blue left accent bar on focus
     *   - Icon on left, color-shifts on focus
     */
    private JPanel buildStyledField(JTextField tf, JLabel iconLabel, boolean focused) {
        JPanel wrap = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                boolean isFocused = tf.hasFocus();

                // Background
                g2.setColor(isFocused ? Color.WHITE : FIELD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Focus glow (soft blue halo behind border)
                if (isFocused) {
                    g2.setColor(PRIMARY_GLOW);
                    g2.setStroke(new BasicStroke(3.5f));
                    g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
                }

                // Border — thicker on focus, blue vs gray
                g2.setStroke(new BasicStroke(isFocused ? 1.8f : 1.2f));
                g2.setColor(isFocused ? FIELD_FOCUS : FIELD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

                g2.dispose();
            }
        };
        wrap.setOpaque(false);
        wrap.setPreferredSize(new Dimension(0, 56));
        wrap.setMinimumSize(new Dimension(0, 56));

        // Left icon panel — fixed width, vertically centered via GridBagLayout
        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setOpaque(false);
        iconWrap.setPreferredSize(new Dimension(48, 56));
        iconWrap.setMinimumSize(new Dimension(48, 56));
        iconWrap.add(iconLabel);
        wrap.add(iconWrap, BorderLayout.WEST);

        // Text field — vertically centred via symmetric top/bottom insets.
        // EmptyBorder(top, left, bottom, right): 13px top+bottom centres a
        // 16px font inside the 56px wrapper without any clipping.
        tf.setFont(FONT_INPUT);
        tf.setForeground(TEXT_DARK);
        tf.setOpaque(false);
        tf.setBorder(new EmptyBorder(13, 2, 13, 14));
        tf.setCaretColor(PRIMARY);
        // setPreferredSize pins the JTextField to the full wrapper height so
        // BorderLayout never collapses it to its intrinsic single-line minimum.
        tf.setPreferredSize(new Dimension(0, 56));

        wrap.add(tf, BorderLayout.CENTER);
        return wrap;
    }

    /**
     * Wire focus listener on a field:
     *   - Repaints the wrapper to redraw border color
     *   - Updates icon color (active ↔ inactive)
     */
    private void wireFieldFocus(JTextField tf, boolean isUsername) {
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                JLabel icon = isUsername ? userIconLabel : passIconLabel;
                JPanel wrap = isUsername ? usernameWrap : passwordWrap;
                icon.putClientProperty("focused", Boolean.TRUE);
                icon.repaint();
                if (wrap != null) wrap.repaint();
            }
            @Override public void focusLost(FocusEvent e) {
                JLabel icon = isUsername ? userIconLabel : passIconLabel;
                JPanel wrap = isUsername ? usernameWrap : passwordWrap;
                icon.putClientProperty("focused", Boolean.FALSE);
                icon.repaint();
                if (wrap != null) wrap.repaint();
            }
        });
    }

    // ── Person icon (color-aware) ──────────────────────────────────────────
    private JLabel buildPersonIcon(Color initialColor) {
        JLabel ic = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Boolean focused = (Boolean) getClientProperty("focused");
                g2.setColor(Boolean.TRUE.equals(focused) ? ICON_ACTIVE : ICON_INACTIVE);
                g2.setStroke(new BasicStroke(1.7f));
                g2.drawOval(5, 2, 10, 10);   // head
                g2.drawArc(1, 14, 18, 11, 0, 180); // body
                g2.dispose();
            }
        };
        ic.putClientProperty("focused", Boolean.FALSE);
        ic.setPreferredSize(new Dimension(22, 24));
        ic.setMinimumSize(new Dimension(22, 24));
        ic.setMaximumSize(new Dimension(22, 24));
        return ic;
    }

    // ── Lock icon (color-aware) ────────────────────────────────────────────
    private JLabel buildLockIcon(Color initialColor) {
        JLabel ic = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Boolean focused = (Boolean) getClientProperty("focused");
                g2.setColor(Boolean.TRUE.equals(focused) ? ICON_ACTIVE : ICON_INACTIVE);
                g2.setStroke(new BasicStroke(1.7f));
                g2.drawArc(4, 1, 12, 10, 0, 180); // shackle
                g2.drawRoundRect(2, 9, 16, 11, 4, 4); // body
                g2.fillOval(9, 12, 4, 4); // keyhole dot
                g2.dispose();
            }
        };
        ic.putClientProperty("focused", Boolean.FALSE);
        ic.setPreferredSize(new Dimension(22, 24));
        ic.setMinimumSize(new Dimension(22, 24));
        ic.setMaximumSize(new Dimension(22, 24));
        return ic;
    }

    // ── Primary button: gradient fill, hover lift, pressed depress ────────
    private JButton buildPrimaryButton(String label) {
        JButton btn = new JButton(label) {
            boolean hovered  = false;
            boolean pressed  = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered=true;  repaint(); }
                    @Override public void mouseExited (MouseEvent e) { hovered=false; repaint(); }
                    @Override public void mousePressed(MouseEvent e) { pressed=true;  repaint(); }
                    @Override public void mouseReleased(MouseEvent e){ pressed=false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                Color top, bot;
                if (pressed) {
                    top = PRIMARY_DARK; bot = PRIMARY_DARK;
                } else if (hovered) {
                    top = PRIMARY_HOVER; bot = PRIMARY;
                } else {
                    top = new Color(75, 105, 210);
                    bot = PRIMARY;
                }
                GradientPaint gp = new GradientPaint(0,0,top, 0,getHeight(),bot);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Subtle top highlight gloss
                if (!pressed) {
                    g2.setColor(new Color(255,255,255,28));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight()/2, 12, 12);
                }

                // Bottom shadow line
                if (!pressed) {
                    g2.setColor(new Color(30,50,120,60));
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0, 1, getWidth()-1, getHeight()-2, 12, 12);
                }

                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BTN_PRI);
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Height 52px: gives comfortable tap/click target and modern proportions.
        // setMargin adds balanced internal top/bottom padding so the text never
        // crowds the edge even when the button is resized by the layout manager.
        btn.setPreferredSize(new Dimension(0, 52));
        btn.setMinimumSize(new Dimension(0, 52));
        btn.setMargin(new Insets(12, 24, 12, 24));
        // Guarantee text is always painted in the vertical and horizontal centre
        btn.setVerticalAlignment(SwingConstants.CENTER);
        btn.setHorizontalAlignment(SwingConstants.CENTER);
        btn.setVerticalTextPosition(SwingConstants.CENTER);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        return btn;
    }

    // ── Secondary (ghost) button: outlined, subtle hover fill ─────────────
    private JButton buildSecondaryButton(String label) {
        JButton btn = new JButton(label) {
            boolean hovered = false;
            boolean pressed = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered=true;  repaint(); }
                    @Override public void mouseExited (MouseEvent e) { hovered=false; repaint(); }
                    @Override public void mousePressed(MouseEvent e) { pressed=true;  repaint(); }
                    @Override public void mouseReleased(MouseEvent e){ pressed=false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                if (pressed) {
                    g2.setColor(new Color(230, 233, 242));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                } else if (hovered) {
                    g2.setColor(new Color(243, 245, 252));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                }

                // Border — slightly blue-tinted on hover
                g2.setColor(hovered ? new Color(180, 190, 220) : FIELD_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BTN_SEC);
        btn.setForeground(TEXT_BODY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Match the primary button height (52px) so both buttons share an
        // identical footprint — consistent alignment across the form.
        btn.setPreferredSize(new Dimension(0, 52));
        btn.setMinimumSize(new Dimension(0, 52));
        btn.setMargin(new Insets(12, 24, 12, 24));
        btn.setVerticalAlignment(SwingConstants.CENTER);
        btn.setHorizontalAlignment(SwingConstants.CENTER);
        btn.setVerticalTextPosition(SwingConstants.CENTER);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        return btn;
    }

    // ── Toggle show/hide password  ─────────────────────────────
    private void togglePasswordVisibility() {
        if (showPasswordBox.isSelected()) {
            passwordField.setEchoChar((char) 0);
        } else {
            passwordField.setEchoChar('\u2022');
        }
    }

    // ── Clear fields  ───────────────────────────────────────────
    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        errorLabel.setText(" ");
        showPasswordBox.setSelected(false);
        passwordField.setEchoChar('\u2022');
        usernameField.requestFocus();
    }

    // ── Login logic  ────────────────────────────────────────────
    private void attemptLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        if (validateCredentials(user, pass)) {
            dispose();
            SwingUtilities.invokeLater(() -> new HomeFrame().setVisible(true));
        } else {
            errorLabel.setText("⚠  Invalid username or password.");
            passwordField.setText("");
            passwordField.requestFocus();
            // Repaint password wrapper to show error state
            if (passwordWrap != null) passwordWrap.repaint();
        }
    }

    // ── Validate credentials  ──────────────────────────────────
    private boolean validateCredentials(String username, String password) {
        return username.equals(VALID_USERNAME) && password.equals(VALID_PASSWORD);
    }

    // ── Main (unchanged) ──────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}