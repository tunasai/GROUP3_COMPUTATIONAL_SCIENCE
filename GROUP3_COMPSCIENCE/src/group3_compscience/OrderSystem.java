/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package group3_compscience;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Timer;

/**
 *
 * @author Lenovo
 */
public class OrderSystem extends javax.swing.JFrame {

    /**
     * Creates new form OrderSystem
     */
    
    // ─── Colors ─────────────────────────────────────────────────────────────
    static final Color MCDO_RED    = new Color(218, 41, 28);
    static final Color MCDO_YELLOW = new Color(255, 204, 0);
    static final Color DARK_RED    = new Color(180, 30, 20);
    static final Color BG_LIGHT    = new Color(245, 245, 245);
    static final Color BG_WHITE    = Color.WHITE;
    static final Color TEXT_DARK   = new Color(30, 30, 30);
    static final Color TEXT_GRAY   = new Color(100, 100, 100);
    static final Color GREEN_OK    = new Color(6, 95, 70);
    static final Color GREEN_BG    = new Color(209, 250, 229);
    static final Color YELLOW_WARN = new Color(146, 64, 14);
    static final Color YELLOW_BG   = new Color(254, 243, 199);
    static final Color RED_OVER    = new Color(153, 27, 27);
    static final Color RED_BG      = new Color(254, 226, 226);
    static final Color BLUE_BG     = new Color(219, 234, 254);
    static final Color BLUE_TEXT   = new Color(29, 78, 216);
    static final Color BORDER_CLR  = new Color(220, 220, 220);
 
    // ─── Menu Data ──────────────────────────────────────────────────────────
    static final Object[][] MENU = {
        {"Big Mac",               159},
        {"McSpicy",               159},
        {"Quarter Pounder",       169},
        {"Filet-O-Fish",          129},
        {"McChicken",             119},
        {"Double Cheeseburger",   109},
        {"Chicken McNuggets 6pc", 109},
        {"Large Fries",            89},
        {"Medium Fries",           69},
        {"Hash Brown",             39},
        {"Apple Pie",              49},
        {"Coke Large",             65},
        {"Coke Medium",            55},
        {"McFloat",                59},
        {"Iced Coffee",            79},
        {"Hot Coffee",             55},
        {"Bottled Water",          35},
        {"Apple Pie",              49},
    };
 
    static final String[] CONDIMENTS = {
        "Ketchup", "Salt & Pepper", "Napkins", "Straw", "Fork & Spoon", "Tray Liner"
    };
 
    // ─── State ──────────────────────────────────────────────────────────────
    private final Map<String, int[]> currentItems = new LinkedHashMap<>(); // name -> {price, qty}
    private final List<Order> prepOrders  = new ArrayList<>();
    private final List<Order> serveOrders = new ArrayList<>();
    private final List<Order> doneOrders  = new ArrayList<>();
    private int orderCounter = 0;
 
    // ─── UI Components ──────────────────────────────────────────────────────
    private JTabbedPane tabbedPane;
    private DefaultTableModel orderTableModel;
    private JTable tblOrder;
    private JLabel lblTotal;
    private JTextField txtTent;
    private JComboBox<String> cmbPayment;
    private JPanel prepPanel, readyPanel;
    private JLabel lblDeliveredCount, lblAvgTime, lblFastestTime;
    private JPanel histPanel;
    private Timer uiTimer;
 
    // ─── Order Model ────────────────────────────────────────────────────────
    static class OrderItem {
        String name; int price, qty;
        OrderItem(String n, int p, int q) { name=n; price=p; qty=q; }
    }
 
    static class Order {
        int id;
        String num, tent, pay;
        List<OrderItem> items;
        Map<String, Boolean> checks;
        Map<String, Boolean> condiments;
        long startTime;
        Long endTime;
        String deliveryType;
        int totalAmt;
 
