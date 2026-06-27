package com.kasirapotek.service;

import com.kasirapotek.dao.MedicineDao;
import com.kasirapotek.model.Medicine;

import java.util.List;

public class MedicineService {

    private final MedicineDao medicineDao;

    public MedicineService() {
        this.medicineDao = new MedicineDao();
    }

    public List<Medicine> getAllMedicines() {
        return medicineDao.findAll();
    }

    public List<Medicine> searchMedicines(String keyword) {
        return medicineDao.search(keyword);
    }

    public Medicine getMedicineById(int id) {
        return medicineDao.findById(id);
    }

    public String saveMedicine(Medicine med) {
        if (med.getName() == null || med.getName().trim().isEmpty()) {
            return "Nama obat tidak boleh kosong";
        }
        if (med.getCode() == null || med.getCode().trim().isEmpty()) {
            return "Kode obat tidak boleh kosong";
        }
        if (med.getSellingPrice() <= 0) {
            return "Harga jual harus lebih dari 0";
        }
        if (med.getStock() < 0) {
            return "Stok tidak boleh negatif";
        }
        if (medicineDao.codeExists(med.getCode().trim())) {
            return "Kode obat sudah digunakan";
        }

        try {
            medicineDao.save(med);
            return null;
        } catch (Exception e) {
            return "Gagal menyimpan obat: " + e.getMessage();
        }
    }

    public String updateMedicine(Medicine med) {
        if (med.getName() == null || med.getName().trim().isEmpty()) {
            return "Nama obat tidak boleh kosong";
        }
        if (med.getCode() == null || med.getCode().trim().isEmpty()) {
            return "Kode obat tidak boleh kosong";
        }
        if (med.getSellingPrice() <= 0) {
            return "Harga jual harus lebih dari 0";
        }
        if (med.getStock() < 0) {
            return "Stok tidak boleh negatif";
        }

        Medicine existing = medicineDao.findByCode(med.getCode().trim());
        if (existing != null && existing.getId() != med.getId()) {
            return "Kode obat sudah digunakan";
        }

        try {
            medicineDao.update(med);
            return null;
        } catch (Exception e) {
            return "Gagal memperbarui obat: " + e.getMessage();
        }
    }

    public String deleteMedicine(int id) {
        try {
            medicineDao.delete(id);
            return null;
        } catch (Exception e) {
            return "Gagal menghapus obat: " + e.getMessage();
        }
    }

    public List<Medicine> getLowStockMedicines() {
        return medicineDao.findLowStock(10);
    }

    public int getTotalMedicineCount() {
        return medicineDao.getTotalCount();
    }

    public List<Medicine> getExpiringSoonMedicines(int days) {
        return medicineDao.findExpiringSoon(days);
    }

    public double getTotalInventoryValue() {
        return medicineDao.getTotalInventoryValue();
    }
}
