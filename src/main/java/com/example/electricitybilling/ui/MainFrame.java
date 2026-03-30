package com.example.electricitybilling.ui;

import com.example.electricitybilling.BillingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class MainFrame extends JFrame {

    private final BillingService service;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private String activePanel = "dashboard";
    private final java.util.List<JButton> navButtons = new ArrayList<>();

    private DashboardPanel dashboardPanel;
    private CustomerPanel  customerPanel;
    private MeterPanel     meterPanel;
    private BillPanel      billPanel;

    public MainFrame(BillingService service) {
        this.service = service;
        buildUI();
    }

    private void buildUI() {
        setTitle("Electricity Billing System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_DARK);
        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(UITheme.BG_PANEL);
        dashboardPanel = new DashboardPanel(service, this);
        customerPanel  = new CustomerPanel(service, this);
        meterPanel     = new MeterPanel(service, this);
        billPanel      = new BillPanel(service, this);

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(customerPanel,  "customers");
        contentPanel.add(meterPanel,     "meters");
        contentPanel.add(billPanel,      "bills");

        root.add(contentPanel, BorderLayout.CENTER);
        add(root);
        showPanel("dashboard");
    }

    // ── Header ───────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(UITheme.BG_SIDEBAR);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.BLUE);
                g2.fillRect(0, getHeight() - 2, getWidth(), 2);
            }
        };
        h.setPreferredSize(new Dimension(0, 60));
        h.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));

        JLabel icon  = new JLabel("⚡");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        icon.setForeground(UITheme.YELLOW);

        JLabel title = new JLabel("  Electricity Billing System");
        title.setFont(UITheme.F_TITLE);
        title.setForeground(UITheme.TEXT_PRI);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        left.setOpaque(false);
        left.add(icon); left.add(title);
        h.add(left, BorderLayout.WEST);

        JLabel time = new JLabel();
        time.setFont(UITheme.F_SMALL);
        time.setForeground(UITheme.TEXT_SEC);
        updateClock(time);
        javax.swing.Timer t = new javax.swing.Timer(1000, e -> updateClock(time));
        t.start();
        h.add(time, BorderLayout.EAST);
        return h;
    }

    private void updateClock(JLabel lbl) {
        lbl.setText(java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss")));
    }

    // ── Sidebar ──────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.BG_SIDEBAR);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sb.setPreferredSize(new Dimension(UITheme.SIDEBAR_W, 0));
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        JLabel lbl = new JLabel("   ĐIỀU HƯỚNG");
        lbl.setFont(UITheme.F_SMALL);
        lbl.setForeground(UITheme.TEXT_MUTED);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 10, 0));
        sb.add(lbl);

        String[][] items = {
            {"🏠", "Dashboard",     "dashboard"},
            {"👥", "Khách hàng",    "customers"},
            {"⚡", "Đồng hồ điện", "meters"},
            {"🧾", "Hóa đơn",      "bills"}
        };
        for (String[] it : items) {
            JButton btn = makeNavBtn(it[0], it[1], it[2]);
            navButtons.add(btn);
            sb.add(btn);
            sb.add(Box.createRigidArea(new Dimension(0, 2)));
        }
        sb.add(Box.createVerticalGlue());
        JLabel ver = new JLabel("   v1.0.0");
        ver.setFont(UITheme.F_SMALL); ver.setForeground(UITheme.TEXT_MUTED);
        ver.setAlignmentX(LEFT_ALIGNMENT);
        sb.add(ver);
        return sb;
    }

    private JButton makeNavBtn(String emoji, String label, String panel) {
        JButton btn = new JButton() {
            boolean hover = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e){ hover=true; repaint(); }
                public void mouseExited (MouseEvent e){ hover=false; repaint(); }
            });
              addActionListener(e -> showPanel(panel));
            }
            @Override protected void paintComponent(Graphics g) {
                boolean sel = activePanel.equals(panel);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (sel) {
                    g2.setColor(new Color(59,130,246,35));
                    g2.fillRoundRect(6,2,getWidth()-12,getHeight()-4,8,8);
                    g2.setColor(UITheme.BLUE);
                    g2.fillRoundRect(6,2,4,getHeight()-4,4,4);
                } else if (hover) {
                    g2.setColor(new Color(255,255,255,8));
                    g2.fillRoundRect(6,2,getWidth()-12,getHeight()-4,8,8);
                }
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
                g2.setColor(sel ? UITheme.BLUE : (hover ? UITheme.TEXT_PRI : UITheme.TEXT_SEC));
                g2.drawString(emoji, 20, getHeight()/2 + 6);
                g2.setFont(UITheme.F_NAV);
                g2.setColor(sel ? UITheme.TEXT_PRI : (hover ? UITheme.TEXT_PRI : UITheme.TEXT_SEC));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, 47, getHeight()/2 + fm.getAscent()/2 - 2);
            }
        };
        btn.setPreferredSize(new Dimension(UITheme.SIDEBAR_W, 46));
        btn.setMaximumSize (new Dimension(UITheme.SIDEBAR_W, 46));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Public API ───────────────────────────────────────────────
    public void showPanel(String name) {
        activePanel = name;
        cardLayout.show(contentPanel, name);
        navButtons.forEach(JComponent::repaint);
        refreshAll();
    }

    public void refreshAll() {
        dashboardPanel.refresh();
        customerPanel.refresh();
        meterPanel.refresh();
        billPanel.refresh();
    }
}
