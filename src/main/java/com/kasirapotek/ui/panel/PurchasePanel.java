package com.kasirapotek.ui.panel;

import com.kasirapotek.model.Medicine;
import com.kasirapotek.model.PurchaseOrder;
import com.kasirapotek.model.PurchaseOrderItem;
import com.kasirapotek.model.Supplier;
import com.kasirapotek.service.MedicineService;
import com.kasirapotek.service.PurchaseOrderService;
import com.kasirapotek.service.SupplierService;
import com.kasirapotek.service.AuthService;
import com.kasirapotek.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class PurchasePanel extends JPanel {

    // Supplier tab
    private JTable supplierTable;
    private DefaultTableModel supplierTableModel;
    private List<Supplier> allSuppliers;

    // PO tab
    private JTable poTable;
    private DefaultTableModel poTableModel;
    private List<PurchaseOrder> allOrders;

    private final SupplierService supplierService    = new SupplierService();
    private final PurchaseOrderService poService     = new PurchaseOrderService();
    private final MedicineService medicineService    = new MedicineService();

    public PurchasePanel() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        initComponents();
    }

    private void initComponents() {
        JLabel title = new JLabel("Pembelian & Supplier");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppTheme.FONT_SUBTITLE);
        tabs.addTab("Purchase Order", createPoTab());
        tabs.addTab("Manajemen Supplier", createSupplierTab());
        add(tabs, BorderLayout.CENTER);
    }

    // ═══════════════════════════════ PURCHASE ORDER TAB ═══════════════════════════════

    private JPanel createPoTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(AppTheme.BG_MAIN);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(AppTheme.BG_MAIN);

        JButton newPoBtn = AppTheme.createPrimaryButton("+ Buat PO Baru");
        newPoBtn.addActionListener(e -> showNewPoDialog());

        JButton receiveBtn = AppTheme.createSuccessButton("Terima Barang");
        receiveBtn.addActionListener(e -> receiveSelectedPo());

        JButton cancelBtn = AppTheme.createDangerButton("Batalkan");
        cancelBtn.addActionListener(e -> cancelSelectedPo());

        JButton detailBtn = AppTheme.createOutlineButton("Detail PO");
        detailBtn.addActionListener(e -> showPoDetail());

        toolbar.add(newPoBtn);
        toolbar.add(receiveBtn);
        toolbar.add(cancelBtn);
        toolbar.add(detailBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        poTableModel = new DefaultTableModel(
                new String[]{"No", "No. PO", "Supplier", "Status", "Total", "Tgl Order", "Dibuat Oleh"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        poTable = new JTable(poTableModel);
        styleTable(poTable);
        poTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        poTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        poTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        poTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        poTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        poTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        poTable.getColumnModel().getColumn(6).setPreferredWidth(120);

        // Color code status
        poTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (!isSelected && poTableModel.getRowCount() > row) {
                    String status = String.valueOf(poTableModel.getValueAt(row, 3));
                    if (status.contains("DITERIMA"))   c.setBackground(new Color(220, 252, 231));
                    else if (status.contains("DIBATALKAN")) c.setBackground(new Color(254, 226, 226));
                    else c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                if (col == 0) setHorizontalAlignment(CENTER);
                else if (col == 4) setHorizontalAlignment(RIGHT);
                else setHorizontalAlignment(LEFT);
                return c;
            }
        });

        poTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showPoDetail();
            }
        });

        JScrollPane scroll = new JScrollPane(poTable);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JPanel tableCard = AppTheme.createCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(scroll, BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void showNewPoDialog() {
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        if (suppliers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada supplier. Tambahkan supplier terlebih dahulu di tab 'Manajemen Supplier'.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Buat Purchase Order Baru", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(750, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header: supplier + notes
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        JComboBox<Supplier> supplierCombo = new JComboBox<>(suppliers.toArray(new Supplier[0]));
        supplierCombo.setFont(AppTheme.FONT_BODY);
        JTextField notesField = new JTextField();
        notesField.setFont(AppTheme.FONT_BODY);
        notesField.setPreferredSize(new Dimension(0, 32));
        notesField.putClientProperty("JTextField.placeholderText", "Catatan (opsional)");

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.15;
        headerPanel.add(new JLabel("Supplier:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.85;
        headerPanel.add(supplierCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.15;
        headerPanel.add(new JLabel("Catatan:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.85;
        headerPanel.add(notesField, gbc);

        // Item addition area
        JPanel itemAddPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        itemAddPanel.setBackground(new Color(248, 250, 252));
        itemAddPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        List<Medicine> medicines = medicineService.getAllMedicines();
        JComboBox<Medicine> medCombo = new JComboBox<>(medicines.toArray(new Medicine[0]));
        medCombo.setFont(AppTheme.FONT_BODY);
        medCombo.setPreferredSize(new Dimension(220, 32));

        JTextField qtyField = new JTextField("1");
        qtyField.setFont(AppTheme.FONT_BODY);
        qtyField.setPreferredSize(new Dimension(60, 32));

        JTextField priceField = new JTextField();
        priceField.setFont(AppTheme.FONT_BODY);
        priceField.setPreferredSize(new Dimension(100, 32));
        priceField.putClientProperty("JTextField.placeholderText", "Harga beli");

        // Auto-fill purchase price when medicine is selected
        medCombo.addActionListener(e -> {
            Medicine selected = (Medicine) medCombo.getSelectedItem();
            if (selected != null) {
                priceField.setText(String.valueOf((int) selected.getPurchasePrice()));
            }
        });
        if (medicines.size() > 0) {
            priceField.setText(String.valueOf((int) medicines.get(0).getPurchasePrice()));
        }

        JButton addItemBtn = AppTheme.createPrimaryButton("+ Tambah");

        itemAddPanel.add(new JLabel("Obat:"));
        itemAddPanel.add(medCombo);
        itemAddPanel.add(new JLabel("Qty:"));
        itemAddPanel.add(qtyField);
        itemAddPanel.add(new JLabel("Harga Beli:"));
        itemAddPanel.add(priceField);
        itemAddPanel.add(addItemBtn);

        // Item list table
        DefaultTableModel itemModel = new DefaultTableModel(
                new String[]{"Nama Obat", "Qty", "Harga Beli", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable itemTable = new JTable(itemModel);
        styleTable(itemTable);
        itemTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        itemTable.getColumnModel().getColumn(1).setPreferredWidth(50);
        itemTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        itemTable.getColumnModel().getColumn(3).setPreferredWidth(110);

        JScrollPane itemScroll = new JScrollPane(itemTable);
        itemScroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        itemScroll.setPreferredSize(new Dimension(0, 200));

        List<PurchaseOrderItem> poItems = new ArrayList<>();
        JLabel totalLabel = new JLabel("Total: Rp 0");
        totalLabel.setFont(AppTheme.FONT_SUBTITLE);
        totalLabel.setForeground(AppTheme.PRIMARY);

        Runnable refreshItemTable = () -> {
            itemModel.setRowCount(0);
            double total = 0;
            for (PurchaseOrderItem item : poItems) {
                itemModel.addRow(new Object[]{
                        item.getMedicineName(),
                        item.getQuantity(),
                        AppTheme.formatRupiah(item.getPurchasePrice()),
                        AppTheme.formatRupiah(item.getSubtotal())
                });
                total += item.getSubtotal();
            }
            totalLabel.setText("Total: " + AppTheme.formatRupiah(total));
        };

        addItemBtn.addActionListener(e -> {
            Medicine med = (Medicine) medCombo.getSelectedItem();
            if (med == null) return;
            try {
                int qty = Integer.parseInt(qtyField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());
                if (qty <= 0 || price <= 0) throw new NumberFormatException();
                poItems.removeIf(i -> i.getMedicineId() == med.getId());
                poItems.add(new PurchaseOrderItem(med.getId(), med.getName(), qty, price));
                refreshItemTable.run();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Qty dan harga harus angka positif.", "Validasi",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton removeItemBtn = AppTheme.createDangerButton("Hapus Item");
        removeItemBtn.addActionListener(e -> {
            int row = itemTable.getSelectedRow();
            if (row >= 0) {
                poItems.remove(row);
                refreshItemTable.run();
            }
        });

        JPanel itemActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        itemActions.setBackground(Color.WHITE);
        itemActions.add(removeItemBtn);
        itemActions.add(Box.createHorizontalStrut(8));
        itemActions.add(totalLabel);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(itemAddPanel, BorderLayout.NORTH);
        centerPanel.add(itemScroll, BorderLayout.CENTER);
        centerPanel.add(itemActions, BorderLayout.SOUTH);

        // Save/cancel buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(Color.WHITE);
        JButton cancelBtn2 = AppTheme.createOutlineButton("Batal");
        cancelBtn2.addActionListener(e -> dialog.dispose());

        JButton saveBtn = AppTheme.createPrimaryButton("Simpan PO");
        saveBtn.addActionListener(e -> {
            Supplier sup = (Supplier) supplierCombo.getSelectedItem();
            if (sup == null || poItems.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Pilih supplier dan tambah minimal 1 item.", "Validasi",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            PurchaseOrder po = new PurchaseOrder();
            po.setSupplierId(sup.getId());
            po.setSupplierName(sup.getName());
            po.setNotes(notesField.getText().trim());
            po.setUserId(AuthService.getInstance().getCurrentUser().getId());
            po.setItems(poItems);

            String err = poService.savePurchaseOrder(po);
            if (err == null) {
                JOptionPane.showMessageDialog(dialog, "Purchase Order berhasil dibuat!", "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(dialog, err, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnPanel.add(cancelBtn2);
        btnPanel.add(saveBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void receiveSelectedPo() {
        int row = poTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih Purchase Order yang akan diterima.", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String status = String.valueOf(poTableModel.getValueAt(row, 3));
        if (!status.contains("PENDING")) {
            JOptionPane.showMessageDialog(this, "Hanya PO berstatus PENDING yang bisa diterima.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String poNo = String.valueOf(poTableModel.getValueAt(row, 1));
        PurchaseOrder po = allOrders.stream().filter(p -> p.getPoNumber().equals(poNo)).findFirst().orElse(null);
        if (po == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Terima barang dari PO " + po.getPoNumber() + "?\nStok obat akan otomatis bertambah.",
                "Konfirmasi Terima", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String err = poService.receivePurchaseOrder(po.getId());
        if (err == null) {
            JOptionPane.showMessageDialog(this, "Barang berhasil diterima! Stok telah diperbarui.", "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelSelectedPo() {
        int row = poTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih Purchase Order yang akan dibatalkan.", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String status = String.valueOf(poTableModel.getValueAt(row, 3));
        if (!status.contains("PENDING")) {
            JOptionPane.showMessageDialog(this, "Hanya PO berstatus PENDING yang bisa dibatalkan.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String poNo = String.valueOf(poTableModel.getValueAt(row, 1));
        PurchaseOrder po = allOrders.stream().filter(p -> p.getPoNumber().equals(poNo)).findFirst().orElse(null);
        if (po == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Batalkan PO " + po.getPoNumber() + "?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        String err = poService.cancelPurchaseOrder(po.getId());
        if (err == null) {
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showPoDetail() {
        int row = poTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih Purchase Order untuk melihat detail.", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String poNo = String.valueOf(poTableModel.getValueAt(row, 1));
        PurchaseOrder po = allOrders.stream().filter(p -> p.getPoNumber().equals(poNo)).findFirst().orElse(null);
        if (po == null) return;

        PurchaseOrder full = poService.getPurchaseOrderById(po.getId());
        if (full == null) return;

        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this), "Detail PO - " + full.getPoNumber(),
                Dialog.ModalityType.APPLICATION_MODAL);
        d.setSize(500, 420);
        d.setLocationRelativeTo(this);

        JPanel p2 = new JPanel(new BorderLayout(0, 10));
        p2.setBackground(Color.WHITE);
        p2.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JTextArea info = new JTextArea();
        info.setFont(new Font("Consolas", Font.PLAIN, 12));
        info.setEditable(false);
        info.setBackground(new Color(248, 250, 252));
        info.setText(
                "No. PO      : " + full.getPoNumber() + "\n" +
                "Supplier    : " + full.getSupplierName() + "\n" +
                "Status      : " + full.getStatus() + "\n" +
                "Tgl Order   : " + full.getOrderDate() + "\n" +
                "Diterima    : " + (full.getReceivedDate() != null ? full.getReceivedDate() : "-") + "\n" +
                "Catatan     : " + (full.getNotes() != null ? full.getNotes() : "-") + "\n" +
                "Dibuat oleh : " + full.getUserName()
        );

        DefaultTableModel dtm = new DefaultTableModel(
                new String[]{"Nama Obat", "Qty", "Harga Beli", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        double total = 0;
        if (full.getItems() != null) {
            for (PurchaseOrderItem item : full.getItems()) {
                dtm.addRow(new Object[]{item.getMedicineName(), item.getQuantity(),
                        AppTheme.formatRupiah(item.getPurchasePrice()),
                        AppTheme.formatRupiah(item.getSubtotal())});
                total += item.getSubtotal();
            }
        }

        JTable tbl = new JTable(dtm);
        styleTable(tbl);
        JScrollPane sc = new JScrollPane(tbl);
        sc.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JLabel totalLbl = new JLabel("Total: " + AppTheme.formatRupiah(total));
        totalLbl.setFont(AppTheme.FONT_SUBTITLE);
        totalLbl.setForeground(AppTheme.PRIMARY);

        JButton closeBtn = AppTheme.createOutlineButton("Tutup");
        closeBtn.addActionListener(ev -> d.dispose());
        JPanel bp = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bp.setBackground(Color.WHITE);
        bp.add(totalLbl);
        bp.add(closeBtn);

        p2.add(info, BorderLayout.NORTH);
        p2.add(sc, BorderLayout.CENTER);
        p2.add(bp, BorderLayout.SOUTH);
        d.add(p2);
        d.setVisible(true);
    }

    // ═══════════════════════════════ SUPPLIER TAB ════════════════════════════════════

    private JPanel createSupplierTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(AppTheme.BG_MAIN);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(AppTheme.BG_MAIN);

        JButton addBtn = AppTheme.createPrimaryButton("+ Tambah Supplier");
        addBtn.addActionListener(e -> showSupplierDialog(null));

        JButton editBtn = AppTheme.createOutlineButton("Edit");
        editBtn.addActionListener(e -> editSelectedSupplier());

        JButton delBtn = AppTheme.createDangerButton("Hapus");
        delBtn.addActionListener(e -> deleteSelectedSupplier());

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(delBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        supplierTableModel = new DefaultTableModel(
                new String[]{"No", "Kode", "Nama Supplier", "Contact", "Telepon", "Email", "Alamat"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        supplierTable = new JTable(supplierTableModel);
        styleTable(supplierTable);
        supplierTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        supplierTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        supplierTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        supplierTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        supplierTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        supplierTable.getColumnModel().getColumn(5).setPreferredWidth(140);
        supplierTable.getColumnModel().getColumn(6).setPreferredWidth(180);
        supplierTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editSelectedSupplier();
            }
        });

        JScrollPane scroll = new JScrollPane(supplierTable);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JPanel tableCard = AppTheme.createCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(scroll, BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void showSupplierDialog(Supplier existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Supplier" : "Tambah Supplier Baru",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(460, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JTextField codeField    = new JTextField(existing != null ? existing.getCode() : "");
        JTextField nameField    = new JTextField(existing != null ? existing.getName() : "");
        JTextField contactField = new JTextField(existing != null ? existing.getContactPerson() : "");
        JTextField phoneField   = new JTextField(existing != null ? existing.getPhone() : "");
        JTextField emailField   = new JTextField(existing != null ? existing.getEmail() : "");
        JTextField addressField = new JTextField(existing != null ? existing.getAddress() : "");
        JTextField notesField   = new JTextField(existing != null ? existing.getNotes() : "");

        int row = 0;
        gbc.gridy = row++; addFormField(panel, gbc, "Kode Supplier", codeField);
        gbc.gridy = row++; addFormField(panel, gbc, "Nama Supplier", nameField);
        gbc.gridy = row++; addFormField(panel, gbc, "Contact Person", contactField);
        gbc.gridy = row++; addFormField(panel, gbc, "No. Telepon", phoneField);
        gbc.gridy = row++; addFormField(panel, gbc, "Email", emailField);
        gbc.gridy = row++; addFormField(panel, gbc, "Alamat", addressField);
        gbc.gridy = row++; addFormField(panel, gbc, "Catatan", notesField);

        gbc.gridy = row;
        gbc.insets = new Insets(16, 0, 0, 0);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(Color.WHITE);
        JButton cancelBtn = AppTheme.createOutlineButton("Batal");
        cancelBtn.addActionListener(e -> dialog.dispose());
        JButton saveBtn = AppTheme.createPrimaryButton("Simpan");
        saveBtn.addActionListener(e -> {
            Supplier s = existing != null ? existing : new Supplier();
            s.setCode(codeField.getText().trim());
            s.setName(nameField.getText().trim());
            s.setContactPerson(contactField.getText().trim());
            s.setPhone(phoneField.getText().trim());
            s.setEmail(emailField.getText().trim());
            s.setAddress(addressField.getText().trim());
            s.setNotes(notesField.getText().trim());

            String err = isEdit ? supplierService.updateSupplier(s) : supplierService.saveSupplier(s);
            if (err == null) {
                dialog.dispose();
                refreshData();
                JOptionPane.showMessageDialog(this, "Data supplier berhasil disimpan.", "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dialog, err, "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });
        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        panel.add(btnPanel, gbc);

        dialog.setContentPane(new JScrollPane(panel));
        dialog.setVisible(true);
    }

    private void editSelectedSupplier() {
        int row = supplierTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih supplier yang ingin diedit.", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String code = String.valueOf(supplierTableModel.getValueAt(row, 1));
        Supplier s = allSuppliers.stream().filter(x -> x.getCode().equals(code)).findFirst().orElse(null);
        if (s != null) showSupplierDialog(s);
    }

    private void deleteSelectedSupplier() {
        int row = supplierTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih supplier yang ingin dihapus.", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String name = String.valueOf(supplierTableModel.getValueAt(row, 2));
        String code = String.valueOf(supplierTableModel.getValueAt(row, 1));
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus supplier \"" + name + "\"?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        Supplier s = allSuppliers.stream().filter(x -> x.getCode().equals(code)).findFirst().orElse(null);
        if (s != null) {
            String err = supplierService.deleteSupplier(s.getId());
            if (err == null) {
                refreshData();
                JOptionPane.showMessageDialog(this, "Supplier berhasil dihapus.", "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ═══════════════════════════════ HELPERS ════════════════════════════════════════

    private void styleTable(JTable table) {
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
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String labelText, JTextField field) {
        int currentRow = gbc.gridy;
        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.FONT_BODY);
        label.setForeground(AppTheme.TEXT_SECONDARY);
        gbc.gridy = currentRow;
        gbc.insets = new Insets(6, 0, 2, 0);
        panel.add(label, gbc);
        gbc.gridy = currentRow + 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        field.setFont(AppTheme.FONT_BODY);
        field.setPreferredSize(new Dimension(0, 32));
        panel.add(field, gbc);
        gbc.gridy = currentRow + 2;
    }

    public void refreshData() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private List<PurchaseOrder> orders;
            private List<Supplier> suppliers;

            @Override
            protected Void doInBackground() {
                orders = poService.getAllPurchaseOrders();
                suppliers = supplierService.getAllSuppliers();
                return null;
            }

            @Override
            protected void done() {
                allOrders = orders;
                allSuppliers = suppliers;

                // Refresh PO table
                poTableModel.setRowCount(0);
                int no = 1;
                for (PurchaseOrder po : orders) {
                    String statusDisplay;
                    switch (po.getStatus()) {
                        case PurchaseOrder.STATUS_RECEIVED   -> statusDisplay = "DITERIMA";
                        case PurchaseOrder.STATUS_CANCELLED  -> statusDisplay = "DIBATALKAN";
                        default                              -> statusDisplay = "PENDING";
                    }
                    poTableModel.addRow(new Object[]{
                            no++, po.getPoNumber(), po.getSupplierName(),
                            statusDisplay, AppTheme.formatRupiah(po.getTotalAmount()),
                            po.getOrderDate(), po.getUserName()
                    });
                }

                // Refresh supplier table
                supplierTableModel.setRowCount(0);
                int sno = 1;
                for (Supplier s : suppliers) {
                    supplierTableModel.addRow(new Object[]{
                            sno++, s.getCode(), s.getName(), s.getContactPerson(),
                            s.getPhone(), s.getEmail(), s.getAddress()
                    });
                }
            }
        };
        worker.execute();
    }
}
