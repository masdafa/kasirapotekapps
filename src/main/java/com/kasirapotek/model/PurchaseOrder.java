package com.kasirapotek.model;

import java.util.ArrayList;
import java.util.List;

public class PurchaseOrder {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_RECEIVED = "DITERIMA";
    public static final String STATUS_CANCELLED = "DIBATALKAN";

    private int id;
    private String poNumber;
    private int supplierId;
    private String supplierName;
    private String status;
    private double totalAmount;
    private String notes;
    private String orderDate;
    private String receivedDate;
    private int userId;
    private String userName;
    private List<PurchaseOrderItem> items = new ArrayList<>();

    public PurchaseOrder() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPoNumber() { return poNumber; }
    public void setPoNumber(String poNumber) { this.poNumber = poNumber; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }

    public String getReceivedDate() { return receivedDate; }
    public void setReceivedDate(String receivedDate) { this.receivedDate = receivedDate; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public List<PurchaseOrderItem> getItems() { return items; }
    public void setItems(List<PurchaseOrderItem> items) { this.items = items; }
}
