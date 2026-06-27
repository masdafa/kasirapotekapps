package com.kasirapotek.service;

import com.kasirapotek.dao.StockAdjustmentDao;
import com.kasirapotek.model.Medicine;
import com.kasirapotek.model.StockAdjustment;

import java.util.List;

public class StockAdjustmentService {

    private final StockAdjustmentDao dao = new StockAdjustmentDao();
    private final MedicineService medicineService = new MedicineService();

    /**
     * Adjust stock with validation.
     * @param medicineId   target medicine
     * @param type         TAMBAH / KURANG / OPNAME
     * @param quantityChange   amount to add/remove (for OPNAME: the target final stock)
     * @param reason       description/reason
     * @param userId       who is doing the adjustment
     * @return null on success, error message on failure
     */
    public String adjustStock(int medicineId, String type, int quantityChange, String reason, int userId) {
        Medicine medicine = medicineService.getMedicineById(medicineId);
        if (medicine == null) return "Obat tidak ditemukan.";

        int before = medicine.getStock();
        int after;

        if (StockAdjustment.TYPE_TAMBAH.equals(type)) {
            if (quantityChange <= 0) return "Jumlah tambahan harus lebih dari 0.";
            after = before + quantityChange;
        } else if (StockAdjustment.TYPE_KURANG.equals(type)) {
            if (quantityChange <= 0) return "Jumlah pengurangan harus lebih dari 0.";
            if (quantityChange > before) return "Jumlah pengurangan melebihi stok tersedia (" + before + ").";
            after = before - quantityChange;
        } else if (StockAdjustment.TYPE_OPNAME.equals(type)) {
            if (quantityChange < 0) return "Stok hasil opname tidak boleh negatif.";
            after = quantityChange;
        } else {
            return "Tipe penyesuaian tidak valid.";
        }

        StockAdjustment adj = new StockAdjustment();
        adj.setMedicineId(medicineId);
        adj.setMedicineName(medicine.getName());
        adj.setType(type);
        adj.setQuantityBefore(before);
        adj.setQuantityChange(StockAdjustment.TYPE_OPNAME.equals(type) ? (after - before) : quantityChange);
        adj.setQuantityAfter(after);
        adj.setReason(reason != null ? reason : "");
        adj.setUserId(userId);

        try {
            dao.save(adj);
            return null;
        } catch (Exception e) {
            return "Gagal menyimpan penyesuaian stok: " + e.getMessage();
        }
    }

    public List<StockAdjustment> getAllAdjustments() {
        return dao.findAll();
    }

    public List<StockAdjustment> getAdjustmentsByMedicine(int medicineId) {
        return dao.findByMedicineId(medicineId);
    }
}
