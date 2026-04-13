package com.passwordmanager.ui;

import com.passwordmanager.core.PasswordVault;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;

/**
 * LoginFrame - Master password screen (setup or login).
 *
 * Design: dark charcoal + amber accent, monospaced lock aesthetic.
 */
public class LoginFrame extends JFrame {

    private final PasswordVault vault;
    private JPasswordField      masterField;
    private JPasswordField      confirmField;   // only shown on first setup
    private JLabel              statusLabel;
    private JButton             actionButton;
    private boolean             isSetup;

    // ── Color palette ────────────────────────────────────────────────────────
    private static final Color BG        = new Color(0x0F0F0F);
    private static final Color PANEL_BG  = new Color(0x1A1A1A);
    private static final Color BORDER_C  = new Color(0x2E2E2E);
    private static final Color AMBER     = new Color(0xF5A623);
    private static final Color AMBER_DIM = new Color(0xB07518);
    private static final Color FG        = new Color(0xE8E8E8);
    private static final Color FG_DIM    = new Color(0x888888);
    private static final Color ERROR     = new Color(0xFF5555);
    private static final Color SUCCESS   = new Color(0x50FA7B);

    public LoginFrame(PasswordVault vault) {
        this.vault   = vault;
        this.isSetup = !vault.vaultExists();
        initUI();
    }

    private void initUI() {
        setTitle("PassVault");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, isSetup ? 480 : 420);
        setLocationRelativeTo(null);
        setResizable(false);
        setBackground(BG);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // subtle grid pattern
                g2.setColor(new Color(0x1E1E1E));
                for (int x = 0; x < getWidth(); x += 30)
                    g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += 30)
                    g2.drawLine(0, y, getWidth(), y);
            }
        };
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(40, 40, 40, 40));

        // ── Top icon + title ─────────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel("🔐", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        iconLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("PassVault", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Courier New", Font.BOLD, 26));
        titleLabel.setForeground(AMBER);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(
            isSetup ? "Create your vault" : "Enter master password",
            SwingConstants.CENTER
        );
        subtitleLabel.setFont(new Font("Courier New", Font.PLAIN, 13));
        subtitleLabel.setForeground(FG_DIM);
        subtitleLabel.setAlignmentX(CENTER_ALIGNMENT);

        header.add(iconLabel);
        header.add(Box.createVerticalStrut(8));
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitleLabel);

        // ── Form panel ───────────────────────────────────────────────────────
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(28, 0, 0, 0));

        masterField = createPasswordField("Master password");
        form.add(fieldRow("Master Password", masterField));

        if (isSetup) {
            form.add(Box.createVerticalStrut(14));
            confirmField = createPasswordField("Confirm password");
            form.add(fieldRow("Confirm Password", confirmField));
        }

        form.add(Box.createVerticalStrut(24));

        // Action button
        actionButton = new JButton(isSetup ? "CREATE VAULT" : "UNLOCK") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isPressed()  ? AMBER_DIM
                         : getModel().isRollover() ? AMBER.brighter()
                         : AMBER;
                g2.setColor(bg);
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
        actionButton.setFont(new Font("Courier New", Font.BOLD, 14));
        actionButton.setPreferredSize(new Dimension(Integer.MAX_VALUE, 44));
        actionButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        actionButton.setContentAreaFilled(false);
        actionButton.setBorderPainted(false);
        actionButton.setFocusPainted(false);
        actionButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        actionButton.setAlignmentX(LEFT_ALIGNMENT);

        form.add(actionButton);

        form.add(Box.createVerticalStrut(16));
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Courier New", Font.PLAIN, 12));
        statusLabel.setForeground(ERROR);
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);
        form.add(statusLabel);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        add(root);

        // ── Listeners ────────────────────────────────────────────────────────
        actionButton.addActionListener(e -> handleAction());
        KeyAdapter enter = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleAction();
            }
        };
        masterField.addKeyListener(enter);
        if (confirmField != null) confirmField.addKeyListener(enter);
    }

    private void handleAction() {
        String master = new String(masterField.getPassword());
        if (master.isBlank()) { setStatus("Password cannot be empty", false); return; }

        if (isSetup) {
            String confirm = new String(confirmField.getPassword());
            if (!master.equals(confirm)) {
                setStatus("Passwords do not match", false); return;
            }
            if (master.length() < 8) {
                setStatus("Password must be ≥ 8 characters", false); return;
            }
            try {
                vault.createVault(master);
                openDashboard();
            } catch (IOException ex) {
                setStatus("Error creating vault: " + ex.getMessage(), false);
            }
        } else {
            try {
                if (vault.unlock(master)) {
                    openDashboard();
                } else {
                    setStatus("Incorrect master password", false);
                    masterField.setText("");
                }
            } catch (IOException ex) {
                setStatus("Error reading vault: " + ex.getMessage(), false);
            }
        }
    }

    private void openDashboard() {
        setStatus("Access granted!", true);
        Timer t = new Timer(400, e -> {
            new DashboardFrame(vault).setVisible(true);
            dispose();
        });
        t.setRepeats(false);
        t.start();
    }

    private void setStatus(String msg, boolean ok) {
        statusLabel.setForeground(ok ? SUCCESS : ERROR);
        statusLabel.setText(msg);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private JPasswordField createPasswordField(String placeholder) {
        JPasswordField f = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(FG_DIM);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 10, getHeight() / 2 + 5);
                }
            }
        };
        f.setEchoChar('●');
        f.setFont(new Font("Courier New", Font.PLAIN, 14));
        f.setForeground(FG);
        f.setBackground(new Color(0x252525));
        f.setCaretColor(AMBER);
        f.setBorder(new CompoundBorder(
            new LineBorder(BORDER_C, 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));
        f.setPreferredSize(new Dimension(Integer.MAX_VALUE, 42));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return f;
    }

    private JPanel fieldRow(String label, JComponent field) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Courier New", Font.BOLD, 11));
        lbl.setForeground(FG_DIM);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        row.add(lbl);
        row.add(Box.createVerticalStrut(5));
        row.add(field);
        return row;
    }
}