        Order(int id, String tent, String pay, Map<String, int[]> src) {
            this.id = id;
            this.num = String.format("#%03d", id);
            this.tent = tent.isEmpty() ? "—" : tent;
            this.pay = pay;
            this.startTime = System.currentTimeMillis();
            this.items = new ArrayList<>();
            this.checks = new LinkedHashMap<>();
            this.condiments = new LinkedHashMap<>();
            this.totalAmt = 0;
            for (Map.Entry<String, int[]> e : src.entrySet()) {
                int price = e.getValue()[0], qty = e.getValue()[1];
                items.add(new OrderItem(e.getKey(), price, qty));
                checks.put(e.getKey(), false);
                totalAmt += price * qty;
            }
            for (String c : new String[]{"Ketchup","Salt & Pepper","Napkins","Straw","Fork & Spoon","Tray Liner"})
                condiments.put(c, false);
        }
 
        boolean allChecked() {
            for (boolean b : checks.values()) if (!b) return false;
            return true;
        }
 
        long elapsedSec() {
            long end = endTime != null ? endTime : System.currentTimeMillis();
            return (end - startTime) / 1000;
        }
 
        String elapsedStr() {
            long s = elapsedSec();
            long m = s / 60; s = s % 60;
            return m > 0 ? m + "m " + s + "s" : s + "s";
        }
 
        Color timerColor() {
            long s = elapsedSec();
            if (s < 120) return GREEN_OK;
            if (s < 300) return YELLOW_WARN;
            return RED_OVER;
        }
 
        Color timerBg() {
            long s = elapsedSec();
            if (s < 120) return GREEN_BG;
            if (s < 300) return YELLOW_BG;
            return RED_BG;
        }
    }
    
