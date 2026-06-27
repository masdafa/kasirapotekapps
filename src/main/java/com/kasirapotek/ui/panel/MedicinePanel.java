package com.kasirapotek.ui.panel;

import com.kasirapotek.model.Medicine;
 import com.kasirapotek.model.StockAdjustment;
import com.kasirapotek.service.AuthService;
import com.kasirapotek.service.MedicineService;
import com.kasirapotek.service.StockAdjustmentService;
import com.kasirapotek.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class MedicinePanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private final MedicineService medicineService          = new MedicineService();
    private final StockAdjustmentService adjustmentService = new StockAdjustmentService();
    private List<Medicine> allMedicines;

    private static final String[] CATEGORIES = {"Obat Bebas", "Obat Keras", "Obat Herbal", "Vitamin", "Alat Kesehatan", "Lainnya"};
    private static final String[] UNITS = {"pcs", "strip", "box", "botol", "tube", "sachet"};

    public MedicinePanel() {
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

        JLabel title = new JLabel("\uD83D\uDC8A Data Obat");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBar.setBackground(AppTheme.BG_MAIN);

        searchField = new JTextField(20);
        searchField.setFont(AppTheme.FONT_BODY);
        searchField.setPreferredSize(new Dimension(220, 35));
        searchField.putClientProperty("JTextField.placeholderText", "Cari obat...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterTable(); }
            public void removeUpdate(DocumentEvent e) { filterTable(); }
            public void changedUpdate(DocumentEvent e) { filterTable(); }
        });

        JButton addBtn = AppTheme.createPrimaryButton("+ Tambah Obat");
        addBtn.addActionListener(e -> showMedicineDialog(null));

        JButton editBtn = AppTheme.createOutlineButton("Edit");
        editBtn.addActionListener(e -> editSelected());

        JButton deleteBtn = AppTheme.createDangerButton("Hapus");
        deleteBtn.addActionListener(e -> deleteSelected());

        JButton stockBtn = AppTheme.createSuccessButton("Stok Opname");
        stockBtn.addActionListener(e -> showStockAdjustmentDialog());

        rightBar.add(searchField);
        rightBar.add(addBtn);
        rightBar.add(editBtn);
        rightBar.add(deleteBtn);
        rightBar.add(stockBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(
                new String[]{"No", "Kode", "Nama Obat", "Kategori", "Harga Beli", "Harga Jual", "Stok", "Satuan", "Kadaluarsa"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(tableModel);
        styleTable();

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelected();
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

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(40);   // No
        table.getColumnModel().getColumn(1).setPreferredWidth(80);   // Kode
        table.getColumnModel().getColumn(2).setPreferredWidth(180);  // Nama
        table.getColumnModel().getColumn(3).setPreferredWidth(100);  // Kategori
        table.getColumnModel().getColumn(4).setPreferredWidth(100);  // Harga Beli
        table.getColumnModel().getColumn(5).setPreferredWidth(100);  // Harga Jual
        table.getColumnModel().getColumn(6).setPreferredWidth(60);   // Stok
        table.getColumnModel().getColumn(7).setPreferredWidth(60);   // Satuan
        table.getColumnModel().getColumn(8).setPreferredWidth(100);  // Kadaluarsa

        // Right-align prices
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        // Center-align stock, no
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                // Re-apply alignment for price and center columns
                if (col == 4 || col == 5) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (col == 0 || col == 6) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        });
    }

    private void filterTable() {
        String keyword = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        if (allMedicines == null) return;
        int no = 1;
        for (Medicine med : allMedicines) {
            if (keyword.isEmpty()
                    || med.getName().toLowerCase().contains(keyword)
                    || med.getCode().toLowerCase().contains(keyword)
                    || med.getCategory().toLowerCase().contains(keyword)) {
                tableModel.addRow(new Object[]{
                        no++,
                        med.getCode(),
                        med.getName(),
                        med.getCategory(),
                        AppTheme.formatRupiah(med.getPurchasePrice()),
                        AppTheme.formatRupiah(med.getSellingPrice()),
                        med.getStock(),
                        med.getUnit(),
                        med.getExpiryDate() != null ? med.getExpiryDate() : "-"
                });
            }
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih obat yang ingin diedit.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String code = (String) tableModel.getValueAt(row, 1);
        Medicine med = allMedicines.stream().filter(m -> m.getCode().equals(code)).findFirst().orElse(null);
        if (med != null) {
            showMedicineDialog(med);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih obat yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String name = (String) tableModel.getValueAt(row, 2);
        String code = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus obat \"" + name + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            Medicine med = allMedicines.stream().filter(m -> m.getCode().equals(code)).findFirst().orElse(null);
            if (med != null) {
                medicineService.deleteMedicine(med.getId());
                refreshData();
                JOptionPane.showMessageDialog(this, "Obat berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void showMedicineDialog(Medicine existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Obat" : "Tambah Obat Baru",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(460, 580);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JTextField codeField = new JTextField(existing != null ? existing.getCode() : "");
        JTextField nameField = new JTextField(existing != null ? existing.getName() : "");
        JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);
        if (existing != null) categoryBox.setSelectedItem(existing.getCategory());
        JTextField purchasePriceField = new JTextField(existing != null ? String.valueOf((int) existing.getPurchasePrice()) : "");
        JTextField sellingPriceField = new JTextField(existing != null ? String.valueOf((int) existing.getSellingPrice()) : "");
        JTextField stockField = new JTextField(existing != null ? String.valueOf(existing.getStock()) : "");
        JComboBox<String> unitBox = new JComboBox<>(UNITS);
        if (existing != null) unitBox.setSelectedItem(existing.getUnit());
        JTextField expiryField = new JTextField(existing != null && existing.getExpiryDate() != null
                ? existing.getExpiryDate() : "");
        expiryField.putClientProperty("JTextField.placeholderText", "yyyy-MM-dd");
        JTextArea descArea = new JTextArea(existing != null && existing.getDescription() != null ? existing.getDescription() : "", 3, 20);
        descArea.setFont(AppTheme.FONT_BODY);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        int row = 0;
        gbc.gridy = row++; addFormField(panel, gbc, "Kode Obat", codeField);
        gbc.gridy = row++; addFormField(panel, gbc, "Nama Obat", nameField);
        gbc.gridy = row++; addFormField(panel, gbc, "Kategori", categoryBox);
        gbc.gridy = row++; addFormField(panel, gbc, "Harga Beli", purchasePriceField);
        gbc.gridy = row++; addFormField(panel, gbc, "Harga Jual", sellingPriceField);
        gbc.gridy = row++; addFormField(panel, gbc, "Stok", stockField);
        gbc.gridy = row++; addFormField(panel, gbc, "Satuan", unitBox);
        gbc.gridy = row++; addFormField(panel, gbc, "Tanggal Kadaluarsa", expiryField);
        gbc.gridy = row++;
        JLabel descLabel = new JLabel("Deskripsi");
        descLabel.setFont(AppTheme.FONT_BODY);
        descLabel.setForeground(AppTheme.TEXT_SECONDARY);
        panel.add(descLabel, gbc);
        gbc.gridy = row++;
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setPreferredSize(new Dimension(0, 60));
        panel.add(descScroll, gbc);

        // Buttons
        gbc.gridy = row++;
        gbc.insets = new Insets(16, 0, 0, 0);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(Color.WHITE);

        JButton cancelBtn = AppTheme.createOutlineButton("Batal");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = AppTheme.createPrimaryButton("Simpan");
        saveBtn.addActionListener(e -> {
            // Validate
            String code = codeField.getText().trim();
            String name = nameField.getText().trim();
            String purchaseStr = purchasePriceField.getText().trim();
            String sellingStr = sellingPriceField.getText().trim();
            String stockStr = stockField.getText().trim();
            String expiryStr = expiryField.getText().trim();

            if (code.isEmpty() || name.isEmpty() || purchaseStr.isEmpty() || sellingStr.isEmpty() || stockStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Kode, Nama, Harga Beli, Harga Jual, dan Stok wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double purchasePrice, sellingPrice;
            int stock;
            try {
                purchasePrice = Double.parseDouble(purchaseStr);
                sellingPrice = Double.parseDouble(sellingStr);
                stock = Integer.parseInt(stockStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Harga dan stok harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!expiryStr.isEmpty()) {
                try {
                    java.time.LocalDate.parse(expiryStr, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(dialog, "Format tanggal kadaluarsa harus yyyy-MM-dd.", "Validasi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            Medicine med = existing != null ? existing : new Medicine();
            med.setCode(code);
            med.setName(name);
            med.setCategory((String) categoryBox.getSelectedItem());
            med.setPurchasePrice(purchasePrice);
            med.setSellingPrice(sellingPrice);
            med.setStock(stock);
            med.setUnit((String) unitBox.getSelectedItem());
            med.setExpiryDate(expiryStr);
            med.setDescription(descArea.getText().trim());

            if (isEdit) {
                medicineService.updateMedicine(med);
            } else {
                medicineService.saveMedicine(med);
            }

            dialog.dispose();
            refreshData();
            JOptionPane.showMessageDialog(this, "Data obat berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        });

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        panel.add(btnPanel, gbc);

        dialog.setContentPane(new JScrollPane(panel));
        dialog.setVisible(true);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field) {
        int currentRow = gbc.gridy;
        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.FONT_BODY);
        label.setForeground(AppTheme.TEXT_SECONDARY);
        gbc.gridy = currentRow;
        gbc.insets = new Insets(8, 0, 2, 0);
        panel.add(label, gbc);
        gbc.gridy = currentRow + 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        if (field instanceof JTextField) {
            ((JTextField) field).setFont(AppTheme.FONT_BODY);
            field.setPreferredSize(new Dimension(0, 32));
        }
        panel.add(field, gbc);
        gbc.gridy = currentRow + 2;
    }

    public void refreshData() {
        SwingWorker<List<Medicine>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Medicine> doInBackground() {
                return medicineService.getAllMedicines();
            }

            @Override
            protected void done() {
                try {
                    allMedicines = get();
                    filterTable();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void showStockAdjustmentDialog() {
        // Prefer the selected row's medicine; otherwise let user pick
        Medicine preSelected = null;
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0 && allMedicines != null && selectedRow < allMedicines.size()) {
            String code = String.valueOf(tableModel.getValueAt(selectedRow, 1));
            preSelected = allMedicines.stream().filter(m -> m.getCode().equals(code)).findFirst().orElse(null);
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Penyesuaian Stok / Stok Opname", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.weightx = 1.0;

        // Obat combo
        JComboBox<Medicine> medCombo = new JComboBox<>(
                allMedicines != null ? allMedicines.toArray(new Medicine[0]) : new Medicine[0]);
        medCombo.setFont(AppTheme.FONT_BODY);
        if (preSelected != null) medCombo.setSelectedItem(preSelected);

        // Type combo
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{
                "TAMBAH  – Tambah stok masuk",
                "KURANG  – Kurangi stok",
                "OPNAME  – Set stok ke nilai baru"
        });
        typeCombo.setFont(AppTheme.FONT_BODY);

        // Qty field
        JTextField qtyField = new JTextField("0");
        qtyField.setFont(AppTheme.FONT_BODY);
        qtyField.setHorizontalAlignment(SwingConstants.RIGHT);

        // Reason
        JTextField reasonField = new JTextField();
        reasonField.setFont(AppTheme.FONT_BODY);
        reasonField.putClientProperty("JTextField.placeholderText", "Contoh: rusak, opname bulanan, dll.");

        // Preview label
        JLabel previewLabel = new JLabel(" ");
        previewLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        previewLabel.setForeground(AppTheme.PRIMARY);
        previewLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        previewLabel.setOpaque(true);
        previewLabel.setBackground(new Color(239, 246, 255));

        Runnable updatePreview = () -> {
            Medicine m = (Medicine) medCombo.getSelectedItem();
            if (m == null) return;
            String typeStr = (String) typeCombo.getSelectedItem();
            int qty = 0;
            try { qty = Integer.parseInt(qtyField.getText().trim()); } catch (NumberFormatException ignored) {}
            String type = typeStr != null && typeStr.startsWith("TAMBAH") ? "TAMBAH"
                    : typeStr != null && typeStr.startsWith("KURANG") ? "KURANG" : "OPNAME";
            int current = m.getStock();
            int after;
            String sign;
            if ("TAMBAH".equals(type)) { after = current + qty; sign = "+"; }
            else if ("KURANG".equals(type)) { after = Math.max(0, current - qty); sign = "-"; }
            else { after = qty; sign = "→"; }
            previewLabel.setText(String.format("Stok %s: %d %s %d = %d %s",
                    m.getName(), current, sign, qty, after, m.getUnit()));
        };

        medCombo.addActionListener(e -> updatePreview.run());
        typeCombo.addActionListener(e -> updatePreview.run());
        qtyField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updatePreview.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updatePreview.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePreview.run(); }
        });
        updatePreview.run();

        int row = 0;
        gbc.gridy = row++; panel.add(makeLabel("Pilih Obat:"), gbc);
        gbc.gridy = row++; panel.add(medCombo, gbc);
        gbc.gridy = row++; panel.add(makeLabel("Tipe Penyesuaian:"), gbc);
        gbc.gridy = row++; panel.add(typeCombo, gbc);
        gbc.gridy = row++; panel.add(makeLabel("Jumlah (Qty):"), gbc);
        gbc.gridy = row++; panel.add(qtyField, gbc);
        gbc.gridy = row++; panel.add(makeLabel("Alasan / Keterangan:"), gbc);
        gbc.gridy = row++; panel.add(reasonField, gbc);
        gbc.gridy = row++; gbc.insets = new Insets(12, 0, 5, 0);
        panel.add(previewLabel, gbc);

        gbc.gridy = row;
        gbc.insets = new Insets(16, 0, 0, 0);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(Color.WHITE);
        JButton cancelBtn = AppTheme.createOutlineButton("Batal");
        cancelBtn.addActionListener(e -> dialog.dispose());
        JButton saveBtn = AppTheme.createPrimaryButton("Simpan");
        saveBtn.addActionListener(e -> {
            Medicine m = (Medicine) medCombo.getSelectedItem();
            if (m == null) {
                JOptionPane.showMessageDialog(dialog, "Pilih obat terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int qty;
            try {
                qty = Integer.parseInt(qtyField.getText().trim());
                if (qty < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Jumlah harus angka non-negatif.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String typeStr = (String) typeCombo.getSelectedItem();
            String type = typeStr != null && typeStr.startsWith("TAMBAH") ? StockAdjustment.TYPE_TAMBAH
                    : typeStr != null && typeStr.startsWith("KURANG") ? StockAdjustment.TYPE_KURANG
                    : StockAdjustment.TYPE_OPNAME;
            String reason = reasonField.getText().trim();
            int userId = AuthService.getInstance().getCurrentUser().getId();

            String err = adjustmentService.adjustStock(m.getId(), type, qty, reason, userId);
            if (err == null) {
                JOptionPane.showMessageDialog(dialog, "Stok berhasil disesuaikan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(dialog, err, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        panel.add(btnRow, gbc);

        dialog.setContentPane(new JScrollPane(panel));
        dialog.getRootPane().setDefaultButton(saveBtn);
        dialog.setVisible(true);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_SMALL);
        l.setForeground(AppTheme.TEXT_SECONDARY);
        return l;
    }
}
