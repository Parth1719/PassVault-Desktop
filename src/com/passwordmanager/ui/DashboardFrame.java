package com.passwordmanager.ui;

import com.passwordmanager.core.PasswordVault;
import com.passwordmanager.core.PasswordEntry;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * DashboardFrame - Main application window.
 *
 * Features:
 *  - Search bar with live filtering
 *  - Password table with copy, edit, delete actions
 *  - Add entry button
 *  - Lock button
 */
public class DashboardFrame extends JFrame {

    // ── Palette ──────────────────────────────────────────────────────────────
    private static final Color BG        = new Color(0x0F0F0F);
    private static final Color SIDEBAR   = new Color(0x141414);
    private static final Color PANEL_BG  = new Color(0x1A1A1A);
    private static final Color BORDER_C  = new Color(0x2A2A2A);
    private static final Color AMBER     = new Color(0xF5A623);
    private static final Color AMBER_DIM = new Color(0x7A5010);
    private static final Color FG        = new Color(0xE8E8E8);
    private static final Color FG_DIM    = new Color(0x666666);
    private static final Color ROW_ALT   = new Color(0x1C1C1C);
    private static final Color SEL_BG    = new Color(0x2A2010);
    private static final Color SEL_FG    = AMBER;
    private static final Color RED       = new Color(0xFF5555);
    private static final Color GREEN     = new Color(0x50FA7B);

    private final PasswordVault vault;
    private DefaultTableModel   tableModel;
    private JTable              table;
    private JTextField          searchField;
    private JLabel              countLabel;

    public DashboardFrame(PasswordVault vault) {
        this.vault = vault;
        initUI();
        refreshTable("");
    }

