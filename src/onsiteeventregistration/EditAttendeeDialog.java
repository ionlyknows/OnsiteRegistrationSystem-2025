package onsiteeventregistration;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * EditAttendeeDialog.java
 * Edit attendee: Full Name, College Course, Registration Date, Registration Time.
 * JFrame-based window
 *
 */
public class EditAttendeeDialog extends JFrame {

    private static final String[] FULL_COURSES = {
        "CCS  - College of Computer Studies",
        "CMBS - College of Medical and Biological Science",
        "CPC  - College of Pharmacy and Chemistry",
        "CTE  - College of Teacher Education",
        "CEA  - College of Engineering and Architecture",
        "CABE - College of Accountancy and Business Education",
        "CM   - College of Music",
        "CHEFS- College of Human Environmental Sciences and Food Studies",
        "CAH  - College of Arts and Humanities",
        "CN   - College of Nursing"
    };

    private static final Color ACCENT = new Color(59,  89, 182);
    private static final Color TEXT   = new Color(25,  27,  35);
    private static final Color MUTED  = new Color(100, 108, 125);
    private static final Color BORDER = new Color(190, 193, 200);

    private final Attendee attendee;
    private boolean        saved = false;

    private JTextField        nameField;
    private JComboBox<String> courseBox;
    private JTextField        regDateField;
    private JTextField        regTimeField;

    /** Callback fired after a successful save (replaces modal-blocking pattern). */
    private Runnable onSavedCallback;

    // ─────────────────────────────────────────────────────────────────────────
    // Primary constructor — used for standalone use or internal delegation.
    // ─────────────────────────────────────────────────────────────────────────
    public EditAttendeeDialog(Attendee attendee) {
        super("Edit Attendee Registration");
        this.attendee = attendee;
        setSize(480, 420);
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        buildUI();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // BUG FIX #1 — this constructor previously threw UnsupportedOperationException.
    //
    // It now delegates to the primary constructor and re-centers the window
    // over the owner (EventDashboardFrame), matching the visual behavior that
    // the original modal JDialog provided automatically.
    // ─────────────────────────────────────────────────────────────────────────
    EditAttendeeDialog(EventDashboardFrame owner, Attendee attendee) {
        this(attendee);                 // delegate — builds the full UI
        setLocationRelativeTo(owner);   // center over the dashboard window
    }

    /** Optional: set a callback that fires after a successful save. */
    public void setOnSavedCallback(Runnable callback) {
        this.onSavedCallback = callback;
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // ── Header ────────────────────────────────────────────────────────────
        JPanel hdr = new JPanel();
        hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBackground(Color.WHITE);
        hdr.setBorder(new EmptyBorder(20, 28, 10, 28));

        JLabel title = new JLabel("Edit Attendee Registration");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT);
        hdr.add(title);
        hdr.add(Box.createVerticalStrut(3));

        JLabel sub = new JLabel("Ticket #" + attendee.getTicketNumber()
                + "   Status: " + attendee.getStatus());
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(MUTED);
        hdr.add(sub);
        hdr.add(Box.createVerticalStrut(10));
        hdr.add(new JSeparator());
        root.add(hdr, BorderLayout.NORTH);

        // ── Scrollable form ───────────────────────────────────────────────────
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(14, 28, 14, 28));

        // Full Name
        form.add(fLabel("Full Name  *"));
        form.add(Box.createVerticalStrut(5));
        nameField = new JTextField(attendee.getFullName());
        styleField(nameField);
        form.add(nameField);
        form.add(Box.createVerticalStrut(14));

        // College Course
        form.add(fLabel("College Course  *"));
        form.add(Box.createVerticalStrut(5));
        courseBox = new JComboBox<>(FULL_COURSES);
        courseBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        courseBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        courseBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        preSelectCourse();
        form.add(courseBox);
        form.add(Box.createVerticalStrut(14));

