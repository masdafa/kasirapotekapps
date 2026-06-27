package com.kasirapotek.service;

import com.kasirapotek.dao.SupplierDao;
import com.kasirapotek.model.Supplier;

import java.util.List;

public class SupplierService {

    private final SupplierDao dao = new SupplierDao();

    public List<Supplier> getAllSuppliers() {
        return dao.findAll();
    }

    public Supplier getSupplierById(int id) {
        return dao.findById(id);
    }

    public String saveSupplier(Supplier s) {
        if (s.getName() == null || s.getName().trim().isEmpty()) return "Nama supplier tidak boleh kosong.";
        if (s.getCode() == null || s.getCode().trim().isEmpty()) return "Kode supplier tidak boleh kosong.";
        if (dao.codeExists(s.getCode().trim())) return "Kode supplier sudah digunakan.";
        try {
            dao.save(s);
            return null;
        } catch (Exception e) {
            return "Gagal menyimpan supplier: " + e.getMessage();
        }
    }

    public String updateSupplier(Supplier s) {
        if (s.getName() == null || s.getName().trim().isEmpty()) return "Nama supplier tidak boleh kosong.";
        if (s.getCode() == null || s.getCode().trim().isEmpty()) return "Kode supplier tidak boleh kosong.";
        try {
            dao.update(s);
            return null;
        } catch (Exception e) {
            return "Gagal mengupdate supplier: " + e.getMessage();
        }
    }

    public String deleteSupplier(int id) {
        try {
            dao.delete(id);
            return null;
        } catch (Exception e) {
            return "Gagal menghapus supplier: " + e.getMessage();
        }
    }
}
