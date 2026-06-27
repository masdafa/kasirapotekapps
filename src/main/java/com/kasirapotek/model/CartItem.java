package com.kasirapotek.model;

public class CartItem {

    private Medicine medicine;
    private int quantity;
    private double subtotal;

    public CartItem(Medicine medicine, int quantity) {
        this.medicine = medicine;
        this.quantity = quantity;
        this.subtotal = medicine.getSellingPrice() * quantity;
    }

    public void updateQuantity(int qty) {
        this.quantity = qty;
        this.subtotal = medicine.getSellingPrice() * qty;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.subtotal = medicine.getSellingPrice() * quantity;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}
