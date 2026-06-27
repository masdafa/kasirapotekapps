package com.kasirapotek.model;

import java.util.ArrayList;
import java.util.List;

public class Transaction {

    private int id;
    private String invoiceNumber;
    private int userId;
    private String userName;
    private double totalAmount;
    private double discountAmount;
    private double paymentAmount;
    private double changeAmount;
    private String paymentMethod;
    private String transactionDate;
    private List<TransactionItem> items;

    public Transaction() {
        this.items = new ArrayList<>();
    }

    public Transaction(int id, String invoiceNumber, int userId, String userName,
                       double totalAmount, double paymentAmount, double changeAmount,
                       String paymentMethod, String transactionDate, List<TransactionItem> items) {
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.userId = userId;
        this.userName = userName;
        this.totalAmount = totalAmount;
        this.paymentAmount = paymentAmount;
        this.changeAmount = changeAmount;
        this.paymentMethod = paymentMethod;
        this.transactionDate = transactionDate;
        this.items = items != null ? items : new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public double getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(double paymentAmount) {
        this.paymentAmount = paymentAmount;
    }

    public double getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(double changeAmount) {
        this.changeAmount = changeAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(String transactionDate) {
        this.transactionDate = transactionDate;
    }

    public List<TransactionItem> getItems() {
        return items;
    }

    public void setItems(List<TransactionItem> items) {
        this.items = items;
    }
}
