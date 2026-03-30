package com.example.electricitybilling.ui;

import com.example.electricitybilling.BillingService;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class DashboardPanel extends JPanel {

    private final BillingService service;
    private JLabel valCustomers, valMeters, valBills, valRevenue;
    private JLabel lblUnpaid;

    public DashboardPanel(BillingService service, MainFrame frame) {
        this.service = service;
        setBackground(UITheme.BG_PANEL);
        setLayout(new BorderLayout(0, 0));
        buildUI(frame);
    }

    private void buildUI(MainFrame frame) {
        // ── Top title ────────────────────────────────────────────
        JLabel title = new JLabel("  📊  Tổng Quan Hệ Thống");
        title.setFont(UITheme.F_HEADER);
        title.setForeground(UITheme.TEXT_PRI);
        title.setOpaque(true);
        title.setBackground(UITheme.BG_PANEL);
        title.setBorder(BorderFactory.createEmptyBorder(22, 20, 14, 20));
        add(title, BorderLayout.NORTH);

        // ── Stat cards row ───────────────────────────────────────
        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        cardsRow.setOpaque(false);
        cardsRow.setBorder(BorderFactory.createEmptyBorder(0, 20, 14, 20));

        valCustomers = new JLabel("0"); valMeters  = new JLabel("0");
        valBills     = new JLabel("0"); valRevenue = new JLabel("0");

        cardsRow.add(buildCard("Khách hàng",    valCustomers, "👥", UITheme.BLUE,   frame, "customers"));
        cardsRow.add(buildCard("Đồng hồ điện", valMeters,    "⚡", UITheme.GREEN,  frame, "meters"));
        cardsRow.add(buildCard("Hóa đơn",       valBills,     "🧾", UITheme.PURPLE, frame, "bills"));
        cardsRow.add(buildCard("Doanh thu (₫)",  valRevenue,   "💰", UITheme.YELLOW, frame, "bills"));

        // ── Unpaid alert ─────────────────────────────────────────
        lblUnpaid = new JLabel();
        lblUnpaid.setFont(UITheme.F_BODY);
        lblUnpaid.setForeground(UITheme.RED);
        lblUnpaid.setHorizontalAlignment(SwingConstants.CENTER);
        lblUnpaid.setBorder(BorderFactory.createEmptyBorder(4, 20, 4, 20));

        // ── Quick actions ─────────────────────────────────────────
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        JButton btnCust  = makeBtn("+ Thêm Khách Hàng", UITheme.BLUE);
        JButton btnMeter = makeBtn("+ Thêm Đồng Hồ",   UITheme.GREEN);
        JButton btnBill  = makeBtn("+ Tạo Hóa Đơn",    UITheme.PURPLE);

        btnCust .addActionListener(e -> frame.showPanel("customers"));
        btnMeter.addActionListener(e -> frame.showPanel("meters"));
        btnBill .addActionListener(e -> frame.showPanel("bills"));

        actions.add(btnCust); actions.add(btnMeter); actions.add(btnBill);

        // ── Info box ──────────────────────────────────────────────
        JPanel infoBox = new JPanel(new BorderLayout());
        infoBox.setBackground(UITheme.BG_CARD);
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(16, 24, 16, 24)));

        JLabel infoTitle = new JLabel("ℹ️  Hướng dẫn nhanh");
        infoTitle.setFont(UITheme.F_HEADER); infoTitle.setForeground(UITheme.TEXT_PRI);
        infoTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        String[] steps = {
            "1. Thêm khách hàng  →  mục 'Khách hàng'",
            "2. Thêm đồng hồ điện và liên kết với khách hàng  →  mục 'Đồng hồ điện'",
            "3. Cập nhật chỉ số đồng hồ điện mỗi tháng",
            "4. Tạo hóa đơn dựa trên lượng tiêu thụ  →  mục 'Hóa đơn'",
            "5. Đánh dấu hóa đơn đã thanh toán khi thu tiền"
        };
        JPanel stepPanel = new JPanel();
        stepPanel.setLayout(new BoxLayout(stepPanel, BoxLayout.Y_AXIS));
        stepPanel.setOpaque(false);
        for (String s : steps) {
            JLabel l = new JLabel(s);
            l.setFont(UITheme.F_BODY); l.setForeground(UITheme.TEXT_SEC);
            l.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
            stepPanel.add(l);
        }
        infoBox.add(infoTitle, BorderLayout.NORTH);
        infoBox.add(stepPanel, BorderLayout.CENTER);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JPanel cardsWrap = new JPanel(new BorderLayout());
        cardsWrap.setOpaque(false);
        cardsWrap.add(cardsRow, BorderLayout.NORTH);

        JPanel infoWrap = new JPanel(new BorderLayout());
        infoWrap.setOpaque(false);
        infoWrap.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        infoWrap.add(infoBox);

        center.add(cardsWrap);
        center.add(lblUnpaid);
        center.add(actions);
        center.add(infoWrap);

        add(center, BorderLayout.CENTER);
    }

    private JPanel buildCard(String label, JLabel valLbl, String emoji, Color accent,
                              MainFrame frame, String panel) {
        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
            }
        };
        card.setOpaque(false); card.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 18));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { frame.showPanel(panel); }
        });

        JLabel ico = new JLabel(emoji);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28)); ico.setHorizontalAlignment(SwingConstants.CENTER);

        valLbl.setFont(UITheme.F_STAT); valLbl.setForeground(accent); valLbl.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.F_SMALL); lbl.setForeground(UITheme.TEXT_SEC);

        JPanel text = new JPanel(); text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS)); text.setOpaque(false);
        text.add(valLbl); text.add(lbl);

        card.add(ico, BorderLayout.EAST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JButton makeBtn(String text, Color bg) {
        JButton btn = new JButton(text) {
            boolean h = false;
            { addMouseListener(new java.awt.event.MouseAdapter(){
                public void mouseEntered(java.awt.event.MouseEvent e){h=true;repaint();}
                public void mouseExited (java.awt.event.MouseEvent e){h=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(h ? bg.brighter() : bg);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(Color.WHITE); g2.setFont(UITheme.F_BTN);
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        btn.setPreferredSize(new Dimension(165, 38));
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void refresh() {
        valCustomers.setText(String.valueOf(service.getCustomers().size()));
        valMeters.setText(String.valueOf(service.getMeters().size()));
        valBills.setText(String.valueOf(service.getBills().size()));
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        valRevenue.setText(nf.format((long) service.getTotalRevenue()));
        long unpaid = service.getUnpaidCount();
        lblUnpaid.setText(unpaid > 0 ? "⚠  Có " + unpaid + " hóa đơn chưa thanh toán!" : "");
        repaint();
    }
}
