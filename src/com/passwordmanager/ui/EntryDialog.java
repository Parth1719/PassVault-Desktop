package com.passwordmanager.ui;

import com.passwordmanager.core.PasswordVault;
import com.passwordmanager.core.PasswordEntry;
import com.passwordmanager.util.CryptoUtil;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;

/**
 * EntryDialog - Modal dialog to add or edit a password entry.
 */
public class EntryDialog extends JDialog {

    private static final Color BG       = new Color(0x141414);
    private static final Color PANEL_BG = new Color(0x1E1E1E);
    private static final Color BORDER_C = new Color(0x2E2E2E);
    private static final Color AMBER    = new Color(0xF5A623);
    private static final Color FG       = new Color(0xE8E8E8);
    private static final Color FG_DIM   = new Color(0x888888);
    private static final Color ERROR    = new Color(0xFF5555);
    private static final Color GREEN    = new Color(0x50FA7B);

    private final PasswordVault vault;
    private final int           editIndex;   // -1 = add mode

    private JTextField     siteField, userField, categoryField, notesField;
    private JPasswordField passField;
    private JLabel         strengthLabel, statusLabel;
    private boolean        committed;

    public EntryDialog(Frame owner, PasswordVault vault, int editIndex) {
        super(owner, editIndex == -1 ? "Add Password" : "Edit Password", true);
        this.vault     = vault;
        this.editIndex = editIndex;
        initUI();
        if (editIndex != -1) prefillFields();
    }

