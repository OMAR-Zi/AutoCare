package com.example.autocare;

public class MaintenanceRecord {

    private int id;
    private String type;
    private String date;
    private int mileage;
    private double cost;
    private String notes;

    public MaintenanceRecord(int id, String type, String date,
                             int mileage, double cost, String notes) {
        this.id = id;
        this.type = type;
        this.date = date;
        this.mileage = mileage;
        this.cost = cost;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getDate() {
        return date;
    }

    public int getMileage() {
        return mileage;
    }

    public double getCost() {
        return cost;
    }

    public String getNotes() {
        return notes;
    }
}
