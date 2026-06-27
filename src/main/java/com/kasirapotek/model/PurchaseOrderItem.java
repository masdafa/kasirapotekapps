package com.kasirapotek.model;

public class PurchaseOrderItem {
    private int id;
    private int poId;
    private int medicineId;
    private String medicineName;
    private int quantity;
    private double purchasePrice;
    private double subtotal;

    public PurchaseOrderItem() {}

    public PurchaseOrderItem(int medicineId, String medicineName, int quantity, double purchasePrice) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.subtotal = quantity * purchasePrice;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPoId() { return poId; }
    public void setPoId(int poId) { this.poId = poId; }

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.subtotal = this.purchasePrice * quantity;
    }

    public double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
        this.subtotal = this.quantity * purchasePrice;
    }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}
