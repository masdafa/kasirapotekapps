package com.kasirapotek.model;

public class StockAdjustment {

    public static final String TYPE_TAMBAH = "TAMBAH";
    public static final String TYPE_KURANG = "KURANG";
    public static final String TYPE_OPNAME = "OPNAME";

    private int id;
    private int medicineId;
    private String medicineName;
    private String type;
    private int quantityBefore;
    private int quantityChange;
    private int quantityAfter;
    private String reason;
    private int userId;
    private String userName;
    private String createdAt;

    public StockAdjustment() {}

    public StockAdjustment(int id, int medicineId, String medicineName, String type,
                            int quantityBefore, int quantityChange, int quantityAfter,
                            String reason, int userId, String userName, String createdAt) {
        this.id = id;
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.type = type;
        this.quantityBefore = quantityBefore;
        this.quantityChange = quantityChange;
        this.quantityAfter = quantityAfter;
        this.reason = reason;
        this.userId = userId;
        this.userName = userName;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getQuantityBefore() { return quantityBefore; }
    public void setQuantityBefore(int quantityBefore) { this.quantityBefore = quantityBefore; }

    public int getQuantityChange() { return quantityChange; }
    public void setQuantityChange(int quantityChange) { this.quantityChange = quantityChange; }

    public int getQuantityAfter() { return quantityAfter; }
    public void setQuantityAfter(int quantityAfter) { this.quantityAfter = quantityAfter; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
