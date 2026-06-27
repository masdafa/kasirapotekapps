package com.kasirapotek.ui.panel;

import com.kasirapotek.model.Transaction;
import com.kasirapotek.service.TransactionService;
import com.kasirapotek.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ReportPanel extends JPanel {

    private JTextField startDateField;
    private JTextField endDateField;
    private JLabel revenueLabel;
    private JLabel txCountLabel;
    private DefaultTableModel tableModel;
    private JTable table;

    private final TransactionService transactionService = new TransactionService();
    private LocalDateTime currentStart;
    private LocalDateTime currentEnd;

    public ReportPanel() {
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

        JLabel title = new JLabel("\uD83D\uDCC8 Laporan Penjualan");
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

        JButton showBtn = AppTheme.createPrimaryButton("Tampilkan");
        showBtn.addActionListener(e -> loadReport());

        filterPanel.add(fromLabel);
        filterPanel.add(startDateField);
        filterPanel.add(toLabel);
        filterPanel.add(endDateField);
        filterPanel.add(showBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(filterPanel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Main content
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(AppTheme.BG_MAIN);

        // Summary cards
        JPanel cardsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        cardsRow.setBackground(AppTheme.BG_MAIN);
        cardsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        cardsRow.setPreferredSize(new Dimension(0, 120));

        revenueLabel = new JLabel("Rp 0");
        txCountLabel = new JLabel("0");

        cardsRow.add(createSummaryCard("\uD83D\uDCB0", "Total Pendapatan", revenueLabel, AppTheme.PRIMARY));
        cardsRow.add(createSummaryCard("\uD83D\uDED2", "Jumlah Transaksi", txCountLabel, AppTheme.SUCCESS));

        content.add(cardsRow, BorderLayout.NORTH);

        // Top selling table
        JPanel tableSection = AppTheme.createCard();
        tableSection.setLayout(new BorderLayout(0, 10));

        JLabel tableTitle = new JLabel("Obat Terlaris");
        tableTitle.setFont(AppTheme.FONT_SUBTITLE);
        tableTitle.setForeground(AppTheme.TEXT_PRIMARY);

        tableModel = new DefaultTableModel(new String[]{"No", "Nama Obat", "Jumlah Terjual", "Total Pendapatan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        styleTable();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        // Export button
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        bottomBar.setBackground(Color.WHITE);
        JButton exportBtn = AppTheme.createOutlineButton("\uD83D\uDCC4 Export CSV");
        exportBtn.addActionListener(e -> exportCSV());
        bottomBar.add(exportBtn);

        tableSection.add(tableTitle, BorderLayout.NORTH);
        tableSection.add(scrollPane, BorderLayout.CENTER);
        tableSection.add(bottomBar, BorderLayout.SOUTH);

        content.add(tableSection, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    private JPanel createSummaryCard(String icon, String label, JLabel valueLabel, Color accentColor) {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        iconLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(AppTheme.FONT_BIG_NUMBER);
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(AppTheme.FONT_SMALL);
        labelLbl.setForeground(AppTheme.TEXT_SECONDARY);
        labelLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(iconLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(labelLbl);

        return card;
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

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
    }

    private void loadReport() {
        String startStr = startDateField.getText().trim();
        String endStr = endDateField.getText().trim();

        if (startStr.isEmpty() || endStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan tanggal awal dan akhir.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            currentStart = LocalDate.parse(startStr, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
            currentEnd = LocalDate.parse(endStr, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atTime(23, 59, 59);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-MM-dd.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private List<Transaction> transactions;
            private List<Object[]> topSelling;

            @Override
            protected Void doInBackground() {
                DateTimeFormatter dbFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                transactions = transactionService.getTransactionsByDateRange(currentStart.format(dbFmt), currentEnd.format(dbFmt));
                topSelling = transactionService.getTopSellingMedicines(currentStart.format(dbFmt), currentEnd.format(dbFmt), 20);
                return null;
            }

            @Override
            protected void done() {
                // Calculate totals
                double totalRevenue = 0;
                if (transactions != null) {
                    for (Transaction tx : transactions) {
                        totalRevenue += tx.getTotalAmount();
                    }
                }

                revenueLabel.setText(AppTheme.formatRupiah(totalRevenue));
                txCountLabel.setText(String.valueOf(transactions != null ? transactions.size() : 0));

                // Populate top selling table
                tableModel.setRowCount(0);
                if (topSelling != null) {
                    int no = 1;
                    for (Object[] item : topSelling) {
                        tableModel.addRow(new Object[]{
                                no++,
                                item[0], // medicineName
                                item[1], // totalQuantity
                                AppTheme.formatRupiah(((Number) item[2]).doubleValue()) // totalRevenue
                        });
                    }
                }
            }
        };
        worker.execute();
    }

    private void exportCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan CSV");
        fileChooser.setSelectedFile(new java.io.File("laporan_penjualan.csv"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try (FileWriter writer = new FileWriter(fileChooser.getSelectedFile())) {
                // Header
                writer.write("No,Nama Obat,Jumlah Terjual,Total Pendapatan\n");

                // Data
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    writer.write(String.format("%s,\"%s\",%s,\"%s\"\n",
                            tableModel.getValueAt(i, 0),
                            tableModel.getValueAt(i, 1),
                            tableModel.getValueAt(i, 2),
                            tableModel.getValueAt(i, 3)));
                }

                JOptionPane.showMessageDialog(this,
                        "Laporan berhasil disimpan ke:\n" + fileChooser.getSelectedFile().getAbsolutePath(),
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan file: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshData() {
        // Reset to default state
        revenueLabel.setText("Rp 0");
        txCountLabel.setText("0");
        tableModel.setRowCount(0);
    }
}
