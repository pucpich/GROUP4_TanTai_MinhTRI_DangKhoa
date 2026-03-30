package com.example.electricitybilling.ui;

import com.example.electricitybilling.BillingService;
import com.example.electricitybilling.ElectricityMeter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

public class MeterPanel extends JPanel {

    private final BillingService service;
    private final MainFrame frame;
    private DefaultTableModel tableModel;
    private JTable table;

    private static final String[] COLS = {
        "Mã Đồng Hồ","Mã Khách Hàng","Tên KH","Chỉ Số Cũ (kWh)","Chỉ Số Mới (kWh)","Tiêu Thụ (kWh)"
    };

    public MeterPanel(BillingService service, MainFrame frame) {
        this.service = service; this.frame = frame;
        setBackground(UITheme.BG_PANEL);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(UITheme.BG_PANEL);
        toolbar.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        JLabel title = new JLabel("⚡  Quản Lý Đồng Hồ Điện");
        title.setFont(UITheme.F_HEADER); title.setForeground(UITheme.TEXT_PRI);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnAdd    = CustomerPanel.makeBtn("+ Thêm Đồng Hồ",      UITheme.BLUE);
        JButton btnUpdate = CustomerPanel.makeBtn("✏ Cập Nhật Chỉ Số",   UITheme.GREEN);
        btns.add(btnAdd); btns.add(btnUpdate);
        toolbar.add(title, BorderLayout.WEST); toolbar.add(btns, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = CustomerPanel.buildTable(tableModel);
        JScrollPane scroll = CustomerPanel.styleScroll(new JScrollPane(table));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        wrap.add(scroll);
        add(wrap, BorderLayout.CENTER);

        // Actions
        btnAdd.addActionListener(e -> showAddDialog());
        btnUpdate.addActionListener(e -> showUpdateDialog());
    }

    private void showAddDialog() {
        JDialog dlg = new JDialog(frame, "Thêm Đồng Hồ Điện", true);
        dlg.setSize(420, 260); dlg.setLocationRelativeTo(frame);
        dlg.getContentPane().setBackground(UITheme.BG_CARD);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6,4,6,4); g.fill = GridBagConstraints.HORIZONTAL;

        JTextField fMeterId = CustomerPanel.makeField();
        JTextField fCustId  = CustomerPanel.makeField();

        g.gridx=0;g.gridy=0;g.weightx=0; p.add(CustomerPanel.lbl("Mã Đồng Hồ:"),g);
        g.gridx=1;g.weightx=1;           p.add(fMeterId,g);
        g.gridx=0;g.gridy=1;g.weightx=0; p.add(CustomerPanel.lbl("Mã Khách Hàng:"),g);
        g.gridx=1;g.weightx=1;           p.add(fCustId,g);

        JButton ok = CustomerPanel.makeBtn("Lưu", UITheme.BLUE);
        JButton cl = CustomerPanel.makeBtn("Hủy", UITheme.TEXT_MUTED);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); row.setOpaque(false);
        row.add(cl); row.add(ok);
        g.gridx=0;g.gridy=2;g.gridwidth=2;g.weightx=1; p.add(row,g);

        ok.addActionListener(e -> {
            String mid = fMeterId.getText().trim();
            String cid = fCustId.getText().trim();
            if (mid.isEmpty() || cid.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Vui lòng điền đầy đủ!", "Lỗi", JOptionPane.ERROR_MESSAGE); return;
            }
            if (service.findCustomer(cid) == null) {
                JOptionPane.showMessageDialog(dlg, "Mã khách hàng không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE); return;
            }
            if (service.findMeter(mid) != null) {
                JOptionPane.showMessageDialog(dlg, "Mã đồng hồ đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE); return;
            }
            service.addMeter(new ElectricityMeter(mid, cid));
            frame.refreshAll(); dlg.dispose();
        });
        cl.addActionListener(e -> dlg.dispose());
        dlg.add(p); dlg.setVisible(true);
    }

    private void showUpdateDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(frame, "Hãy chọn đồng hồ cần cập nhật!"); return; }
        String meterId  = (String) tableModel.getValueAt(row, 0);
        double currRead = (double) tableModel.getValueAt(row, 4);

        JDialog dlg = new JDialog(frame, "Cập Nhật Chỉ Số: " + meterId, true);
        dlg.setSize(380, 210); dlg.setLocationRelativeTo(frame);
        dlg.getContentPane().setBackground(UITheme.BG_CARD);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6,4,6,4); g.fill = GridBagConstraints.HORIZONTAL;

        JTextField fNew = CustomerPanel.makeField();

        g.gridx=0;g.gridy=0;g.weightx=0; p.add(CustomerPanel.lbl("Chỉ số hiện tại (kWh):"),g);
        g.gridx=1;g.weightx=1; p.add(CustomerPanel.lbl(String.valueOf(currRead)),g);
        g.gridx=0;g.gridy=1;g.weightx=0; p.add(CustomerPanel.lbl("Chỉ số mới (kWh):"),g);
        g.gridx=1;g.weightx=1; p.add(fNew,g);

        JButton ok = CustomerPanel.makeBtn("Cập Nhật", UITheme.GREEN);
        JButton cl = CustomerPanel.makeBtn("Hủy",      UITheme.TEXT_MUTED);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); row2.setOpaque(false);
        row2.add(cl); row2.add(ok);
        g.gridx=0;g.gridy=2;g.gridwidth=2;g.weightx=1; p.add(row2,g);

        ok.addActionListener(e -> {
            try {
                double newVal = Double.parseDouble(fNew.getText().trim());
                if (!service.updateMeterReading(meterId, newVal)) {
                    JOptionPane.showMessageDialog(dlg, "Chỉ số mới phải lớn hơn chỉ số cũ!", "Lỗi", JOptionPane.ERROR_MESSAGE); return;
                }
                frame.refreshAll(); dlg.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Vui lòng nhập số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        cl.addActionListener(e -> dlg.dispose());
        dlg.add(p); dlg.setVisible(true);
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (ElectricityMeter m : service.getMeters()) {
            String custName = "";
            var cust = service.findCustomer(m.getCustomerId());
            if (cust != null) custName = cust.getName();
            tableModel.addRow(new Object[]{
                m.getMeterId(), m.getCustomerId(), custName,
                m.getPreviousReading(), m.getCurrentReading(), m.getConsumption()
            });
        }
    }
}
