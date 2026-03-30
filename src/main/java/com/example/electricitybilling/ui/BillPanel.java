package com.example.electricitybilling.ui;

import com.example.electricitybilling.Bill;
import com.example.electricitybilling.BillingService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.Locale;

public class BillPanel extends JPanel {

    private final BillingService service;
    private final MainFrame frame;
    private DefaultTableModel tableModel;
    private JTable table;

    private static final String[] COLS = {
        "Mã Hóa Đơn","Khách Hàng","Đồng Hồ","Tiêu Thụ (kWh)","Số Tiền (₫)","Ngày Hết Hạn","Trạng Thái"
    };

    public BillPanel(BillingService service, MainFrame frame) {
        this.service = service; this.frame = frame;
        setBackground(UITheme.BG_PANEL);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(UITheme.BG_PANEL);
        toolbar.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));

        JLabel title = new JLabel("🧾  Quản Lý Hóa Đơn");
        title.setFont(UITheme.F_HEADER); title.setForeground(UITheme.TEXT_PRI);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnGen = CustomerPanel.makeBtn("+ Tạo Hóa Đơn",   UITheme.BLUE);
        JButton btnPay = CustomerPanel.makeBtn("✔ Thanh Toán",     UITheme.GREEN);
        btns.add(btnGen); btns.add(btnPay);
        toolbar.add(title, BorderLayout.WEST); toolbar.add(btns, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = CustomerPanel.buildTable(tableModel);

        // Color status column
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object val, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, val, sel, foc, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                String s = val != null ? val.toString() : "";
                if (!sel) setBackground(r % 2 == 0 ? UITheme.TBL_ODD : UITheme.TBL_EVEN);
                setForeground(sel ? Color.WHITE : (s.equals("ĐÃ THANH TOÁN") ? UITheme.GREEN : UITheme.RED));
                setFont(UITheme.F_BTN);
                return this;
            }
        });

        JScrollPane scroll = CustomerPanel.styleScroll(new JScrollPane(table));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        wrap.add(scroll);
        add(wrap, BorderLayout.CENTER);

        btnGen.addActionListener(e -> showGenerateDialog());
        btnPay.addActionListener(e -> paySelected());
    }

    private void showGenerateDialog() {
        JDialog dlg = new JDialog(frame, "Tạo Hóa Đơn", true);
        dlg.setSize(420, 240); dlg.setLocationRelativeTo(frame);
        dlg.getContentPane().setBackground(UITheme.BG_CARD);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6,4,6,4); g.fill = GridBagConstraints.HORIZONTAL;

        JTextField fCust  = CustomerPanel.makeField();
        JTextField fMeter = CustomerPanel.makeField();

        g.gridx=0;g.gridy=0;g.weightx=0; p.add(CustomerPanel.lbl("Mã Khách Hàng:"),g);
        g.gridx=1;g.weightx=1;           p.add(fCust,g);
        g.gridx=0;g.gridy=1;g.weightx=0; p.add(CustomerPanel.lbl("Mã Đồng Hồ:"),g);
        g.gridx=1;g.weightx=1;           p.add(fMeter,g);

        JButton ok = CustomerPanel.makeBtn("Tạo Hóa Đơn", UITheme.BLUE);
        JButton cl = CustomerPanel.makeBtn("Hủy",          UITheme.TEXT_MUTED);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); row.setOpaque(false);
        row.add(cl); row.add(ok);
        g.gridx=0;g.gridy=2;g.gridwidth=2;g.weightx=1; p.add(row,g);

        ok.addActionListener(e -> {
            try {
                Bill bill = service.generateBill(fCust.getText().trim(), fMeter.getText().trim());
                NumberFormat nf = NumberFormat.getNumberInstance(new Locale("vi","VN"));
                JOptionPane.showMessageDialog(dlg,
                    "✅ Hóa đơn đã tạo!\n" +
                    "Mã: " + bill.getBillId() + "\n" +
                    "Tiêu thụ: " + bill.getMeter().getConsumption() + " kWh\n" +
                    "Số tiền: " + nf.format((long)bill.getAmount()) + " ₫\n" +
                    "Hạn: " + bill.getDueDate(),
                    "Tạo Thành Công", JOptionPane.INFORMATION_MESSAGE);
                frame.refreshAll(); dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "❌ " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        cl.addActionListener(e -> dlg.dispose());
        dlg.add(p); dlg.setVisible(true);
    }

    private void paySelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(frame, "Hãy chọn hóa đơn cần thanh toán!"); return; }
        String billId = (String) tableModel.getValueAt(row, 0);
        String status = (String) tableModel.getValueAt(row, 6);
        if ("ĐÃ THANH TOÁN".equals(status)) {
            JOptionPane.showMessageDialog(frame, "Hóa đơn này đã được thanh toán rồi!"); return;
        }
        int ok = JOptionPane.showConfirmDialog(frame, "Xác nhận thanh toán hóa đơn: " + billId + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            service.payBill(billId);
            frame.refreshAll();
        }
    }

    public void refresh() {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("vi","VN"));
        tableModel.setRowCount(0);
        for (Bill b : service.getBills()) {
            tableModel.addRow(new Object[]{
                b.getBillId(),
                b.getCustomer().getName(),
                b.getMeter().getMeterId(),
                b.getMeter().getConsumption(),
                nf.format((long) b.getAmount()) + " ₫",
                b.getDueDate(),
                b.isPaid() ? "ĐÃ THANH TOÁN" : "CHƯA THANH TOÁN"
            });
        }
    }
}
