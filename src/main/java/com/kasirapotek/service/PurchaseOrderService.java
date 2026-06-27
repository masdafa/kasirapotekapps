package com.kasirapotek.service;

import com.kasirapotek.dao.PurchaseOrderDao;
import com.kasirapotek.model.PurchaseOrder;
import com.kasirapotek.model.PurchaseOrderItem;

import java.util.List;

public class PurchaseOrderService {

    private final PurchaseOrderDao dao = new PurchaseOrderDao();

    public List<PurchaseOrder> getAllPurchaseOrders() {
        return dao.findAll();
    }

    public PurchaseOrder getPurchaseOrderById(int id) {
        return dao.findById(id);
    }

    public String savePurchaseOrder(PurchaseOrder po) {
        if (po.getSupplierId() <= 0) return "Supplier harus dipilih.";
        if (po.getItems() == null || po.getItems().isEmpty()) return "Minimal satu item harus ditambahkan.";

        double total = po.getItems().stream().mapToDouble(PurchaseOrderItem::getSubtotal).sum();
        po.setTotalAmount(total);
        po.setPoNumber(dao.generatePoNumber());

        try {
            dao.save(po);
            return null;
        } catch (Exception e) {
            return "Gagal menyimpan Purchase Order: " + e.getMessage();
        }
    }

    /** Mark as received and update stock */
    public String receivePurchaseOrder(int poId) {
        try {
            dao.receivePurchaseOrder(poId);
            return null;
        } catch (Exception e) {
            return "Gagal menerima PO: " + e.getMessage();
        }
    }

    public String cancelPurchaseOrder(int poId) {
        try {
            dao.cancelPurchaseOrder(poId);
            return null;
        } catch (Exception e) {
            return "Gagal membatalkan PO: " + e.getMessage();
        }
    }
}
