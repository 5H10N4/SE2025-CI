package com.accountbook.model;

import java.util.Date;

public class Transaction {
    private int id;
    private final double amount;
    private final String type; // "收入" 或 "支出"
    private final Category category;
    private final Date date;
    private final String notes;

    public Transaction(int id, double amount, String type, Category category, String notes) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = new Date();
        this.notes = notes;
    }

    // 简化的getter和setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public double getAmount() { return amount; }
    public String getType() { return type; }
    public Category getCategory() { return category; }
    // Return a defensive copy of the mutable Date to avoid exposing internal representation
    public Date getDate() { return date == null ? null : new Date(date.getTime()); }
    public String getNotes() { return notes; }

    @Override
    public String toString() {
        return String.format("%s - %s: %.2f (%s)",
                category.getName(), type, amount, notes);
    }
}