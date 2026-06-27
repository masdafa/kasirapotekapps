package com.kasirapotek.ui.panel;

import com.kasirapotek.model.Medicine;
import com.kasirapotek.model.Transaction;
import com.kasirapotek.service.MedicineService;
import com.kasirapotek.service.TransactionService;
import com.kasirapotek.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardPanel extends JPanel {

    private JLabel salesValueLabel;
    private JLabel txCountLabel;
    private JLabel medicineCountLabel;
    private JLabel lowStockCountLabel;
    private JLabel expiryCountLabel;
    private JLabel inventoryValueLabel;
    private DefaultTableModel recentTxModel;
    private DefaultTableModel lowStockModel;
    private SalesChartPanel chartPanel;

    private final MedicineService medicineService       = new MedicineService();
    private final TransactionService transactionService = new TransactionService();

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        initComponents();
    }

    private void initComponents() {
        // Title
        JLabel title = new JLabel("Dashboard");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new BorderLayout(0, 16));
        mainContent.setBackground(AppTheme.BG_MAIN);

        // ── Row 1: 6 summary cards ───────────────────────────────────────────
        JPanel cardsRow = new JPanel(new GridLayout(1, 6, 12, 0));
        cardsRow.setBackground(AppTheme.BG_MAIN);
        cardsRow.setPreferredSize(new Dimension(0, 110));

        salesValueLabel    = new JLabel("Rp 0");
        txCountLabel       = new JLabel("0");
        medicineCountLabel = new JLabel("0");
        lowStockCountLabel = new JLabel("0");
        expiryCountLabel   = new JLabel("0");
        inventoryValueLabel = new JLabel("Rp 0");

        cardsRow.add(createSummaryCard("Rp", "Penjualan Hari Ini", salesValueLabel, AppTheme.PRIMARY));
        cardsRow.add(createSummaryCard("Tx", "Transaksi Hari Ini", txCountLabel, AppTheme.SUCCESS));
        cardsRow.add(createSummaryCard("+", "Total Jenis Obat", medicineCountLabel, new Color(147, 51, 234)));
        cardsRow.add(createSummaryCard("!", "Stok Rendah", lowStockCountLabel, AppTheme.DANGER));
        cardsRow.add(createSummaryCard("Exp", "Segera Kadaluarsa", expiryCountLabel, AppTheme.WARNING));
        cardsRow.add(createSummaryCard("Inv", "Nilai Inventory", inventoryValueLabel, new Color(6, 182, 212)));

        mainContent.add(cardsRow, BorderLayout.NORTH);

        // ── Row 2: chart + tables ────────────────────────────────────────────
        JPanel midRow = new JPanel(new GridLayout(1, 3, 12, 0));
        midRow.setBackground(AppTheme.BG_MAIN);

        // Mini chart
        chartPanel = new SalesChartPanel();
        JPanel chartCard = AppTheme.createCard();
        chartCard.setLayout(new BorderLayout(0, 10));
        JLabel chartTitle = new JLabel("Penjualan 7 Hari Terakhir");
        chartTitle.setFont(AppTheme.FONT_SUBTITLE);
        chartTitle.setForeground(AppTheme.TEXT_PRIMARY);
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(chartPanel, BorderLayout.CENTER);

        // Recent transactions table
        recentTxModel = new DefaultTableModel(new String[]{"No. Invoice", "Tanggal", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable recentTxTable = new JTable(recentTxModel);
        styleTable(recentTxTable);
        JPanel recentTxPanel = createTableCard("Transaksi Terakhir", recentTxTable);

        // Low stock table
        lowStockModel = new DefaultTableModel(new String[]{"Nama Obat", "Stok", "Satuan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable lowStockTable = new JTable(lowStockModel);
        styleTable(lowStockTable);
        JPanel lowStockPanel = createTableCard("Peringatan Stok Rendah", lowStockTable);

        midRow.add(chartCard);
        midRow.add(recentTxPanel);
        midRow.add(lowStockPanel);

        mainContent.add(midRow, BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createSummaryCard(String icon, String label, JLabel valueLabel, Color accentColor) {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Colored pill badge with abbreviation text
        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        iconLbl.setForeground(Color.WHITE);
        iconLbl.setBackground(accentColor);
        iconLbl.setOpaque(true);
        iconLbl.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        iconLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(AppTheme.FONT_SMALL);
        labelLbl.setForeground(AppTheme.TEXT_SECONDARY);
        labelLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Bottom accent bar
        JPanel bar = new JPanel();
        bar.setBackground(accentColor);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 3));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(iconLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(labelLbl);
        card.add(Box.createVerticalGlue());
        card.add(bar);
        return card;
    }

    private JPanel createTableCard(String title, JTable table) {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BorderLayout(0, 10));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(AppTheme.FONT_SUBTITLE);
        titleLbl.setForeground(AppTheme.TEXT_PRIMARY);
        card.add(titleLbl, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private void styleTable(JTable table) {
        table.setFont(AppTheme.FONT_BODY);
        table.setRowHeight(30);
        table.setGridColor(AppTheme.BORDER);
        table.setSelectionBackground(AppTheme.PRIMARY_LIGHT);
        table.setSelectionForeground(AppTheme.TEXT_PRIMARY);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(AppTheme.BG_MAIN);
        table.getTableHeader().setForeground(AppTheme.TEXT_SECONDARY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
    }

    public void refreshData() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private double todaySales;
            private int todayTxCount;
            private int totalMedicines;
            private List<Medicine> lowStockMedicines;
            private List<Medicine> expiringMedicines;
            private double inventoryValue;
            private List<Transaction> allTransactions;
            private Map<String, Double> weekSales;

            @Override
            protected Void doInBackground() {
                todaySales       = transactionService.getTodaySales();
                todayTxCount     = transactionService.getTodayTransactionCount();
                totalMedicines   = medicineService.getTotalMedicineCount();
                lowStockMedicines = medicineService.getLowStockMedicines();
                expiringMedicines = medicineService.getExpiringSoonMedicines(30);
                inventoryValue   = medicineService.getTotalInventoryValue();
                allTransactions  = transactionService.getAllTransactions();
                weekSales        = buildWeekSalesMap();
                return null;
            }

            private Map<String, Double> buildWeekSalesMap() {
                Map<String, Double> map = new LinkedHashMap<>();
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                DateTimeFormatter disp = DateTimeFormatter.ofPattern("dd/MM");
                LocalDate today = LocalDate.now();
                for (int i = 6; i >= 0; i--) {
                    String dayKey = today.minusDays(i).format(disp);
                    map.put(dayKey, 0.0);
                }
                for (Transaction tx : allTransactions) {
                    try {
                        String dateStr = tx.getTransactionDate();
                        if (dateStr == null) continue;
                        LocalDate txDate = LocalDate.parse(dateStr.substring(0, 10), fmt);
                        long daysAgo = java.time.temporal.ChronoUnit.DAYS.between(txDate, today);
                        if (daysAgo >= 0 && daysAgo <= 6) {
                            String key = txDate.format(disp);
                            map.merge(key, tx.getTotalAmount(), Double::sum);
                        }
                    } catch (Exception ignored) {}
                }
                return map;
            }

            @Override
            protected void done() {
                salesValueLabel.setText(AppTheme.formatRupiah(todaySales));
                txCountLabel.setText(String.valueOf(todayTxCount));
                medicineCountLabel.setText(String.valueOf(totalMedicines));
                lowStockCountLabel.setText(String.valueOf(lowStockMedicines.size()));
                expiryCountLabel.setText(String.valueOf(expiringMedicines.size()));

                // Format inventory value compactly
                String invStr;
                if (inventoryValue >= 1_000_000) {
                    invStr = String.format("Rp %.1fJt", inventoryValue / 1_000_000);
                } else {
                    invStr = AppTheme.formatRupiah(inventoryValue);
                }
                inventoryValueLabel.setText(invStr);

                // Recent transactions (up to 8)
                recentTxModel.setRowCount(0);
                int limit = Math.min(allTransactions.size(), 8);
                for (int i = 0; i < limit; i++) {
                    Transaction tx = allTransactions.get(i);
                    recentTxModel.addRow(new Object[]{
                            tx.getInvoiceNumber(),
                            tx.getTransactionDate() != null ? tx.getTransactionDate().substring(0, 10) : "-",
                            AppTheme.formatRupiah(tx.getTotalAmount())
                    });
                }

                // Low stock medicines
                lowStockModel.setRowCount(0);
                for (Medicine med : lowStockMedicines) {
                    lowStockModel.addRow(new Object[]{med.getName(), med.getStock(), med.getUnit()});
                }

                // Update chart
                if (weekSales != null) chartPanel.setData(weekSales);
            }
        };
        worker.execute();
    }

    // ─── Inner class: simple bar chart ────────────────────────────────────────
    static class SalesChartPanel extends JPanel {
        private Map<String, Double> data = new LinkedHashMap<>();
        private static final Color BAR_COLOR   = new Color(37, 99, 235);
        private static final Color BAR_HOVER   = new Color(59, 130, 246);
        private static final Color GRID_COLOR  = new Color(226, 232, 240);
        private int hoveredBar = -1;

        SalesChartPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(0, 180));
            addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                @Override
                public void mouseMoved(java.awt.event.MouseEvent e) {
                    if (data.isEmpty()) return;
                    int barCount = data.size();
                    int padL = 10, padR = 10;
                    int w = getWidth() - padL - padR;
                    int barWidth = w / barCount;
                    int idx = (e.getX() - padL) / barWidth;
                    if (idx != hoveredBar) {
                        hoveredBar = idx;
                        repaint();
                    }
                }
            });
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hoveredBar = -1;
                    repaint();
                }
            });
        }

        void setData(Map<String, Double> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null || data.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int padL = 8, padR = 8, padT = 16, padB = 28;
            int chartW = w - padL - padR;
            int chartH = h - padT - padB;

            // Max value for scaling
            double maxVal = data.values().stream().mapToDouble(v -> v).max().orElse(1);
            if (maxVal == 0) maxVal = 1;

            // Draw horizontal grid lines
            g2.setColor(GRID_COLOR);
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 0f,
                    new float[]{4f, 4f}, 0f));
            for (int i = 0; i <= 4; i++) {
                int y = padT + (chartH * i / 4);
                g2.drawLine(padL, y, w - padR, y);
            }
            g2.setStroke(new BasicStroke(1f));

            // Draw bars
            List<String> keys = new ArrayList<>(data.keySet());
            int barCount = keys.size();
            int totalBarW = chartW / barCount;
            int barW = (int) (totalBarW * 0.6);
            int barGap = (totalBarW - barW) / 2;

            for (int i = 0; i < barCount; i++) {
                String key = keys.get(i);
                double val = data.get(key);
                int barH = (int) (chartH * val / maxVal);
                int x = padL + i * totalBarW + barGap;
                int y = padT + chartH - barH;

                // Draw bar with rounded top
                boolean hovered = (i == hoveredBar);
                Color barColor = hovered ? BAR_HOVER : BAR_COLOR;

                // Gradient fill
                GradientPaint gp = new GradientPaint(x, y, barColor.brighter(),
                        x, y + barH, barColor);
                g2.setPaint(gp);
                g2.fillRoundRect(x, y, barW, barH, 6, 6);

                // Hover tooltip
                if (hovered && val > 0) {
                    String valStr = val >= 1_000_000
                            ? String.format("%.1fJt", val / 1_000_000)
                            : String.format("%,.0f", val);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.setColor(AppTheme.TEXT_PRIMARY);
                    FontMetrics fm = g2.getFontMetrics();
                    int tw = fm.stringWidth(valStr);
                    g2.drawString(valStr, x + barW / 2 - tw / 2, y - 3);
                }

                // X-axis label
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                g2.setColor(AppTheme.TEXT_SECONDARY);
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(key);
                g2.drawString(key, x + barW / 2 - tw / 2, h - padB + 14);
            }
        }
    }
}
