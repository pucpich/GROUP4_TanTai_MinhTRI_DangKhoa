package com.example.electricitybilling.ui;

import com.example.electricitybilling.BillingService;
import com.example.electricitybilling.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;

public class CustomerPanel extends JPanel {

    private final BillingService service;
    private final MainFrame frame;
    private DefaultTableModel tableModel;
    private JTable table;

    private static final String[] COLS = {"ID Khách Hàng", "Họ và Tên", "Địa Chỉ"};

    public CustomerPanel(BillingService service, MainFrame frame) {
        this.service = service; this.frame = frame;
        setBackground(UITheme.BG_PANEL);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        // ── Toolbar ──────────────────────────────────────
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(UITheme.BG_PANEL);
        toolbar.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));

        JLabel title = new JLabel("👥  Quản Lý Khách Hàng");
        title.setFont(UITheme.F_HEADER); title.setForeground(UITheme.TEXT_PRI);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnAdd = makeBtn("+ Thêm Khách Hàng", UITheme.BLUE);
        JButton btnDel = makeBtn("🗑 Xóa",           UITheme.RED);
        btns.add(btnAdd); btns.add(btnDel);

        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(btns,  BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildTable(tableModel);
        JScrollPane scroll = styleScroll(new JScrollPane(table));
        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setOpaque(false);
        tableWrap.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        tableWrap.add(scroll);
        add(tableWrap, BorderLayout.CENTER);

        // ── Actions ───────────────────────────────────────
        btnAdd.addActionListener(e -> showAddDialog());
        btnDel.addActionListener(e -> deleteSelected());
    }

    private void showAddDialog() {
        JDialog dlg = new JDialog(frame, "Thêm Khách Hàng", true);
        dlg.setSize(420, 280); dlg.setLocationRelativeTo(frame);
        dlg.getContentPane().setBackground(UITheme.BG_CARD);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4); g.fill = GridBagConstraints.HORIZONTAL;

        JTextField fId   = makeField(); JTextField fName = makeField(); JTextField fAddr = makeField();

        g.gridx=0;g.gridy=0;g.weightx=0; p.add(lbl("ID Khách Hàng:"),g);
        g.gridx=1;g.weightx=1;           p.add(fId,g);
        g.gridx=0;g.gridy=1;g.weightx=0; p.add(lbl("Họ và Tên:"),g);
        g.gridx=1;g.weightx=1;           p.add(fName,g);
        g.gridx=0;g.gridy=2;g.weightx=0; p.add(lbl("Địa Chỉ:"),g);
        g.gridx=1;g.weightx=1;           p.add(fAddr,g);

        JButton ok = makeBtn("Lưu", UITheme.BLUE);
        JButton cl = makeBtn("Hủy", UITheme.TEXT_MUTED);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); row.setOpaque(false);
        row.add(cl); row.add(ok);
        g.gridx=0;g.gridy=3;g.gridwidth=2;g.weightx=1; p.add(row,g);

        ok.addActionListener(e -> {
            String id   = fId.getText().trim();
            String name = fName.getText().trim();
            String addr = fAddr.getText().trim();
            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Vui lòng điền đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE); return;
            }
            if (service.findCustomer(id) != null) {
                JOptionPane.showMessageDialog(dlg, "ID khách hàng đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE); return;
            }
            service.addCustomer(new Customer(id, name, addr));
            frame.refreshAll(); dlg.dispose();
        });
        cl.addActionListener(e -> dlg.dispose());
        dlg.add(p); dlg.setVisible(true);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(frame, "Chọn khách hàng cần xóa!"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        int ok = JOptionPane.showConfirmDialog(frame, "Xóa khách hàng: " + id + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) { service.removeCustomer(id); frame.refreshAll(); }
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (Customer c : service.getCustomers())
            tableModel.addRow(new Object[]{c.getId(), c.getName(), c.getAddress()});
    }

    // ── Helpers ───────────────────────────────────────────────
    static JTable buildTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(UITheme.TBL_ODD);
        t.setForeground(UITheme.TEXT_PRI);
        t.setFont(UITheme.F_BODY);
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.getTableHeader().setBackground(UITheme.TBL_HEADER);
        t.getTableHeader().setForeground(UITheme.TEXT_PRI);
        t.getTableHeader().setFont(UITheme.F_BTN);
        t.getTableHeader().setReorderingAllowed(false);
        t.setSelectionBackground(UITheme.TBL_SELECT);
        t.setSelectionForeground(Color.WHITE);
        t.setFillsViewportHeight(true);
        // Alternating rows
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object val, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb,val,sel,foc,r,c);
                setBorder(BorderFactory.createEmptyBorder(0,12,0,12));
                if (!sel) setBackground(r%2==0 ? UITheme.TBL_ODD : UITheme.TBL_EVEN);
                setForeground(sel ? Color.WHITE : UITheme.TEXT_PRI);
                return this;
            }
        });
        return t;
    }

    static JScrollPane styleScroll(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        sp.getViewport().setBackground(UITheme.TBL_ODD);
        return sp;
    }

    static JLabel lbl(String t) {
        JLabel l = new JLabel(t); l.setFont(UITheme.F_BODY); l.setForeground(UITheme.TEXT_SEC); return l;
    }

    static JTextField makeField() {
        JTextField f = new JTextField();
        f.setBackground(new Color(30, 40, 70));
        f.setForeground(UITheme.TEXT_PRI);
        f.setCaretColor(UITheme.TEXT_PRI);
        f.setFont(UITheme.F_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    static JButton makeBtn(String text, Color bg) {
        JButton btn = new JButton(text) {
            boolean h = false;
            { addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){h=true;repaint();}
                public void mouseExited (MouseEvent e){h=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = bg.equals(UITheme.TEXT_MUTED)
                        ? new Color(50,60,85) : (h ? bg.brighter() : bg);
                g2.setColor(c); g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(Color.WHITE); g2.setFont(UITheme.F_BTN);
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        int w = Math.max(110, text.length()*8+24);
        btn.setPreferredSize(new Dimension(w, 36));
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); return btn;
    }
}