    private void initUI() {
        setSize(460, 540);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        getContentPane().setBackground(BG);

        JPanel root = new JPanel();
        root.setBackground(BG);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Title
        JLabel title = new JLabel(editIndex == -1 ? "➕  New Entry" : "✏️  Edit Entry");
        title.setFont(new Font("Courier New", Font.BOLD, 17));
        title.setForeground(AMBER);
        root.add(title);
        root.add(Box.createVerticalStrut(20));

        siteField     = addRow(root, "Website / App",   "e.g. GitHub, Netflix");
        userField     = addRow(root, "Username / Email", "e.g. user@email.com");
        categoryField = addRow(root, "Category",         "e.g. Social, Work, Banking");
        notesField    = addRow(root, "Notes (optional)", "e.g. 2FA enabled");

        // Password row with generator
        root.add(label("Password"));
        root.add(Box.createVerticalStrut(4));
        JPanel passRow = new JPanel(new BorderLayout(6, 0));
        passRow.setOpaque(false);
        passField = new JPasswordField();
        styleField(passField);
        passField.setEchoChar('●');
        passField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) { updateStrength(); }
        });

        JButton genBtn = iconButton("⚡", "Generate");
        genBtn.addActionListener(e -> {
            String gen = CryptoUtil.generatePassword(16);
            passField.setText(gen);
            updateStrength();
        });

        JButton eyeBtn = iconButton("👁", "Show");
        eyeBtn.addActionListener(e -> {
            boolean hidden = passField.getEchoChar() == '●';
            passField.setEchoChar(hidden ? (char) 0 : '●');
            eyeBtn.setText(hidden ? "🙈" : "👁");
        });

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        btnGroup.setOpaque(false);
        btnGroup.add(genBtn);
        btnGroup.add(eyeBtn);

        passRow.add(passField, BorderLayout.CENTER);
        passRow.add(btnGroup, BorderLayout.EAST);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        root.add(passRow);

        strengthLabel = new JLabel("  ");
        strengthLabel.setFont(new Font("Courier New", Font.PLAIN, 11));
        strengthLabel.setForeground(FG_DIM);
        root.add(strengthLabel);
        root.add(Box.createVerticalStrut(20));

        // Save button
        JButton saveBtn = fancyButton(editIndex == -1 ? "SAVE ENTRY" : "UPDATE ENTRY", AMBER);
        saveBtn.addActionListener(e -> save());
        root.add(saveBtn);

        root.add(Box.createVerticalStrut(10));
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Courier New", Font.PLAIN, 11));
        statusLabel.setForeground(ERROR);
        root.add(statusLabel);

        add(new JScrollPane(root) {{
            setBorder(null);
            getViewport().setBackground(BG);
        }});
    }

    private void prefillFields() {
        PasswordEntry e = vault.getEntries().get(editIndex);
        siteField.setText(e.getSiteName());
        userField.setText(e.getUsername());
        categoryField.setText(e.getCategory());
        notesField.setText(e.getNotes());
        passField.setText(vault.getPlainPassword(editIndex));
        updateStrength();
    }

    private void save() {
        String site = siteField.getText().trim();
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());
        String cat  = categoryField.getText().trim();
        String note = notesField.getText().trim();

        if (site.isBlank()) { setStatus("Website name is required"); return; }
        if (user.isBlank()) { setStatus("Username is required"); return; }
        if (pass.isBlank()) { setStatus("Password is required"); return; }

        try {
            if (editIndex == -1) vault.addEntry(site, user, pass, cat.isBlank() ? "General" : cat, note);
            else                 vault.updateEntry(editIndex, site, user, pass, cat.isBlank() ? "General" : cat, note);
            committed = true;
            dispose();
        } catch (IOException ex) {
            setStatus("Save failed: " + ex.getMessage());
        }
    }

    public boolean isCommitted() { return committed; }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void updateStrength() {
        String p = new String(passField.getPassword());
        if (p.isEmpty()) { strengthLabel.setText(" "); return; }
        int score = 0;
        if (p.length() >= 8)  score++;
        if (p.length() >= 12) score++;
        if (p.matches(".*[A-Z].*")) score++;
        if (p.matches(".*[0-9].*")) score++;
        if (p.matches(".*[!@#$%^&*].*")) score++;
        String[] labels = {"Weak", "Fair", "Moderate", "Strong", "Very Strong"};
        Color[]  colors = {ERROR, new Color(0xFFB347), new Color(0xFFD700),
                           new Color(0xADFF2F), GREEN};
        int idx = Math.min(score, 4);
        strengthLabel.setText("Strength: " + labels[idx]);
        strengthLabel.setForeground(colors[idx]);
    }

    private JTextField addRow(JPanel parent, String lbl, String placeholder) {
        parent.add(label(lbl));
        parent.add(Box.createVerticalStrut(4));
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    g.setColor(FG_DIM);
                    g.setFont(getFont().deriveFont(Font.ITALIC));
                    g.drawString(placeholder, 10, getHeight() / 2 + 5);
                }
            }
        };
        styleField(f);
        parent.add(f);
        parent.add(Box.createVerticalStrut(12));
        return f;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Courier New", Font.BOLD, 11));
        l.setForeground(FG_DIM);
        return l;
    }

    private void styleField(JComponent f) {
        f.setFont(new Font("Courier New", Font.PLAIN, 13));
        if (f instanceof JTextField tf) {
            tf.setForeground(FG);
            tf.setBackground(new Color(0x252525));
            tf.setCaretColor(AMBER);
        }
        if (f instanceof JPasswordField pf) {
            pf.setForeground(FG);
            pf.setBackground(new Color(0x252525));
            pf.setCaretColor(AMBER);
        }
        f.setBorder(new CompoundBorder(
            new LineBorder(BORDER_C, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    }

    private void setStatus(String msg) {
        statusLabel.setForeground(ERROR);
        statusLabel.setText(msg);
    }

    private JButton iconButton(String icon, String tip) {
        JButton b = new JButton(icon);
        b.setToolTipText(tip);
        b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        b.setBackground(new Color(0x252525));
        b.setForeground(FG);
        b.setBorder(new LineBorder(BORDER_C, 1));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(40, 36));
        return b;
    }

    private JButton fancyButton(String text, Color accent) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? accent.darker() : accent);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(new Color(0x0F0F0F));
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        b.setFont(new Font("Courier New", Font.BOLD, 13));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setAlignmentX(LEFT_ALIGNMENT);
        return b;
    }
}
