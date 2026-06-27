package com.kasirapotek.service;

import com.kasirapotek.dao.MedicineDao;
import com.kasirapotek.dao.TransactionDao;
import com.kasirapotek.model.CartItem;
import com.kasirapotek.model.Medicine;
import com.kasirapotek.model.Transaction;
import com.kasirapotek.model.TransactionItem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionService {

    private final TransactionDao transactionDao;
    private final MedicineDao medicineDao;

    public TransactionService() {
        this.transactionDao = new TransactionDao();
        this.medicineDao = new MedicineDao();
    }

    public String processTransaction(List<CartItem> cart, double paymentAmount, String paymentMethod, int userId, String branchCode) {
        return processTransaction(cart, paymentAmount, 0, paymentMethod, userId, branchCode);
    }

    public String processTransaction(List<CartItem> cart, double paymentAmount, double discountAmount,
                                     String paymentMethod, int userId, String branchCode) {
        if (cart == null || cart.isEmpty()) {
            return "ERROR: Keranjang belanja kosong";
        }

        double subtotal = 0;
        for (CartItem item : cart) {
            Medicine medicine = medicineDao.findById(item.getMedicine().getId());
            if (medicine == null) {
                return "ERROR: Obat " + item.getMedicine().getName() + " tidak ditemukan";
            }
            if (medicine.getStock() < item.getQuantity()) {
                return "ERROR: Stok " + medicine.getName() + " tidak mencukupi (tersedia: "
                        + medicine.getStock() + ")";
            }
            subtotal += item.getSubtotal();
        }

        double totalAmount = Math.max(0, subtotal - discountAmount);

        if (paymentAmount < totalAmount) {
            return "ERROR: Pembayaran kurang. Total: " + String.format("%.0f", totalAmount)
                    + ", Dibayar: " + String.format("%.0f", paymentAmount);
        }

        Transaction transaction = new Transaction();
        transaction.setInvoiceNumber(transactionDao.generateInvoiceNumber(branchCode));
        transaction.setUserId(userId);
        transaction.setTotalAmount(totalAmount);
        transaction.setDiscountAmount(discountAmount);
        transaction.setPaymentAmount(paymentAmount);
        transaction.setChangeAmount(paymentAmount - totalAmount);
        transaction.setPaymentMethod(paymentMethod);
        transaction.setTransactionDate(LocalDateTime.now().toString());

        List<TransactionItem> transactionItems = new ArrayList<>();
        for (CartItem cartItem : cart) {
            TransactionItem ti = new TransactionItem();
            ti.setMedicineId(cartItem.getMedicine().getId());
            ti.setMedicineName(cartItem.getMedicine().getName());
            ti.setQuantity(cartItem.getQuantity());
            ti.setPrice(cartItem.getMedicine().getSellingPrice());
            ti.setSubtotal(cartItem.getSubtotal());
            transactionItems.add(ti);
        }
        transaction.setItems(transactionItems);

        try {
            transactionDao.save(transaction);
            return transaction.getInvoiceNumber();
        } catch (Exception e) {
            return "ERROR: Gagal memproses transaksi: " + e.getMessage();
        }
    }

    public List<Transaction> getAllTransactions() {
        return transactionDao.findAll();
    }

    public List<Transaction> getTransactionsByDateRange(String start, String end) {
        return transactionDao.findByDateRange(start, end);
    }

    public Transaction getTransactionById(int id) {
        return transactionDao.findById(id);
    }

    public double getTodaySales() {
        return transactionDao.getTotalSalesToday();
    }

    public int getTodayTransactionCount() {
        return transactionDao.getTransactionCountToday();
    }

    public List<Object[]> getTopSellingMedicines(String start, String end, int limit) {
        return transactionDao.getTopSellingMedicines(start, end, limit);
    }
}