    public OrderSystem() {
        initComponents();
        setTitle("McDo Order System — Group 3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(BG_LIGHT);
        buildUI();
        startTimer();
        
    }
    
    // ════════════════════════════════════════════════════════════════════════
    // Build UI
    // ════════════════════════════════════════════════════════════════════════
    private void buildUI() {
        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabbedPane.setBackground(MCDO_RED);
        tabbedPane.setForeground(Color.WHITE);

        tabbedPane.addTab("  Order Taking  ",  buildPage1());
        tabbedPane.addTab("  Preparing  ",     buildPage2());
        tabbedPane.addTab("  Order Ready  ",   buildPage3());
        tabbedPane.addTab("  Delivered  ",     buildPage4());

        add(tabbedPane, BorderLayout.CENTER);
        updateTabCounts();
    }

    // ─── Top Bar ────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(MCDO_RED);
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));
        bar.setPreferredSize(new Dimension(0, 52));

        ImageIcon icon = new ImageIcon(getClass().getResource("/group3_compscience/icons/mcdon.png"));

        JLabel brand = new JLabel(
            "McDo Order System — Fast Food Queue",
            icon,
            JLabel.LEFT
        );
        brand.setFont(new Font("SansSerif", Font.BOLD, 16));
        brand.setForeground(Color.WHITE);
        bar.add(brand, BorderLayout.WEST);

        JLabel clkLabel = new JLabel();
        clkLabel.setFont(new Font("Monospaced", Font.PLAIN, 13));
        clkLabel.setForeground(new Color(255,255,255,200));
        bar.add(clkLabel, BorderLayout.EAST);

        // update clock every second via javax.swing.Timer
        javax.swing.Timer clkTimer = new javax.swing.Timer(1000, e -> {
            clkLabel.setText(new SimpleDateFormat("hh:mm:ss a").format(new Date()));
        });
        clkTimer.setInitialDelay(0);
        clkTimer.start();

        return bar;
    }

    // ════════════════════════════════════════════════════════════════════════
    // PAGE 1 — Order Taking
    // ════════════════════════════════════════════════════════════════════════
    private JPanel buildPage1() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BG_LIGHT);
        page.setBorder(new EmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 8);

        // Menu panel (left, wider)
        gbc.gridx=0; gbc.gridy=0; gbc.weightx=0.65; gbc.weighty=1.0;
        page.add(buildMenuPanel(), gbc);

        // Right column
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(BG_LIGHT);
        GridBagConstraints r = new GridBagConstraints();
        r.fill = GridBagConstraints.BOTH; r.gridx = 0; r.weightx = 1.0;
        r.insets = new Insets(0,0,8,0);

        r.gridy=0; r.weighty=0.6;
        right.add(buildOrderPanel(), r);

        r.gridy=1; r.weighty=0.4; r.insets = new Insets(0,0,0,0);
        right.add(buildPaymentPanel(), r);

        gbc.gridx=1; gbc.weightx=0.35; gbc.insets=new Insets(0,0,0,0);
        page.add(right, gbc);

        return page;
    }

    private JPanel buildMenuPanel() {
        JPanel card = roundCard("Menu");

        JPanel grid = new JPanel(new GridLayout(0, 3, 6, 6));
        grid.setBackground(BG_WHITE);
        grid.setBorder(new EmptyBorder(4,4,4,4));

        for (Object[] item : MENU) {
            String name = (String) item[0];
            int price   = (int)   item[1];
            JButton btn = menuButton(name, price);
            btn.addActionListener(e -> addItem(name, price));
            grid.add(btn);
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel body = (JPanel) card.getComponent(1);
        body.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JButton menuButton(String name, int price) {
        JButton btn = new JButton("<html><center>" + name + "<br><font color='#888888'>₱" + price + "</font></center></html>");
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setBackground(BG_WHITE);
        btn.setForeground(TEXT_DARK);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(8, 6, 8, 6)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(255,248,230)); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(BG_WHITE); }
        });
        return btn;
    }

    private JPanel buildOrderPanel() {
        JPanel card = roundCard("Current Order");

        String[] cols = {"Item", "Qty", "Unit Price", "Subtotal"};
        orderTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblOrder = new JTable(orderTableModel);
        tblOrder.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tblOrder.setRowHeight(26);
        tblOrder.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tblOrder.getTableHeader().setBackground(new Color(245,245,245));
        tblOrder.setGridColor(BORDER_CLR);
        tblOrder.setSelectionBackground(new Color(255,240,230));

        // Column widths
        tblOrder.getColumnModel().getColumn(0).setPreferredWidth(160);
        tblOrder.getColumnModel().getColumn(1).setPreferredWidth(40);
        tblOrder.getColumnModel().getColumn(2).setPreferredWidth(80);
        tblOrder.getColumnModel().getColumn(3).setPreferredWidth(80);

        JScrollPane scroll = new JScrollPane(tblOrder);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR));

        lblTotal = new JLabel("Total:  ₱0");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTotal.setForeground(MCDO_RED);
        lblTotal.setBorder(new EmptyBorder(8, 0, 4, 0));

        JButton btnRemove = smallButton("Remove Selected");
        btnRemove.addActionListener(e -> removeSelected());
        JButton btnClear = smallButton("Clear All");
        btnClear.setBackground(new Color(254,226,226));
        btnClear.setForeground(new Color(153,27,27));
        btnClear.addActionListener(e -> clearOrder());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnRow.setBackground(BG_WHITE);
        btnRow.add(btnRemove);
        btnRow.add(btnClear);

        JPanel body = (JPanel) card.getComponent(1);
        body.add(scroll, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(BG_WHITE);
        south.setBorder(new EmptyBorder(6,0,0,0));
        south.add(lblTotal, BorderLayout.WEST);
        south.add(btnRow, BorderLayout.EAST);
        body.add(south, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildPaymentPanel() {
        JPanel card = roundCard("Table Tent & Payment");
        JPanel body = (JPanel) card.getComponent(1);
        body.setLayout(new GridBagLayout());

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,4,4,4);
        g.anchor = GridBagConstraints.WEST;

        // Tent
        g.gridx=0; g.gridy=0; g.weightx=0;
        body.add(label("Table Tent #"), g);
        txtTent = new JTextField(8);
        txtTent.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.gridx=1; g.weightx=1; g.fill=GridBagConstraints.HORIZONTAL;
        body.add(txtTent, g);

        // Payment
        g.gridx=0; g.gridy=1; g.weightx=0; g.fill=GridBagConstraints.NONE;
        body.add(label("Payment"), g);
        cmbPayment = new JComboBox<>(new String[]{"Cash","Card","GCash"});
        cmbPayment.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.gridx=1; g.weightx=1; g.fill=GridBagConstraints.HORIZONTAL;
        body.add(cmbPayment, g);

        // Punch button
        JButton btnPunch = new JButton("  Punch Order & Start Timer  ");
        btnPunch.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnPunch.setBackground(MCDO_RED);
        btnPunch.setForeground(Color.WHITE);
        btnPunch.setFocusPainted(false);
        btnPunch.setBorder(new EmptyBorder(10,14,10,14));
        btnPunch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPunch.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnPunch.setBackground(DARK_RED); }
            public void mouseExited(MouseEvent e)  { btnPunch.setBackground(MCDO_RED); }
        });
        btnPunch.addActionListener(e -> punchOrder());

        g.gridx=0; g.gridy=2; g.gridwidth=2; g.fill=GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(10,4,4,4);
        body.add(btnPunch, g);

        return card;
    }

    // ════════════════════════════════════════════════════════════════════════
    // PAGE 2 — Preparing
    // ════════════════════════════════════════════════════════════════════════
    private JPanel buildPage2() {
        JPanel page = new JPanel(new BorderLayout(0,8));
        page.setBackground(BG_LIGHT);
        page.setBorder(new EmptyBorder(12,12,12,12));

        JLabel info = new JLabel("  Check off each item as it's prepared. Once all items are checked, click Mark Ready.");
        info.setFont(new Font("SansSerif", Font.PLAIN, 12));
        info.setForeground(TEXT_GRAY);
        info.setBorder(new EmptyBorder(0,0,4,0));
        page.add(info, BorderLayout.NORTH);

        prepPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        prepPanel.setBackground(BG_LIGHT);

        JScrollPane scroll = new JScrollPane(prepPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // ════════════════════════════════════════════════════════════════════════
    // PAGE 3 — Order Ready
    // ════════════════════════════════════════════════════════════════════════
    private JPanel buildPage3() {
        JPanel page = new JPanel(new BorderLayout(0,8));
        page.setBackground(BG_LIGHT);
        page.setBorder(new EmptyBorder(12,12,12,12));

        JLabel info = new JLabel("  Confirm condiments & cutleries. Click Order Served to stop the timer and mark complete.");
        info.setFont(new Font("SansSerif", Font.PLAIN, 12));
        info.setForeground(TEXT_GRAY);
        info.setBorder(new EmptyBorder(0,0,4,0));
        page.add(info, BorderLayout.NORTH);

        readyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        readyPanel.setBackground(BG_LIGHT);

        JScrollPane scroll = new JScrollPane(readyPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // ════════════════════════════════════════════════════════════════════════
    // PAGE 4 — Delivered
    // ════════════════════════════════════════════════════════════════════════
    private JPanel buildPage4() {
        JPanel page = new JPanel(new BorderLayout(0,10));
        page.setBackground(BG_LIGHT);
        page.setBorder(new EmptyBorder(12,12,12,12));

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1,3,10,0));
        statsRow.setBackground(BG_LIGHT);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        lblDeliveredCount = new JLabel("0");
        lblAvgTime        = new JLabel("—");
        lblFastestTime    = new JLabel("—");
        lblFastestTime.setForeground(GREEN_OK);

        statsRow.add(statCard("Orders Delivered", lblDeliveredCount));
        statsRow.add(statCard("Avg Service Time",  lblAvgTime));
        statsRow.add(statCard("Fastest Order",     lblFastestTime));
        page.add(statsRow, BorderLayout.NORTH);

        // History list
        histPanel = new JPanel();
        histPanel.setLayout(new BoxLayout(histPanel, BoxLayout.Y_AXIS));
        histPanel.setBackground(BG_LIGHT);

        JScrollPane scroll = new JScrollPane(histPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    private JPanel statCard(String lbl, JLabel valLabel) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(245,245,245));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(12,14,12,14)));

        JLabel title = new JLabel(lbl);
        title.setFont(new Font("SansSerif", Font.PLAIN, 11));
        title.setForeground(TEXT_GRAY);

        valLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        valLabel.setForeground(TEXT_DARK);

        p.add(title, BorderLayout.NORTH);
        p.add(valLabel, BorderLayout.CENTER);
        return p;
    }

    // ════════════════════════════════════════════════════════════════════════
    // ORDER CARD builders
    // ════════════════════════════════════════════════════════════════════════
    private JPanel buildPrepCard(Order o) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(0,0,0,0)));
        card.setPreferredSize(new Dimension(220, 280));

        // Header
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(MCDO_RED);
        head.setBorder(new EmptyBorder(8,12,8,12));

        JLabel numLbl = new JLabel(o.num);
        numLbl.setFont(new Font("SansSerif", Font.BOLD, 20));
        numLbl.setForeground(Color.WHITE);

        JLabel tentLbl = new JLabel("Tent " + o.tent + "  ·  " + o.pay);
        tentLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        tentLbl.setForeground(new Color(255,255,255,200));

        JLabel timerLbl = new JLabel(o.elapsedStr());
        timerLbl.setName("timer_" + o.id);
        timerLbl.setFont(new Font("Monospaced", Font.BOLD, 12));
        timerLbl.setForeground(Color.WHITE);
        timerLbl.setOpaque(true);
        timerLbl.setBackground(new Color(0,0,0,60));
        timerLbl.setBorder(new EmptyBorder(2,6,2,6));

        JPanel headLeft = new JPanel(new BorderLayout());
        headLeft.setOpaque(false);
        headLeft.add(numLbl, BorderLayout.NORTH);
        headLeft.add(tentLbl, BorderLayout.SOUTH);
        head.add(headLeft, BorderLayout.WEST);
        head.add(timerLbl, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        // Body - checklist
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_WHITE);
        body.setBorder(new EmptyBorder(8,12,8,12));

        JLabel statusLbl = new JLabel("Now Preparing");
        statusLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        statusLbl.setForeground(BLUE_TEXT);
        statusLbl.setBorder(new EmptyBorder(0,0,6,0));
        body.add(statusLbl);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        body.add(sep);
        body.add(Box.createVerticalStrut(4));

        for (OrderItem item : o.items) {
            JCheckBox cb = new JCheckBox((item.qty > 1 ? item.qty + "x  " : "") + item.name);
            cb.setFont(new Font("SansSerif", Font.PLAIN, 12));
            cb.setBackground(BG_WHITE);
            cb.setForeground(o.checks.getOrDefault(item.name, false) ? TEXT_GRAY : TEXT_DARK);
            cb.setSelected(o.checks.getOrDefault(item.name, false));
            cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
            cb.addActionListener(e -> {
                o.checks.put(item.name, cb.isSelected());
                refreshPrepPanel();
            });
            body.add(cb);
        }

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(null);
        card.add(bodyScroll, BorderLayout.CENTER);

        // Footer
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        foot.setBackground(new Color(245,245,245));
        foot.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BORDER_CLR));

        JButton btnReady = new JButton("Mark Ready →");
        btnReady.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnReady.setEnabled(o.allChecked());
        btnReady.setBackground(o.allChecked() ? MCDO_RED : new Color(200,200,200));
        btnReady.setForeground(Color.WHITE);
        btnReady.setFocusPainted(false);
        btnReady.setBorder(new EmptyBorder(7,12,7,12));
        btnReady.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnReady.addActionListener(e -> markReady(o));
        foot.add(btnReady);

        card.add(foot, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildServeCard(Order o) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(0,0,0,0)));
        card.setPreferredSize(new Dimension(230, 360));

        // Header
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(new Color(5, 122, 85));
        head.setBorder(new EmptyBorder(8,12,8,12));

        JLabel numLbl = new JLabel(o.num);
        numLbl.setFont(new Font("SansSerif", Font.BOLD, 20));
        numLbl.setForeground(Color.WHITE);

        JLabel tentLbl = new JLabel("Tent " + o.tent);
        tentLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        tentLbl.setForeground(new Color(255,255,255,200));

        JLabel timerLbl = new JLabel(o.elapsedStr());
        timerLbl.setName("timer_" + o.id);
        timerLbl.setFont(new Font("Monospaced", Font.BOLD, 12));
        timerLbl.setForeground(Color.WHITE);
        timerLbl.setOpaque(true);
        timerLbl.setBackground(new Color(0,0,0,60));
        timerLbl.setBorder(new EmptyBorder(2,6,2,6));

        JPanel headLeft = new JPanel(new BorderLayout());
        headLeft.setOpaque(false);
        headLeft.add(numLbl, BorderLayout.NORTH);
        headLeft.add(tentLbl, BorderLayout.SOUTH);
        head.add(headLeft, BorderLayout.WEST);
        head.add(timerLbl, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        // Body
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_WHITE);
        body.setBorder(new EmptyBorder(8,12,8,12));

        JLabel statusLbl = new JLabel("Order Ready");
        statusLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        statusLbl.setForeground(GREEN_OK);
        statusLbl.setBorder(new EmptyBorder(0,0,4,0));
        body.add(statusLbl);

        JLabel itemsHdr = sectionLabel("Items");
        body.add(itemsHdr);
        for (OrderItem item : o.items) {
            JLabel il = new JLabel("  " + (item.qty>1 ? item.qty+"x  " : "") + item.name);
            il.setFont(new Font("SansSerif", Font.PLAIN, 12));
            il.setForeground(TEXT_GRAY);
            il.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
            body.add(il);
        }

        body.add(Box.createVerticalStrut(6));
        body.add(sectionLabel("Condiments & Cutleries"));

        for (String cond : CONDIMENTS) {
            JCheckBox cb = new JCheckBox(cond);
            cb.setFont(new Font("SansSerif", Font.PLAIN, 12));
            cb.setBackground(BG_WHITE);
            cb.setSelected(o.condiments.getOrDefault(cond, false));
            cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
            cb.addActionListener(e -> o.condiments.put(cond, cb.isSelected()));
            body.add(cb);
        }

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(null);
        card.add(bodyScroll, BorderLayout.CENTER);

        // Footer
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        foot.setBackground(new Color(245,245,245));
        foot.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BORDER_CLR));

        JButton btnServed = new JButton("Order Served");
        btnServed.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnServed.setBackground(MCDO_RED);
        btnServed.setForeground(Color.WHITE);
        btnServed.setFocusPainted(false);
        btnServed.setBorder(new EmptyBorder(7,10,7,10));
        btnServed.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnServed.addActionListener(e -> completeOrder(o, "Dine-in"));

        JButton btnDelivered = new JButton("Delivered");
        btnDelivered.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnDelivered.setBackground(BLUE_TEXT);
        btnDelivered.setForeground(Color.WHITE);
        btnDelivered.setFocusPainted(false);
        btnDelivered.setBorder(new EmptyBorder(7,10,7,10));
        btnDelivered.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDelivered.addActionListener(e -> completeOrder(o, "Delivered"));

        foot.add(btnServed);
        foot.add(btnDelivered);
        card.add(foot, BorderLayout.SOUTH);
        return card;
    }

    // ════════════════════════════════════════════════════════════════════════
    // Actions
    // ════════════════════════════════════════════════════════════════════════
    private void addItem(String name, int price) {
        if (!currentItems.containsKey(name))
            currentItems.put(name, new int[]{price, 0});
        currentItems.get(name)[1]++;
        refreshOrderTable();
    }

    private void removeSelected() {
        int row = tblOrder.getSelectedRow();
        if (row < 0) return;
        String name = (String) orderTableModel.getValueAt(row, 0);
        currentItems.remove(name);
        refreshOrderTable();
    }

    private void clearOrder() {
        currentItems.clear();
        refreshOrderTable();
    }

    private void refreshOrderTable() {
        orderTableModel.setRowCount(0);
        int total = 0;
        for (Map.Entry<String, int[]> e : currentItems.entrySet()) {
            int price = e.getValue()[0], qty = e.getValue()[1];
            int sub = price * qty;
            total += sub;
            orderTableModel.addRow(new Object[]{
                e.getKey(), qty, "₱" + price, "₱" + sub
            });
        }
        lblTotal.setText("Total:  ₱" + total);
    }

    private void punchOrder() {
        if (currentItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add at least one item first.", "Empty Order", JOptionPane.WARNING_MESSAGE);
            return;
        }
        orderCounter++;
        Order o = new Order(orderCounter, txtTent.getText().trim(),
            (String) cmbPayment.getSelectedItem(), currentItems);
        prepOrders.add(o);
        currentItems.clear();
        txtTent.setText("");
        refreshOrderTable();
        updateTabCounts();
        refreshPrepPanel();
        tabbedPane.setSelectedIndex(1);
    }

    private void markReady(Order o) {
        prepOrders.remove(o);
        serveOrders.add(o);
        updateTabCounts();
        refreshPrepPanel();
        refreshServePanel();
        tabbedPane.setSelectedIndex(2);
    }

    private void completeOrder(Order o, String type) {
        o.endTime = System.currentTimeMillis();
        o.deliveryType = type;
        serveOrders.remove(o);
        doneOrders.add(0, o);
        updateTabCounts();
        refreshServePanel();
        refreshDonePanel();
        tabbedPane.setSelectedIndex(3);
    }

    private void refreshPrepPanel() {
        prepPanel.removeAll();
        if (prepOrders.isEmpty()) {
            JLabel empty = new JLabel("No orders being prepared.");
            empty.setFont(new Font("SansSerif", Font.PLAIN, 13));
            empty.setForeground(TEXT_GRAY);
            prepPanel.add(empty);
        } else {
            for (Order o : prepOrders) prepPanel.add(buildPrepCard(o));
        }
        prepPanel.revalidate();
        prepPanel.repaint();
    }

    private void refreshServePanel() {
        readyPanel.removeAll();
        if (serveOrders.isEmpty()) {
            JLabel empty = new JLabel("No orders ready to serve.");
            empty.setFont(new Font("SansSerif", Font.PLAIN, 13));
            empty.setForeground(TEXT_GRAY);
            readyPanel.add(empty);
        } else {
            for (Order o : serveOrders) readyPanel.add(buildServeCard(o));
        }
        readyPanel.revalidate();
        readyPanel.repaint();
    }

    private void refreshDonePanel() {
        histPanel.removeAll();
        if (doneOrders.isEmpty()) {
            JLabel empty = new JLabel("No delivered orders yet.");
            empty.setFont(new Font("SansSerif", Font.PLAIN, 13));
            empty.setForeground(TEXT_GRAY);
            histPanel.add(empty);
        } else {
            long total = 0;
            long fastest = Long.MAX_VALUE;
            for (Order o : doneOrders) {
                total += o.elapsedSec();
                if (o.elapsedSec() < fastest) fastest = o.elapsedSec();
                histPanel.add(buildHistRow(o));
                histPanel.add(Box.createVerticalStrut(4));
            }
            long avg = total / doneOrders.size();
            lblDeliveredCount.setText(String.valueOf(doneOrders.size()));
            lblAvgTime.setText(fmtSec(avg));
            lblFastestTime.setText(fmtSec(fastest));
        }
        histPanel.revalidate();
        histPanel.repaint();
    }

    private JPanel buildHistRow(Order o) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(BG_WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(8,12,8,12)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JLabel numLbl = new JLabel(o.num);
        numLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        numLbl.setPreferredSize(new Dimension(55,20));

        StringBuilder items = new StringBuilder();
        for (int i=0;i<o.items.size();i++) {
            if (i>0) items.append(", ");
            OrderItem it = o.items.get(i);
            items.append(it.qty>1 ? it.qty+"x "+it.name : it.name);
        }
        JLabel infoLbl = new JLabel("<html><b>Tent " + o.tent + "</b>  ·  "
            + items + "  ·  ₱" + o.totalAmt + "  ·  " + o.pay
            + "  ·  " + o.deliveryType + "</html>");
        infoLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        infoLbl.setForeground(TEXT_GRAY);

        JLabel timeLbl = new JLabel(fmtSec(o.elapsedSec()));
        timeLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        long s = o.elapsedSec();
        timeLbl.setForeground(s < 120 ? GREEN_OK : s < 300 ? BLUE_TEXT : RED_OVER);
        timeLbl.setPreferredSize(new Dimension(65,20));
        timeLbl.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(numLbl, BorderLayout.WEST);
        row.add(infoLbl, BorderLayout.CENTER);
        row.add(timeLbl, BorderLayout.EAST);
        return row;
    }

    private void updateTabCounts() {
        tabbedPane.setTitleAt(1, "  Preparing (" + prepOrders.size() + ")  ");
        tabbedPane.setTitleAt(2, "  Order Ready (" + serveOrders.size() + ")  ");
        tabbedPane.setTitleAt(3, "  Delivered (" + doneOrders.size() + ")  ");
    }

    // ════════════════════════════════════════════════════════════════════════
    // Live timer tick
    // ════════════════════════════════════════════════════════════════════════
    private void startTimer() {
        javax.swing.Timer t = new javax.swing.Timer(1000, e -> tickTimers());
        t.start();
    }

    private void tickTimers() {
        // Prep panel timers
        for (Component c : prepPanel.getComponents()) {
            if (c instanceof JPanel) updateTimerLabel((JPanel)c);
        }
        // Serve panel timers
        for (Component c : readyPanel.getComponents()) {
            if (c instanceof JPanel) updateTimerLabel((JPanel)c);
        }
    }

    private void updateTimerLabel(JPanel card) {
        // Find header panel → find timer label by name prefix
        for (Component h : card.getComponents()) {
            if (!(h instanceof JPanel)) continue;
            for (Component inner : ((JPanel)h).getComponents()) {
                if (inner instanceof JLabel) {
                    JLabel lbl = (JLabel) inner;
                    String name = lbl.getName();
                    if (name != null && name.startsWith("timer_")) {
                        int id = Integer.parseInt(name.substring(6));
                        Order o = findOrderById(id);
                        if (o != null) {
                            lbl.setText(o.elapsedStr());
                        }
                    }
                }
            }
        }
    }

    private Order findOrderById(int id) {
        for (Order o : prepOrders)  if (o.id == id) return o;
        for (Order o : serveOrders) if (o.id == id) return o;
        for (Order o : doneOrders)  if (o.id == id) return o;
        return null;
    }

    // ════════════════════════════════════════════════════════════════════════
    // Helpers
    // ════════════════════════════════════════════════════════════════════════
    private JPanel roundCard(String title) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(0,0,0,0)));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(250,250,250));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BORDER_CLR),
            new EmptyBorder(9,14,9,14)));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLbl.setForeground(TEXT_DARK);
        header.add(titleLbl);
        card.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(BG_WHITE);
        body.setBorder(new EmptyBorder(10,12,10,12));
        card.add(body, BorderLayout.CENTER);

        return card;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        l.setForeground(TEXT_GRAY);
        return l;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 10));
        l.setForeground(TEXT_GRAY);
        l.setBorder(new EmptyBorder(6,0,3,0));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        return l;
    }

    private JButton smallButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));
        b.setBackground(new Color(245,245,245));
        b.setForeground(TEXT_DARK);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(5,10,5,10)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private String fmtSec(long s) {
        long m = s / 60; long sec = s % 60;
        return m > 0 ? m + "m " + sec + "s" : sec + "s";
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 939, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 633, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(OrderSystem.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(OrderSystem.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(OrderSystem.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(OrderSystem.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
//        java.awt.EventQueue.invokeLater(new Runnable() {
//            public void run() {
//                new OrderSystem().setVisible(true);
//            }
//        });
    try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            SwingUtilities.invokeLater(() -> new OrderSystem().setVisible(true));
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