        // Registration Date
        form.add(fLabel("Registration Date  (YYYY-MM-DD)  *"));
        form.add(Box.createVerticalStrut(5));
        regDateField = new JTextField(attendee.getRegistrationDate());
        styleField(regDateField);
        form.add(regDateField);
        form.add(Box.createVerticalStrut(14));

        // Registration Time
        form.add(fLabel("Registration Time  (e.g. 10:30 AM)  *"));
        form.add(Box.createVerticalStrut(5));
        regTimeField = new JTextField(attendee.getRegistrationTime());
        styleField(regTimeField);
        form.add(regTimeField);
        form.add(Box.createVerticalStrut(8));

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        root.add(scroll, BorderLayout.CENTER);

        // ── Buttons pinned at bottom ──────────────────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btnRow.setBackground(Color.WHITE);
        btnRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(218, 220, 228)));

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(ACCENT);
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(e -> doSave());

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(saveBtn);
        setContentPane(root);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Pre-selects the combo box entry that matches the attendee's current course.
    // Matches on the short code (e.g. "CCS") before the dash separator.
    // ─────────────────────────────────────────────────────────────────────────
    private void preSelectCourse() {
        String currentCode = attendee.getCollegeCourse().trim().toUpperCase();
        for (int i = 0; i < FULL_COURSES.length; i++) {
            String code = FULL_COURSES[i].split("-")[0].trim().toUpperCase();
            if (code.equals(currentCode)) {
                courseBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private JLabel fLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1), new EmptyBorder(7, 10, 7, 10)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Validates input, mutates the Attendee in-place, fires the callback,
    // then disposes this window.
    //
    // BUG FIX #2 — the callback is fired HERE, inside doSave(), right before
    // dispose().  This is the correct integration point because:
    //   • The JFrame is still open when the callback runs, so the Attendee
    //     object is fully updated before EventDashboardFrame saves/refreshes.
    //   • It replaces the old pattern of checking isSaved() after setVisible(),
    //     which returned immediately (non-blocking) and always saw saved==false.
    // ─────────────────────────────────────────────────────────────────────────
    private void doSave() {
        String name    = nameField.getText().trim();
        String regDate = regDateField.getText().trim();
        String regTime = regTimeField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name is required.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus();
            return;
        }
        if (!regDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this,
                    "Registration Date must be YYYY-MM-DD (e.g. 2026-03-21).",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            regDateField.requestFocus();
            return;
        }
        if (regTime.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Registration Time is required.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            regTimeField.requestFocus();
            return;
        }

        String selectedCourse = (String) courseBox.getSelectedItem();
        String courseCode     = selectedCourse.split("-")[0].trim();

        // Mutate the shared Attendee object — EventDashboardFrame holds the
        // same reference, so no data needs to be returned explicitly.
        attendee.setFullName(name);
        attendee.setCollegeCourse(courseCode);
        attendee.setRegistrationDate(regDate);
        attendee.setRegistrationTime(regTime);
        saved = true;

        JOptionPane.showMessageDialog(this, "Attendee updated successfully.",
                "Saved", JOptionPane.INFORMATION_MESSAGE);

        // Fire callback BEFORE dispose so the dashboard can save + refresh
        // while the Attendee object is still fully updated in memory.
        if (onSavedCallback != null) {
            onSavedCallback.run();
        }

        dispose();
    }

    public boolean isSaved() { return saved; }

    // ── Entry point (for standalone testing) ─────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Attendee sample = new Attendee();
            sample.setTicketNumber(1);
            sample.setStatus("Registered");
            sample.setFullName("Juan Dela Cruz");
            sample.setCollegeCourse("CCS");
            sample.setRegistrationDate("2026-03-26");
            sample.setRegistrationTime("10:30 AM");

            EditAttendeeDialog frame = new EditAttendeeDialog(sample);
            frame.setOnSavedCallback(() ->
                System.out.println("Saved: " + sample.getFullName()));
            frame.setVisible(true);
        });
    }
}