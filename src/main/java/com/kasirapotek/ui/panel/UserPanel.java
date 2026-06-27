package com.kasirapotek.ui.panel;

import com.kasirapotek.dao.UserDao;
import com.kasirapotek.model.User;
import com.kasirapotek.service.AuthService;
import com.kasirapotek.ui.theme.AppTheme;
import com.kasirapotek.dao.DatabaseHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class UserPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private final UserDao userDao = new UserDao();
    private List<User> allUsers;

    public UserPanel() {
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

        JLabel title = new JLabel("\uD83D\uDC65 Kelola User");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBar.setBackground(AppTheme.BG_MAIN);

        JButton addBtn = AppTheme.createPrimaryButton("+ Tambah User");
        addBtn.addActionListener(e -> showUserDialog(null));

        JButton editBtn = AppTheme.createOutlineButton("Edit");
        editBtn.addActionListener(e -> editSelected());

        JButton deleteBtn = AppTheme.createDangerButton("Hapus");
        deleteBtn.addActionListener(e -> deleteSelected());

        rightBar.add(addBtn);
        rightBar.add(editBtn);
        rightBar.add(deleteBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"No", "Username", "Nama Lengkap", "Role", "Tanggal Dibuat"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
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

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih user yang ingin diedit.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (allUsers != null && row < allUsers.size()) {
            showUserDialog(allUsers.get(row));
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih user yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (allUsers == null || row >= allUsers.size()) return;

        User user = allUsers.get(row);

        // Cannot delete own account
        if (user.getId() == AuthService.getInstance().getCurrentUser().getId()) {
            JOptionPane.showMessageDialog(this, "Anda tidak dapat menghapus akun Anda sendiri.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus user \"" + user.getUsername() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            userDao.delete(user.getId());
            refreshData();
            JOptionPane.showMessageDialog(this, "User berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showUserDialog(User existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit User" : "Tambah User Baru",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(400, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JTextField usernameField = new JTextField(existing != null ? existing.getUsername() : "");
        JPasswordField passwordField = new JPasswordField();
        JTextField fullNameField = new JTextField(existing != null ? existing.getFullName() : "");
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"ADMIN", "KASIR"});
        if (existing != null) roleBox.setSelectedItem(existing.getRole());

        int row = 0;
        gbc.gridy = row++;
        addFormLabel(panel, gbc, "Username");
        gbc.gridy = row++;
        usernameField.setFont(AppTheme.FONT_BODY);
        usernameField.setPreferredSize(new Dimension(0, 32));
        panel.add(usernameField, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(10, 0, 2, 0);
        JLabel pwdLabel = new JLabel(isEdit ? "Password (kosongkan jika tidak diubah)" : "Password");
        pwdLabel.setFont(AppTheme.FONT_BODY);
        pwdLabel.setForeground(AppTheme.TEXT_SECONDARY);
        panel.add(pwdLabel, gbc);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        passwordField.setFont(AppTheme.FONT_BODY);
        passwordField.setPreferredSize(new Dimension(0, 32));
        panel.add(passwordField, gbc);

        gbc.gridy = row++;
        addFormLabel(panel, gbc, "Nama Lengkap");
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        fullNameField.setFont(AppTheme.FONT_BODY);
        fullNameField.setPreferredSize(new Dimension(0, 32));
        panel.add(fullNameField, gbc);

        gbc.gridy = row++;
        addFormLabel(panel, gbc, "Role");
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(roleBox, gbc);

        // Buttons
        gbc.gridy = row;
        gbc.insets = new Insets(20, 0, 0, 0);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(Color.WHITE);

        JButton cancelBtn = AppTheme.createOutlineButton("Batal");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = AppTheme.createPrimaryButton("Simpan");
        saveBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String fullName = fullNameField.getText().trim();
            String role = (String) roleBox.getSelectedItem();

            if (username.isEmpty() || fullName.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Username dan Nama Lengkap wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!isEdit && password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Password wajib diisi untuk user baru.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Check username uniqueness
            if (!isEdit || !username.equals(existing.getUsername())) {
                if (userDao.usernameExists(username)) {
                    JOptionPane.showMessageDialog(dialog, "Username sudah digunakan.", "Validasi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            if (isEdit) {
                existing.setUsername(username);
                existing.setFullName(fullName);
                existing.setRole(role);
                if (!password.isEmpty()) {
                    existing.setPassword(DatabaseHelper.hashPassword(password));
                }
                userDao.update(existing);
            } else {
                User newUser = new User();
                newUser.setUsername(username);
                newUser.setPassword(DatabaseHelper.hashPassword(password));
                newUser.setFullName(fullName);
                newUser.setRole(role);
                userDao.save(newUser);
            }

            dialog.dispose();
            refreshData();
            JOptionPane.showMessageDialog(this, "Data user berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        });

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        panel.add(btnPanel, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void addFormLabel(JPanel panel, GridBagConstraints gbc, String text) {
        gbc.insets = new Insets(10, 0, 2, 0);
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.FONT_BODY);
        label.setForeground(AppTheme.TEXT_SECONDARY);
        panel.add(label, gbc);
    }

    public void refreshData() {
        SwingWorker<List<User>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<User> doInBackground() {
                return userDao.findAll();
            }

            @Override
            protected void done() {
                try {
                    allUsers = get();
                    tableModel.setRowCount(0);
                    int no = 1;
                    for (User user : allUsers) {
                        tableModel.addRow(new Object[]{
                                no++,
                                user.getUsername(),
                                user.getFullName(),
                                user.getRole(),
                                user.getCreatedAt() != null ? user.getCreatedAt() : "-"
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
