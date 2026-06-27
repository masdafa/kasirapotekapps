package com.kasirapotek.ui.panel;

import com.kasirapotek.model.Transaction;
import com.kasirapotek.model.TransactionItem;
import com.kasirapotek.service.TransactionService;
import com.kasirapotek.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class HistoryPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField startDateField;
    private JTextField endDateField;
    private final TransactionService transactionService = new TransactionService();
    private List<Transaction> currentTransactions;

    public HistoryPanel() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        initComponents();
    }

    private void initComponents() {
        // Top bar
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(AppTheme.BG_MAIN);
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("\uD83D\uDCCB Riwayat Transaksi");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setBackground(AppTheme.BG_MAIN);

        JLabel fromLabel = new JLabel("Dari:");
        fromLabel.setFont(AppTheme.FONT_BODY);
        startDateField = new JTextField(10);
        startDateField.setFont(AppTheme.FONT_BODY);
        startDateField.setPreferredSize(new Dimension(120, 35));
        startDateField.putClientProperty("JTextField.placeholderText", "yyyy-MM-dd");

        JLabel toLabel = new JLabel("Sampai:");
        toLabel.setFont(AppTheme.FONT_BODY);
        endDateField = new JTextField(10);
        endDateField.setFont(AppTheme.FONT_BODY);
        endDateField.setPreferredSize(new Dimension(120, 35));
        endDateField.putClientProperty("JTextField.placeholderText", "yyyy-MM-dd");

        JButton filterBtn = AppTheme.createPrimaryButton("Filter");
        filterBtn.addActionListener(e -> filterByDate());

        JButton resetBtn = AppTheme.createOutlineButton("Semua");
        resetBtn.addActionListener(e -> {
            startDateField.setText("");
            endDateField.setText("");
            refreshData();
        });

        filterPanel.add(fromLabel);
        filterPanel.add(startDateField);
        filterPanel.add(toLabel);
        filterPanel.add(endDateField);
        filterPanel.add(filterBtn);
        filterPanel.add(resetBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(filterPanel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"No", "No. Invoice", "Kasir", "Tanggal", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        styleTable();

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetail();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel tableCard = AppTheme.createCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
    }

    private void styleTable() {
        table.setFont(AppTheme.FONT_BODY);
        table.setRowHeight(32);
        table.setGridColor(AppTheme.BORDER);
        table.setSelectionBackground(AppTheme.PRIMARY_LIGHT);
        table.setSelectionForeground(AppTheme.TEXT_PRIMARY);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(AppTheme.BG_MAIN);
        table.getTableHeader().setForeground(AppTheme.TEXT_SECONDARY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
    }

    private void filterByDate() {
        String startStr = startDateField.getText().trim();
        String endStr = endDateField.getText().trim();

        if (startStr.isEmpty() || endStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan tanggal awal dan akhir.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            LocalDateTime start = LocalDate.parse(startStr, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
            LocalDateTime end = LocalDate.parse(endStr, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atTime(23, 59, 59);

            SwingWorker<List<Transaction>, Void> worker = new SwingWorker<>() {
                @Override
                protected List<Transaction> doInBackground() {
                    DateTimeFormatter dbFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    return transactionService.getTransactionsByDateRange(start.format(dbFmt), end.format(dbFmt));
                }

                @Override
                protected void done() {
                    try {
                        currentTransactions = get();
                        populateTable();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-MM-dd.", "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void populateTable() {
        tableModel.setRowCount(0);
        if (currentTransactions == null) return;
        int no = 1;
        for (Transaction tx : currentTransactions) {
            tableModel.addRow(new Object[]{
                    no++,
                    tx.getInvoiceNumber(),
                    tx.getUserName(),
                    tx.getTransactionDate(),
                    AppTheme.formatRupiah(tx.getTotalAmount())
            });
        }
    }

    private void showDetail() {
        int row = table.getSelectedRow();
        if (row < 0 || currentTransactions == null) return;

        Transaction tx = currentTransactions.get(row);

        // Try to load full transaction with items
        Transaction fullTx = transactionService.getTransactionById(tx.getId());
        if (fullTx == null) fullTx = tx;

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Detail Transaksi", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(520, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header info
        JPanel headerPanel = new JPanel(new GridLayout(3, 2, 8, 4));
        headerPanel.setBackground(Color.WHITE);

        addInfoLabel(headerPanel, "No. Invoice:", fullTx.getInvoiceNumber());
        addInfoLabel(headerPanel, "Kasir:", fullTx.getUserName());
        addInfoLabel(headerPanel, "Tanggal:", fullTx.getTransactionDate() != null ? fullTx.getTransactionDate() : "-");

        // Items table
        DefaultTableModel itemsModel = new DefaultTableModel(new String[]{"No", "Nama Obat", "Harga", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        if (fullTx.getItems() != null) {
            int no = 1;
            for (TransactionItem item : fullTx.getItems()) {
                itemsModel.addRow(new Object[]{
                        no++,
                        item.getMedicineName(),
                        AppTheme.formatRupiah(item.getPrice()),
                        item.getQuantity(),
                        AppTheme.formatRupiah(item.getSubtotal())
                });
            }
        }

        JTable itemsTable = new JTable(itemsModel);
        itemsTable.setFont(AppTheme.FONT_BODY);
        itemsTable.setRowHeight(28);
        itemsTable.setGridColor(AppTheme.BORDER);
        itemsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane itemsScroll = new JScrollPane(itemsTable);
        itemsScroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        // Summary
        JPanel summaryPanel = new JPanel(new GridLayout(3, 2, 8, 4));
        summaryPanel.setBackground(new Color(248, 250, 252));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        addSummaryLabel(summaryPanel, "Total:", AppTheme.formatRupiah(fullTx.getTotalAmount()), AppTheme.TEXT_PRIMARY);
        addSummaryLabel(summaryPanel, "Bayar:", AppTheme.formatRupiah(fullTx.getPaymentAmount()), AppTheme.TEXT_PRIMARY);
        addSummaryLabel(summaryPanel, "Kembalian:", AppTheme.formatRupiah(fullTx.getChangeAmount()), AppTheme.SUCCESS);

        // Close button
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(Color.WHITE);
        JButton closeBtn = AppTheme.createOutlineButton("Tutup");
        closeBtn.addActionListener(e -> dialog.dispose());
        btnPanel.add(closeBtn);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 10));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(summaryPanel, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(itemsScroll, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void addInfoLabel(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_BODY);
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 13));
        val.setForeground(AppTheme.TEXT_PRIMARY);
        panel.add(lbl);
        panel.add(val);
    }

    private void addSummaryLabel(JPanel panel, String label, String value, Color valueColor) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 13));
        val.setForeground(valueColor);
        val.setHorizontalAlignment(SwingConstants.RIGHT);
        panel.add(lbl);
        panel.add(val);
    }

    public void refreshData() {
        SwingWorker<List<Transaction>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Transaction> doInBackground() {
                return transactionService.getAllTransactions();
            }

            @Override
            protected void done() {
                try {
                    currentTransactions = get();
                    populateTable();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
