package com.kasirapotek.ui.panel;

import com.kasirapotek.model.CartItem;
import com.kasirapotek.model.Medicine;
import com.kasirapotek.model.Transaction;
import com.kasirapotek.model.TransactionItem;
import com.kasirapotek.service.AuthService;
import com.kasirapotek.service.MedicineService;
import com.kasirapotek.service.TransactionService;
import com.kasirapotek.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class TransactionPanel extends JPanel {

    private JTable medicineTable;
    private DefaultTableModel medicineTableModel;
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JTextField searchField;
    private JTextField paymentField;
    private JTextField discountField;
    private JComboBox<String> discountTypeCombo;
    private JComboBox<String> paymentMethodCombo;
    private JLabel subtotalLabel;
    private JLabel discountAmountLabel;
    private JLabel totalLabel;
    private JLabel changeLabel;
    private JButton processBtn;

    private final MedicineService medicineService = new MedicineService();
    private final TransactionService transactionService = new TransactionService();
    private List<Medicine> allMedicines;
    private final ArrayList<CartItem> cart = new ArrayList<>();

    public TransactionPanel() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        initComponents();
    }

    private void initComponents() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(12);
        splitPane.setBorder(null);
        splitPane.setBackground(AppTheme.BG_MAIN);

        splitPane.setLeftComponent(createMedicineSearchPanel());
        splitPane.setRightComponent(createCartPanel());

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createMedicineSearchPanel() {
        JPanel panel = AppTheme.createCard();
        panel.setLayout(new BorderLayout(0, 12));

        // Header
        JLabel title = new JLabel("Cari Obat");
        title.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("icons/search-dark.svg", 18, 18));
        title.setIconTextGap(8);
        title.setFont(AppTheme.FONT_SUBTITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);

        searchField = new JTextField();
        searchField.setFont(AppTheme.FONT_BODY);
        searchField.setPreferredSize(new Dimension(0, 35));
        searchField.putClientProperty("JTextField.placeholderText", "Ketik nama atau kode obat...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterMedicines(); }
            public void removeUpdate(DocumentEvent e) { filterMedicines(); }
            public void changedUpdate(DocumentEvent e) { filterMedicines(); }
        });

        // Expiry legend banner
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        legendPanel.setBackground(new Color(255, 251, 235));
        legendPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(253, 224, 71), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        JLabel legendTitle = new JLabel("Keterangan warna kadaluarsa:");
        legendTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        legendTitle.setForeground(new Color(146, 64, 14));
        JLabel leg1 = makeLegendLabel("● Kadaluarsa", new Color(254, 202, 202));
        JLabel leg2 = makeLegendLabel("● < 30 hari", new Color(254, 215, 170));
        JLabel leg3 = makeLegendLabel("● < 90 hari", new Color(254, 249, 195));
        legendPanel.add(legendTitle);
        legendPanel.add(leg1);
        legendPanel.add(leg2);
        legendPanel.add(leg3);

        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setBackground(Color.WHITE);
        header.add(title, BorderLayout.NORTH);
        header.add(searchField, BorderLayout.CENTER);
        header.add(legendPanel, BorderLayout.SOUTH);

        // Medicine table — tambah kolom Kadaluarsa
        medicineTableModel = new DefaultTableModel(
                new String[]{"Kode", "Nama Obat", "Harga", "Stok", "Kadaluarsa"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        medicineTable = new JTable(medicineTableModel);
        styleTable(medicineTable);
        medicineTable.getColumnModel().getColumn(0).setPreferredWidth(65);
        medicineTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        medicineTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        medicineTable.getColumnModel().getColumn(3).setPreferredWidth(45);
        medicineTable.getColumnModel().getColumn(4).setPreferredWidth(90);

        // Custom row renderer with expiry color coding
        medicineTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String expiryStr = (String) table.getModel().getValueAt(row, 4);
                    Color bg = Color.WHITE;
                    try {
                        LocalDate expiry = LocalDate.parse(expiryStr, DateTimeFormatter.ISO_LOCAL_DATE);
                        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expiry);
                        if (daysLeft < 0)        bg = new Color(254, 202, 202); // expired — merah muda
                        else if (daysLeft < 30)  bg = new Color(254, 215, 170); // < 30 hari — oranye
                        else if (daysLeft < 90)  bg = new Color(254, 249, 195); // < 90 hari — kuning
                    } catch (Exception ignored) {}
                    c.setBackground(bg);
                    c.setForeground(AppTheme.TEXT_PRIMARY);
                }
                // Align price right, stock center
                if (c instanceof JLabel lbl) {
                    if (column == 2) lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                    else if (column == 3) lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    else lbl.setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        });

        medicineTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) addToCart();
            }
        });

        JScrollPane scrollPane = new JScrollPane(medicineTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        // Add button
        JButton addBtn = AppTheme.createPrimaryButton("Tambah ke Keranjang");
        addBtn.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("icons/plus.svg", 16, 16));
        addBtn.addActionListener(e -> addToCart());

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(Color.WHITE);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        bottomBar.add(addBtn, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);

        return panel;
    }

    private JLabel makeLegendLabel(String text, Color bg) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setForeground(AppTheme.TEXT_PRIMARY);
        lbl.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        return lbl;
    }

    private JPanel createCartPanel() {
        JPanel panel = AppTheme.createCard();
        panel.setLayout(new BorderLayout(0, 12));

        // Header
        JLabel title = new JLabel("Keranjang Belanja");
        title.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("icons/cart-dark.svg", 18, 18));
        title.setIconTextGap(8);
        title.setFont(AppTheme.FONT_SUBTITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);

        // Cart table
        cartTableModel = new DefaultTableModel(new String[]{"No", "Nama Obat", "Harga", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        cartTable = new JTable(cartTableModel);
        styleTable(cartTable);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(40);
        cartTable.getColumnModel().getColumn(4).setPreferredWidth(90);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        cartTable.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        cartTable.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        cartTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        cartTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JButton removeBtn = AppTheme.createDangerButton("Hapus Item");
        removeBtn.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("icons/trash.svg", 14, 14));
        removeBtn.addActionListener(e -> removeFromCart());

        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cartActions.setBackground(Color.WHITE);
        cartActions.add(removeBtn);

        // Center section: table + remove button
        JPanel centerSection = new JPanel(new BorderLayout(0, 8));
        centerSection.setBackground(Color.WHITE);
        centerSection.add(cartScroll, BorderLayout.CENTER);
        centerSection.add(cartActions, BorderLayout.SOUTH);

        // Summary section
        JPanel summaryPanel = new JPanel();
        summaryPanel.setBackground(new Color(248, 250, 252));
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        // Total
        JPanel totalRow = createSummaryRow("Total:");
        totalLabel = new JLabel("Rp 0");
        totalLabel.setFont(AppTheme.FONT_BIG_NUMBER);
        totalLabel.setForeground(AppTheme.TEXT_PRIMARY);
        totalRow.add(totalLabel, BorderLayout.EAST);
        summaryPanel.add(totalRow);
        summaryPanel.add(Box.createVerticalStrut(8));

        // Discount
        JPanel discountRow = new JPanel(new BorderLayout(8, 0));
        discountRow.setBackground(new Color(248, 250, 252));
        discountRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JLabel discLbl = new JLabel("Diskon:");
        discLbl.setFont(AppTheme.FONT_SUBTITLE);
        discLbl.setForeground(AppTheme.TEXT_PRIMARY);
        discountField = new JTextField();
        discountField.setFont(new Font("Segoe UI", Font.BOLD, 14));
        discountField.setHorizontalAlignment(SwingConstants.RIGHT);
        discountField.putClientProperty("JTextField.placeholderText", "0");
        discountTypeCombo = new JComboBox<>(new String[]{"Rp", "%"});
        discountTypeCombo.setFont(AppTheme.FONT_BODY);
        discountTypeCombo.setPreferredSize(new Dimension(55, 32));
        discountTypeCombo.addActionListener(e -> updateChange());
        discountField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updateChange(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updateChange(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateChange(); }
        });
        discountRow.add(discLbl, BorderLayout.WEST);
        discountRow.add(discountField, BorderLayout.CENTER);
        discountRow.add(discountTypeCombo, BorderLayout.EAST);
        summaryPanel.add(discountRow);
        summaryPanel.add(Box.createVerticalStrut(4));

        // Discount amount display
        JPanel discAmtRow = createSummaryRow("Potongan:");
        discountAmountLabel = new JLabel("Rp 0");
        discountAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        discountAmountLabel.setForeground(AppTheme.SUCCESS);
        discAmtRow.add(discountAmountLabel, BorderLayout.EAST);
        summaryPanel.add(discAmtRow);
        summaryPanel.add(Box.createVerticalStrut(4));

        // Subtotal row (after discount)
        JPanel subRow = createSummaryRow("Total Bayar:");
        subtotalLabel = new JLabel("Rp 0");
        subtotalLabel.setFont(AppTheme.FONT_BIG_NUMBER);
        subtotalLabel.setForeground(AppTheme.TEXT_PRIMARY);
        subRow.add(subtotalLabel, BorderLayout.EAST);
        summaryPanel.add(subRow);
        summaryPanel.add(Box.createVerticalStrut(12));

        // Payment Method
        JPanel methodRow = new JPanel(new BorderLayout(10, 0));
        methodRow.setBackground(new Color(248, 250, 252));
        methodRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JLabel methodLabel = new JLabel("Metode:");
        methodLabel.setFont(AppTheme.FONT_SUBTITLE);
        methodLabel.setForeground(AppTheme.TEXT_PRIMARY);
        paymentMethodCombo = new JComboBox<>(new String[]{"Tunai", "QRIS", "Transfer", "Kartu Debit", "Kartu Kredit"});
        paymentMethodCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        methodRow.add(methodLabel, BorderLayout.WEST);
        methodRow.add(paymentMethodCombo, BorderLayout.CENTER);
        summaryPanel.add(methodRow);
        summaryPanel.add(Box.createVerticalStrut(12));

        // Payment
        JPanel payRow = new JPanel(new BorderLayout(10, 0));
        payRow.setBackground(new Color(248, 250, 252));
        payRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JLabel payLabel = new JLabel("Bayar:");
        payLabel.setFont(AppTheme.FONT_SUBTITLE);
        payLabel.setForeground(AppTheme.TEXT_PRIMARY);
        paymentField = new JTextField();
        paymentField.setFont(new Font("Segoe UI", Font.BOLD, 16));
        paymentField.setHorizontalAlignment(SwingConstants.RIGHT);
        paymentField.putClientProperty("JTextField.placeholderText", "0");
        paymentField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateChange(); }
            public void removeUpdate(DocumentEvent e) { updateChange(); }
            public void changedUpdate(DocumentEvent e) { updateChange(); }
        });
        payRow.add(payLabel, BorderLayout.WEST);
        payRow.add(paymentField, BorderLayout.CENTER);
        summaryPanel.add(payRow);
        summaryPanel.add(Box.createVerticalStrut(12));

        // Change
        JPanel changeRow = createSummaryRow("Kembalian:");
        changeLabel = new JLabel("Rp 0");
        changeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        changeLabel.setForeground(AppTheme.SUCCESS);
        changeRow.add(changeLabel, BorderLayout.EAST);
        summaryPanel.add(changeRow);
        summaryPanel.add(Box.createVerticalStrut(16));

        // Process button
        processBtn = AppTheme.createSuccessButton("Proses Transaksi");
        processBtn.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("icons/cart.svg", 16, 16));
        processBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        processBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        processBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        processBtn.setEnabled(false);
        processBtn.addActionListener(e -> processTransaction());
        summaryPanel.add(processBtn);
        summaryPanel.add(Box.createVerticalStrut(8));

        // Cancel button
        JButton cancelBtn = AppTheme.createDangerButton("Batalkan Transaksi");
        cancelBtn.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("icons/trash.svg", 16, 16));
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        cancelBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        cancelBtn.addActionListener(e -> clearCart());
        summaryPanel.add(cancelBtn);

        panel.add(title, BorderLayout.NORTH);
        panel.add(centerSection, BorderLayout.CENTER);
        panel.add(summaryPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createSummaryRow(String label) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(248, 250, 252));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_SUBTITLE);
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        row.add(lbl, BorderLayout.WEST);
        return row;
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
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void filterMedicines() {
        String keyword = searchField.getText().trim().toLowerCase();
        medicineTableModel.setRowCount(0);
        if (allMedicines == null) return;
        for (Medicine med : allMedicines) {
            if (keyword.isEmpty()
                    || med.getName().toLowerCase().contains(keyword)
                    || med.getCode().toLowerCase().contains(keyword)) {
                String expiry = med.getExpiryDate() != null ? med.getExpiryDate() : "";
                medicineTableModel.addRow(new Object[]{
                        med.getCode(),
                        med.getName(),
                        AppTheme.formatRupiah(med.getSellingPrice()),
                        med.getStock(),
                        expiry
                });
            }
        }
    }

    private void addToCart() {
        int row = medicineTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih obat yang ingin ditambahkan.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String code = (String) medicineTableModel.getValueAt(row, 0);
        Medicine med = allMedicines.stream().filter(m -> m.getCode().equals(code)).findFirst().orElse(null);
        if (med == null) return;

        if (med.getStock() <= 0) {
            JOptionPane.showMessageDialog(this, "Stok obat habis.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cek kadaluarsa sebelum tambah ke keranjang
        if (med.getExpiryDate() != null && !med.getExpiryDate().isEmpty()) {
            try {
                LocalDate expiry = LocalDate.parse(med.getExpiryDate(), DateTimeFormatter.ISO_LOCAL_DATE);
                long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expiry);
                if (daysLeft < 0) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                            "PERINGATAN: OBAT SUDAH KADALUARSA!\n"
                            + "Nama : " + med.getName() + "\n"
                            + "Tgl Kadaluarsa : " + med.getExpiryDate() + "\n\n"
                            + "Obat ini tidak boleh dijual. Tetap tambahkan?",
                            "Peringatan Kadaluarsa", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
                    if (confirm != JOptionPane.YES_OPTION) return;
                } else if (daysLeft < 30) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                            "PERINGATAN: Obat akan kadaluarsa dalam " + daysLeft + " hari!\n"
                            + "Nama : " + med.getName() + "\n"
                            + "Tgl Kadaluarsa : " + med.getExpiryDate() + "\n\n"
                            + "Yakin ingin menambahkan ke keranjang?",
                            "Peringatan Hampir Kadaluarsa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (confirm != JOptionPane.YES_OPTION) return;
                }
            } catch (Exception ignored) {}
        }

        // Check if already in cart
        CartItem existingItem = cart.stream()
                .filter(ci -> ci.getMedicine().getId() == med.getId())
                .findFirst().orElse(null);

        String qtyStr = JOptionPane.showInputDialog(this, "Jumlah untuk \"" + med.getName() + "\":", "Masukkan Jumlah", JOptionPane.PLAIN_MESSAGE);
        if (qtyStr == null || qtyStr.trim().isEmpty()) return;

        int qty;
        try {
            qty = Integer.parseInt(qtyStr.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int totalInCart = (existingItem != null ? existingItem.getQuantity() : 0) + qty;
        if (totalInCart > med.getStock()) {
            JOptionPane.showMessageDialog(this,
                    "Stok tidak mencukupi. Stok tersedia: " + med.getStock() +
                            (existingItem != null ? " (sudah di keranjang: " + existingItem.getQuantity() + ")" : ""),
                    "Stok Tidak Cukup", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (existingItem != null) {
            existingItem.updateQuantity(existingItem.getQuantity() + qty);
        } else {
            cart.add(new CartItem(med, qty));
        }

        refreshCart();
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        cart.remove(row);
        refreshCart();
    }

    private void refreshCart() {
        cartTableModel.setRowCount(0);
        double total = 0;
        int no = 1;
        for (CartItem item : cart) {
            cartTableModel.addRow(new Object[]{
                    no++,
                    item.getMedicine().getName(),
                    AppTheme.formatRupiah(item.getMedicine().getSellingPrice()),
                    item.getQuantity(),
                    AppTheme.formatRupiah(item.getSubtotal())
            });
            total += item.getSubtotal();
        }
        totalLabel.setText(AppTheme.formatRupiah(total));
        updateChange();
    }

    private double getSubtotalFromCart() {
        double total = 0;
        for (CartItem item : cart) total += item.getSubtotal();
        return total;
    }

    private double getDiscountAmount() {
        double subtotal = getSubtotalFromCart();
        if (discountField == null) return 0;
        try {
            String text = discountField.getText().trim();
            if (text.isEmpty()) return 0;
            double val = Double.parseDouble(text);
            String type = discountTypeCombo.getSelectedItem() != null ?
                    discountTypeCombo.getSelectedItem().toString() : "Rp";
            if ("%".equals(type)) {
                return Math.min(subtotal, subtotal * val / 100.0);
            } else {
                return Math.min(subtotal, val);
            }
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double getFinalTotal() {
        return Math.max(0, getSubtotalFromCart() - getDiscountAmount());
    }

    private void updateChange() {
        double subtotal  = getSubtotalFromCart();
        double discount  = getDiscountAmount();
        double finalTotal = Math.max(0, subtotal - discount);
        double payment   = 0;
        try {
            String text = paymentField.getText().trim().replace(",", "").replace(".", "");
            if (!text.isEmpty()) payment = Double.parseDouble(text);
        } catch (NumberFormatException ignored) {}

        if (discountAmountLabel != null) discountAmountLabel.setText("- " + AppTheme.formatRupiah(discount));
        if (subtotalLabel != null)       subtotalLabel.setText(AppTheme.formatRupiah(finalTotal));

        double change = payment - finalTotal;
        changeLabel.setText(AppTheme.formatRupiah(change));
        if (change >= 0 && finalTotal > 0) {
            changeLabel.setForeground(AppTheme.SUCCESS);
            processBtn.setEnabled(true);
        } else {
            changeLabel.setForeground(AppTheme.DANGER);
            processBtn.setEnabled(false);
        }
    }

    private void processTransaction() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double finalTotal = getFinalTotal();
        double discount   = getDiscountAmount();
        double payment;
        try {
            String text = paymentField.getText().trim().replace(",", "").replace(".", "");
            payment = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah bayar tidak valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (payment < finalTotal) {
            JOptionPane.showMessageDialog(this, "Pembayaran kurang.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Proses transaksi?\nTotal Bayar: " + AppTheme.formatRupiah(finalTotal) +
                (discount > 0 ? "\nDiskon: " + AppTheme.formatRupiah(discount) : ""),
                "Konfirmasi Transaksi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int userId = AuthService.getInstance().getCurrentUser().getId();
        String branchCode = AuthService.getInstance().getCurrentUser().getBranchCode();
        String paymentMethod = paymentMethodCombo.getSelectedItem().toString();
        String result = transactionService.processTransaction(
                new ArrayList<>(cart), payment, discount, paymentMethod, userId, branchCode);

        if (result != null && !result.startsWith("ERROR:")) {
            Transaction tx = transactionService.getAllTransactions().stream()
                    .filter(t -> t.getInvoiceNumber().equals(result))
                    .findFirst().orElse(null);
            if (tx != null) {
                tx = transactionService.getTransactionById(tx.getId());
                showReceiptDialog(tx);
            } else {
                JOptionPane.showMessageDialog(this, "Transaksi berhasil: " + result, "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            clearCart();
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, result != null ? result : "Gagal memproses transaksi.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showReceiptDialog(Transaction tx) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Struk Transaksi", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(420, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String branchName = "Pusat";
        String branchAddress1 = "";
        String branchAddress2 = "Kota Serang";
        if ("PBA".equals(AuthService.getInstance().getCurrentUser().getBranchCode())) {
            branchName = "Cabang Permata Banjar Asri";
            branchAddress1 = "Jl.Jakarta Blok B1 No28, Cipocok Jaya";
            branchAddress2 = "Kota Serang - Banten";
        } else if ("MYB".equals(AuthService.getInstance().getCurrentUser().getBranchCode())) {
            branchName = "Cabang Mayabon";
        }

        // Receipt text
        StringBuilder sb = new StringBuilder();
        sb.append("==============================================\n");
        sb.append("                  APOTEK SESA                 \n");
        sb.append(String.format("          %-35s\n", branchName));
        if (!branchAddress1.isEmpty()) {
            sb.append(String.format("     %-40s\n", branchAddress1));
        }
        sb.append(String.format("             %-32s\n", branchAddress2));
        sb.append("==============================================\n");
        sb.append(String.format("No. Invoice : %s%n", tx.getInvoiceNumber()));
        sb.append(String.format("Tanggal     : %s%n", tx.getTransactionDate() != null ? tx.getTransactionDate() : "-"));
        sb.append(String.format("Kasir       : %s%n", tx.getUserName()));
        sb.append(String.format("Pembayaran  : %s%n", tx.getPaymentMethod() != null ? tx.getPaymentMethod() : "Tunai"));
        sb.append("----------------------------------------------\n");

        if (tx.getItems() != null) {
            for (TransactionItem item : tx.getItems()) {
                sb.append(String.format("%-28s%n", item.getMedicineName()));
                sb.append(String.format("  %d x %-14s %s%n",
                        item.getQuantity(),
                        AppTheme.formatRupiah(item.getPrice()),
                        AppTheme.formatRupiah(item.getSubtotal())));
            }
        }

        sb.append("----------------------------------------------\n");
        // Show subtotal + discount breakdown if discount was applied
        double subTotal = 0;
        if (tx.getItems() != null) {
            for (com.kasirapotek.model.TransactionItem item : tx.getItems()) {
                subTotal += item.getSubtotal();
            }
        }
        if (tx.getDiscountAmount() > 0) {
            sb.append(String.format("%-20s %s%n", "SUBTOTAL", AppTheme.formatRupiah(subTotal)));
            sb.append(String.format("%-20s -%s%n", "DISKON", AppTheme.formatRupiah(tx.getDiscountAmount())));
        }
        sb.append(String.format("%-20s %s%n", "TOTAL BAYAR", AppTheme.formatRupiah(tx.getTotalAmount())));
        sb.append(String.format("%-20s %s%n", "BAYAR", AppTheme.formatRupiah(tx.getPaymentAmount())));
        sb.append(String.format("%-20s %s%n", "KEMBALI", AppTheme.formatRupiah(tx.getChangeAmount())));
        sb.append("==============================================\n");
        sb.append("          Terima kasih atas kunjungan anda!    \n");
        sb.append("       Semoga anda diberikan kesehatan selalu. \n");
        sb.append("                     Amin yra                  \n");
        sb.append("==============================================\n");

        JTextArea receiptArea = new JTextArea(sb.toString());
        receiptArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        receiptArea.setBackground(Color.WHITE);
        receiptArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(Color.WHITE);

        JButton printBtn = AppTheme.createPrimaryButton("Cetak Struk");
        printBtn.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("icons/print.svg", 14, 14));
        printBtn.addActionListener(e -> {
            try {
                receiptArea.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(dialog, "Gagal mencetak: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton closeBtn = AppTheme.createOutlineButton("Tutup");
        closeBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(printBtn);
        btnPanel.add(closeBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    public void clearCart() {
        cart.clear();
        paymentField.setText("");
        if (discountField != null) discountField.setText("");
        refreshCart();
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
                    filterMedicines();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