    private void initUI() {
        setTitle("PassVault — Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setBackground(BG);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        // ── Sidebar ──────────────────────────────────────────────────────────
        JPanel sidebar = buildSidebar();
        root.add(sidebar, BorderLayout.WEST);

        // ── Main content ─────────────────────────────────────────────────────
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Top bar
        JPanel topBar = buildTopBar();
        content.add(topBar, BorderLayout.NORTH);

        // Table
        JScrollPane scroll = buildTable();
        content.add(scroll, BorderLayout.CENTER);

        // Bottom bar
        JPanel bottomBar = buildBottomBar();
        content.add(bottomBar, BorderLayout.SOUTH);

        root.add(content, BorderLayout.CENTER);
        add(root);
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel p = new JPanel();
        p.setBackground(SIDEBAR);
        p.setPreferredSize(new Dimension(180, 0));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 0, 1, BORDER_C),
            new EmptyBorder(24, 16, 24, 16)
        ));

        JLabel logo = new JLabel("🔐");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        logo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel name = new JLabel("PassVault");
        name.setFont(new Font("Courier New", Font.BOLD, 16));
        name.setForeground(AMBER);
        name.setAlignmentX(CENTER_ALIGNMENT);

        p.add(logo);
        p.add(Box.createVerticalStrut(6));
        p.add(name);
        p.add(Box.createVerticalStrut(32));
        p.add(sidebarDivider("VAULT"));

        p.add(sidebarBtn("🗂️  All Entries",   true));
        p.add(Box.createVerticalGlue());
        p.add(sidebarDivider("ACCOUNT"));

        JButton lockBtn = sidebarBtn("🔒  Lock Vault", false);
        lockBtn.setForeground(RED);
        lockBtn.addActionListener(e -> {
            vault.lock();
            new LoginFrame(new PasswordVault()).setVisible(true);
            dispose();
        });
        p.add(lockBtn);
        return p;
    }

    private JLabel sidebarDivider(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Courier New", Font.BOLD, 9));
        l.setForeground(FG_DIM);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(0, 2, 6, 0));
        return l;
    }

    private JButton sidebarBtn(String text, boolean active) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    g2.setColor(new Color(0xF5A62322, true));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 6, 6));
                }
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Courier New", Font.PLAIN, 13));
        b.setForeground(active ? AMBER : FG);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.setAlignmentX(LEFT_ALIGNMENT);
        return b;
    }

    // ── Top bar ───────────────────────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel heading = new JLabel("All Passwords");
        heading.setFont(new Font("Courier New", Font.BOLD, 20));
        heading.setForeground(FG);

        searchField = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    g.setColor(FG_DIM);
                    g.setFont(getFont().deriveFont(Font.ITALIC));
                    g.drawString("🔍  Search…", 10, getHeight() / 2 + 5);
                }
            }
        };
        searchField.setFont(new Font("Courier New", Font.PLAIN, 13));
        searchField.setForeground(FG);
        searchField.setBackground(PANEL_BG);
        searchField.setCaretColor(AMBER);
        searchField.setBorder(new CompoundBorder(
            new LineBorder(BORDER_C, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        searchField.setPreferredSize(new Dimension(240, 36));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { refreshTable(searchField.getText()); }
        });

        JButton addBtn = fancyButton("＋  Add Password", AMBER, new Color(0x0F0F0F));
        addBtn.addActionListener(e -> openAddDialog());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(searchField);
        right.add(addBtn);

        p.add(heading, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ── Table ─────────────────────────────────────────────────────────────────

    private JScrollPane buildTable() {
        String[] cols = {"#", "Website / App", "Username", "Category", "Last Updated", "Actions"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(isRowSelected(row) ? SEL_BG : (row % 2 == 0 ? PANEL_BG : ROW_ALT));
                c.setForeground(isRowSelected(row) ? SEL_FG : FG);
                return c;
            }
        };
        table.setFont(new Font("Courier New", Font.PLAIN, 13));
        table.setForeground(FG);
        table.setBackground(PANEL_BG);
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SEL_BG);
        table.setSelectionForeground(SEL_FG);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Courier New", Font.BOLD, 11));
        header.setBackground(new Color(0x111111));
        header.setForeground(FG_DIM);
        header.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_C));

        // Column widths
        int[] widths = {36, 220, 200, 110, 130, 120};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Double-click to copy password
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0) return;
                int actualIndex = getActualIndex(row);
                if (col == 5) showActionsMenu(e, actualIndex);
                else if (e.getClickCount() == 2) copyPassword(actualIndex);
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER_C, 1));
        scroll.getViewport().setBackground(PANEL_BG);
        scroll.setBackground(PANEL_BG);
        return scroll;
    }

    // ── Bottom bar ────────────────────────────────────────────────────────────

    private JPanel buildBottomBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 0, 0, 0));
        countLabel = new JLabel();
        countLabel.setFont(new Font("Courier New", Font.PLAIN, 11));
        countLabel.setForeground(FG_DIM);

        JLabel tip = new JLabel("Double-click row to copy password  •  Click ⋯ for actions");
        tip.setFont(new Font("Courier New", Font.ITALIC, 11));
        tip.setForeground(FG_DIM);

        p.add(countLabel, BorderLayout.WEST);
        p.add(tip, BorderLayout.EAST);
        return p;
    }

    // ── Table data ────────────────────────────────────────────────────────────

    private void refreshTable(String query) {
        tableModel.setRowCount(0);
        List<PasswordEntry> list = query.isBlank()
            ? vault.getEntries() : vault.search(query);
        for (int i = 0; i < list.size(); i++) {
            PasswordEntry e = list.get(i);
            tableModel.addRow(new Object[]{
                i + 1,
                e.getSiteName(),
                e.getUsername(),
                e.getCategory(),
                e.getUpdatedAt(),
                "⋯"
            });
        }
        countLabel.setText(list.size() + " entr" + (list.size() == 1 ? "y" : "ies"));
    }

    private int getActualIndex(int tableRow) {
        String query = searchField.getText();
        if (query.isBlank()) return tableRow;
        List<PasswordEntry> filtered = vault.search(query);
        PasswordEntry target = filtered.get(tableRow);
        return vault.getEntries().indexOf(target);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void showActionsMenu(MouseEvent e, int actualIndex) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(PANEL_BG);
        menu.setBorder(new LineBorder(BORDER_C));

        JMenuItem copyItem = styledMenuItem("📋  Copy Password");
        copyItem.addActionListener(ae -> copyPassword(actualIndex));

        JMenuItem editItem = styledMenuItem("✏️  Edit Entry");
        editItem.addActionListener(ae -> openEditDialog(actualIndex));

        JMenuItem delItem = styledMenuItem("🗑  Delete Entry");
        delItem.setForeground(RED);
        delItem.addActionListener(ae -> deleteEntry(actualIndex));

        menu.add(copyItem);
        menu.add(editItem);
        menu.addSeparator();
        menu.add(delItem);
        menu.show(e.getComponent(), e.getX(), e.getY());
    }

    private JMenuItem styledMenuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(new Font("Courier New", Font.PLAIN, 13));
        item.setBackground(PANEL_BG);
        item.setForeground(FG);
        item.setBorder(new EmptyBorder(6, 12, 6, 12));
        return item;
    }

    private void copyPassword(int index) {
        String plain = vault.getPlainPassword(index);
        Toolkit.getDefaultToolkit().getSystemClipboard()
            .setContents(new StringSelection(plain), null);
        showToast("Password copied to clipboard!");
    }

    private void openAddDialog() {
        EntryDialog dlg = new EntryDialog(this, vault, -1);
        dlg.setVisible(true);
        if (dlg.isCommitted()) refreshTable(searchField.getText());
    }

    private void openEditDialog(int index) {
        EntryDialog dlg = new EntryDialog(this, vault, index);
        dlg.setVisible(true);
        if (dlg.isCommitted()) refreshTable(searchField.getText());
    }

    private void deleteEntry(int index) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this entry permanently?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                vault.deleteEntry(index);
                refreshTable(searchField.getText());
                showToast("Entry deleted.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage());
            }
        }
    }

    // ── Toast notification ────────────────────────────────────────────────────

    private void showToast(String msg) {
        JWindow toast = new JWindow(this);
        JLabel lbl = new JLabel("  " + msg + "  ");
        lbl.setFont(new Font("Courier New", Font.BOLD, 12));
        lbl.setForeground(new Color(0x0F0F0F));
        lbl.setBackground(GREEN);
        lbl.setOpaque(true);
        lbl.setBorder(new EmptyBorder(8, 14, 8, 14));
        toast.add(lbl);
        toast.pack();
        Point loc = getLocationOnScreen();
        toast.setLocation(loc.x + getWidth() / 2 - toast.getWidth() / 2,
                          loc.y + getHeight() - 60);
        toast.setVisible(true);
        Timer t = new Timer(1800, e -> toast.dispose());
        t.setRepeats(false);
        t.start();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private JButton fancyButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() : bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(fg);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        b.setFont(new Font("Courier New", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(170, 36));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
