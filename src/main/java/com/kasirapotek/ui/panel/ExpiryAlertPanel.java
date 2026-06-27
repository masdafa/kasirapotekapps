package com.kasirapotek.ui.panel;

import com.kasirapotek.model.Medicine;
import com.kasirapotek.service.MedicineService;
import com.kasirapotek.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ExpiryAlertPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterCombo;
    private JLabel countLabel;
    private JLabel expiredLabel;
    private JLabel soon30Label;
    private JLabel soon90Label;
    private List<Medicine> currentList;

    private final MedicineService medicineService = new MedicineService();

    public ExpiryAlertPanel() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        initComponents();
    }

    private void initComponents() {
        // ── Top bar ──────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(AppTheme.BG_MAIN);
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("Monitor Kadaluarsa");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBar.setBackground(AppTheme.BG_MAIN);

        JLabel filterLabel = new JLabel("Tampilkan:");
        filterLabel.setFont(AppTheme.FONT_BODY);
        filterLabel.setForeground(AppTheme.TEXT_SECONDARY);

        filterCombo = new JComboBox<>(new String[]{
                "Semua (termasuk expired)",
                "Sudah Kadaluarsa",
                "< 30 hari",
                "< 90 hari",
                "< 180 hari"
        });
        filterCombo.setFont(AppTheme.FONT_BODY);
        filterCombo.setPreferredSize(new Dimension(200, 35));
        filterCombo.addActionListener(e -> refreshData());

        JButton exportBtn = AppTheme.createOutlineButton("Export CSV");
        exportBtn.addActionListener(e -> exportCSV());

        JButton refreshBtn = AppTheme.createPrimaryButton("Refresh");
        refreshBtn.addActionListener(e -> refreshData());

        rightBar.add(filterLabel);
        rightBar.add(filterCombo);
        rightBar.add(exportBtn);
        rightBar.add(refreshBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ── Summary cards ────────────────────────────────────────────────────
        JPanel mainContent = new JPanel(new BorderLayout(0, 16));
        mainContent.setBackground(AppTheme.BG_MAIN);

        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        cardsRow.setBackground(AppTheme.BG_MAIN);
        cardsRow.setPreferredSize(new Dimension(0, 110));

        expiredLabel  = new JLabel("0");
        soon30Label   = new JLabel("0");
        soon90Label   = new JLabel("0");

        cardsRow.add(createCard("EXP", "Sudah Kadaluarsa", expiredLabel,  AppTheme.DANGER));
        cardsRow.add(createCard("30d", "< 30 Hari",        soon30Label,   AppTheme.WARNING));
        cardsRow.add(createCard("90d", "< 90 Hari",        soon90Label,   new Color(99, 102, 241)));

        mainContent.add(cardsRow, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(
                new String[]{"No", "Kode", "Nama Obat", "Kategori", "Stok", "Satuan",
                             "Tgl Kadaluarsa", "Status", "Sisa Hari"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        styleTable();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel tableCard = AppTheme.createCard();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setBackground(Color.WHITE);
        countLabel = new JLabel("Memuat data...");
        countLabel.setFont(AppTheme.FONT_SUBTITLE);
        countLabel.setForeground(AppTheme.TEXT_PRIMARY);
        tableHeader.add(countLabel, BorderLayout.WEST);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        mainContent.add(tableCard, BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createCard(String icon, String label, JLabel valueLabel, Color accent) {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(AppTheme.FONT_BIG_NUMBER);
        valueLabel.setForeground(accent);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_SMALL);
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(iconLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(lbl);
        return card;
    }

    private void styleTable() {
        table.setFont(AppTheme.FONT_BODY);
        table.setRowHeight(32);
        table.setGridColor(AppTheme.BORDER);
        table.setSelectionBackground(AppTheme.PRIMARY_LIGHT);
        table.setSelectionForeground(AppTheme.TEXT_PRIMARY);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(AppTheme.BG_MAIN);
        table.getTableHeader().setForeground(AppTheme.TEXT_SECONDARY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(60);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setPreferredWidth(110);
        table.getColumnModel().getColumn(8).setPreferredWidth(80);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(8).setCellRenderer(centerRenderer);

        // Color-coded renderer for Status & Sisa Hari columns
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    String status = "";
                    if (tableModel.getRowCount() > row) {
                        Object sv = tableModel.getValueAt(row, 7);
                        status = sv != null ? sv.toString() : "";
                    }
                    Color rowBg;
                    if (status.contains("EXPIRED")) {
                        rowBg = new Color(254, 226, 226);
                    } else if (status.contains("30")) {
                        rowBg = new Color(254, 243, 199);
                    } else if (status.contains("90")) {
                        rowBg = new Color(237, 233, 254);
                    } else {
                        rowBg = row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252);
                    }
                    c.setBackground(rowBg);
                }
                // Alignment
                if (col == 0 || col == 4 || col == 8) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        });
    }

    public void refreshData() {
        int filterDays;
        String sel = (String) filterCombo.getSelectedItem();
        if (sel == null) sel = "Semua (termasuk expired)";

        switch (sel) {
            case "Sudah Kadaluarsa"         -> filterDays = -1; // special: only expired
            case "< 30 hari"               -> filterDays = 30;
            case "< 90 hari"               -> filterDays = 90;
            case "< 180 hari"              -> filterDays = 180;
            default                         -> filterDays = 36500; // ~100 years = all
        }

        final int days = filterDays;

        SwingWorker<List<Medicine>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Medicine> doInBackground() {
                // Fetch medicines expiring within 100 years (get all with expiry dates)
                return medicineService.getExpiringSoonMedicines(36500);
            }

            @Override
            protected void done() {
                try {
                    List<Medicine> allExpiring = get();
                    LocalDate today = LocalDate.now();
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                    int expiredCount = 0, soon30 = 0, soon90 = 0;

                    for (Medicine m : allExpiring) {
                        if (m.getExpiryDate() == null || m.getExpiryDate().isEmpty()) continue;
                        try {
                            LocalDate expiry = LocalDate.parse(m.getExpiryDate(), fmt);
                            long daysLeft = ChronoUnit.DAYS.between(today, expiry);
                            if (daysLeft < 0)        expiredCount++;
                            else if (daysLeft <= 30)  soon30++;
                            else if (daysLeft <= 90)  soon90++;
                        } catch (Exception ignored) {}
                    }

                    expiredLabel.setText(String.valueOf(expiredCount));
                    soon30Label.setText(String.valueOf(soon30));
                    soon90Label.setText(String.valueOf(soon90));

                    // Filter table
                    tableModel.setRowCount(0);
                    int no = 1;
                    for (Medicine m : allExpiring) {
                        if (m.getExpiryDate() == null || m.getExpiryDate().isEmpty()) continue;
                        try {
                            LocalDate expiry = LocalDate.parse(m.getExpiryDate(), fmt);
                            long daysLeft = ChronoUnit.DAYS.between(today, expiry);

                            boolean include;
                            if (days == -1) {
                                include = daysLeft < 0;
                            } else {
                                include = daysLeft <= days;
                            }
                            if (!include) continue;

                            String status;
                            if (daysLeft < 0) {
                                status = "EXPIRED (" + Math.abs(daysLeft) + " hari lalu)";
                            } else if (daysLeft <= 30) {
                                status = "Kritis < 30 hari";
                            } else if (daysLeft <= 90) {
                                status = "Perhatian < 90 hari";
                            } else {
                                status = "Aman";
                            }

                            tableModel.addRow(new Object[]{
                                    no++,
                                    m.getCode(),
                                    m.getName(),
                                    m.getCategory(),
                                    m.getStock(),
                                    m.getUnit(),
                                    m.getExpiryDate(),
                                    status,
                                    daysLeft < 0 ? "EXPIRED" : String.valueOf(daysLeft)
                            });
                        } catch (Exception ignored) {}
                    }

                    countLabel.setText("Ditemukan " + tableModel.getRowCount() + " item");
                    currentList = allExpiring;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void exportCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan Kadaluarsa");
        chooser.setSelectedFile(new java.io.File("laporan_kadaluarsa.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
                fw.write("No,Kode,Nama Obat,Kategori,Stok,Satuan,Tgl Kadaluarsa,Status,Sisa Hari\n");
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    fw.write(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                            tableModel.getValueAt(i, 0), tableModel.getValueAt(i, 1),
                            tableModel.getValueAt(i, 2), tableModel.getValueAt(i, 3),
                            tableModel.getValueAt(i, 4), tableModel.getValueAt(i, 5),
                            tableModel.getValueAt(i, 6), tableModel.getValueAt(i, 7),
                            tableModel.getValueAt(i, 8)));
                }
                JOptionPane.showMessageDialog(this, "Laporan berhasil disimpan!", "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
