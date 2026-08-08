package onsiteeventregistration;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.*;

/**
 * RegisterAttendeeDialog.java
 * JFrame-based window for walk-in attendee registration.
 */
public class RegisterAttendeeDialog extends JFrame {

    private static final String[] COURSES = {
        "CCS  - College of Computer Studies",
        "CMBS - College of Medical and Biological Science",
        "CPC  - College of Pharmacy and Chemistry",
        "CTE  - College of Teacher Education",
        "CEA  - College of Engineering and Architecture",
        "CABE - College of Accountancy and Business Education",
        "CM   - College of Music",
        "CHEFS- College of Human Educational Sciences and Food Studies",
        "CAH  - College of Arts and Humanities",
        "CN   - College of Nursing"
    };

    private static final Color ACCENT = new Color(59,  89, 182);
    private static final Color TEXT   = new Color(25,  27,  35);
    private static final Color MUTED  = new Color(100, 108, 125);
    private static final Color BORDER = new Color(190, 193, 200);

    private final int   ticketNumber;
    private final Event event;
    private Attendee    createdAttendee = null;

    /** Callback fired after a successful registration (replaces modal-blocking pattern). */
    private Runnable onRegisteredCallback;

    private JTextField        nameField;
    private JComboBox<String> courseBox;

    // ─────────────────────────────────────────────────────────────────────────
    // Primary constructor — used for standalone use or internal delegation.
    // ─────────────────────────────────────────────────────────────────────────
    public RegisterAttendeeDialog(Event event, int ticketNumber) {
        super("Register Walk-In Attendee");
        this.event        = event;
        this.ticketNumber = ticketNumber;
        setSize(480, 390);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        buildUI();
    }


    RegisterAttendeeDialog(EventDashboardFrame owner, Event event, int ticketNumber) {
        this(event, ticketNumber);      // delegate — builds the full UI
        setLocationRelativeTo(owner);   // center over the dashboard window
    }

    /** Optional: set a callback that fires after a successful registration. */
    public void setOnRegisteredCallback(Runnable callback) {
        this.onRegisteredCallback = callback;
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(26, 32, 22, 32));

        // ── Header ────────────────────────────────────────────────────────────
        JPanel hdr = new JPanel();
        hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBackground(Color.WHITE);

        JLabel title = new JLabel("Register Walk-In Attendee");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT);
        hdr.add(title);
        hdr.add(Box.createVerticalStrut(3));

        JLabel eventLbl = new JLabel("Event:  " + event.getEventName());
        eventLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        eventLbl.setForeground(MUTED);
        hdr.add(eventLbl);
        hdr.add(Box.createVerticalStrut(10));
        hdr.add(new JSeparator());
        root.add(hdr, BorderLayout.NORTH);

        // ── Form ─────────────────────────────────────────────────────────────
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 0, 16, 0));

        // Auto-info badges (ticket, date, time)
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badges.setBackground(Color.WHITE);
        badges.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        String regDate = LocalDate.now().toString();
        String regTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        badges.add(buildBadge("Ticket #" + ticketNumber, ACCENT));
        badges.add(buildBadge(regDate, new Color(34, 140, 70)));
        badges.add(buildBadge(regTime, new Color(170, 90, 0)));
        form.add(badges);
        form.add(Box.createVerticalStrut(18));

        form.add(buildFieldLabel("Full Name  *"));
        form.add(Box.createVerticalStrut(5));
        nameField = new JTextField();
        styleField(nameField);
        form.add(nameField);
        form.add(Box.createVerticalStrut(14));

        form.add(buildFieldLabel("College Course  *"));
        form.add(Box.createVerticalStrut(5));
        courseBox = new JComboBox<>(COURSES);
        courseBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        courseBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        courseBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(courseBox);

        root.add(form, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(Color.WHITE);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> dispose());

        JButton registerBtn = new JButton("Register Attendee");
        registerBtn.setBackground(ACCENT);
        registerBtn.setForeground(Color.BLACK);
        registerBtn.setFocusPainted(false);
        registerBtn.addActionListener(e -> doRegister());

        btnRow.add(cancelBtn);
        btnRow.add(registerBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(registerBtn);
        setContentPane(root);
    }

    private JLabel buildBadge(String text, Color bg) {
        JLabel l = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(Color.WHITE);
        l.setOpaque(false);
        l.setBorder(new EmptyBorder(3, 9, 3, 9));
        return l;
    }

    private JLabel buildFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1),
                new EmptyBorder(7, 10, 7, 10)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
    }


    private void doRegister() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name is required.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus();
            return;
        }

        String selectedCourse = (String) courseBox.getSelectedItem();
        String courseCode     = selectedCourse.split("-")[0].trim();

        String date = LocalDate.now().toString();
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));

        createdAttendee = new Attendee(ticketNumber, name, courseCode, date, time, "Registered");

        JOptionPane.showMessageDialog(this,
                "<html>Registered successfully!<br>"
                + "<b>" + name + "</b> — Ticket #" + ticketNumber + "</html>",
                "Registration Complete", JOptionPane.INFORMATION_MESSAGE);

        // Fire callback BEFORE dispose so the dashboard can save + refresh
        // while createdAttendee is already set in this instance.
        if (onRegisteredCallback != null) {
            onRegisteredCallback.run();
        }

        dispose();
    }

    public Attendee getCreatedAttendee() {
        return createdAttendee;
    }

    // ── Entry point (for standalone testing) ─────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Event sampleEvent = new Event();
            sampleEvent.setEventName("IT Summit 2026");

            RegisterAttendeeDialog frame = new RegisterAttendeeDialog(sampleEvent, 1);
            frame.setOnRegisteredCallback(() ->
                System.out.println("Registered: " + frame.getCreatedAttendee().getFullName()));
            frame.setVisible(true);
        });
    }
}