package com.app.fintrakr.model;

public class Transaction {
    private int id;
    private String title;
    private double amount;
    private String type; // "entrada" ou "saida"
    private long date;   // timestamp em milissegundos

    public Transaction(int id, String title, double amount, String type, long date) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.date = date;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public double getAmount() { return amount; }
    public String getType() { return type; }
    public long getDate() { return date; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setType(String type) { this.type = type; }
    public void setDate(long date) { this.date = date; }
}
