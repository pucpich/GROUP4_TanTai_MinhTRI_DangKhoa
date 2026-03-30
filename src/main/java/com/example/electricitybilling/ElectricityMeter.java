package com.example.electricitybilling;

public class ElectricityMeter {
    private String meterId;
    private String customerId;
    private double currentReading;
    private double previousReading;

    public ElectricityMeter(String meterId, String customerId) {
        this.meterId = meterId;
        this.customerId = customerId;
        this.currentReading = 0.0;
        this.previousReading = 0.0;
    }

    // Getters and setters
    public String getMeterId() { return meterId; }
    public void setMeterId(String meterId) { this.meterId = meterId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public double getCurrentReading() { return currentReading; }
    public void setCurrentReading(double currentReading) { this.currentReading = currentReading; }

    public double getPreviousReading() { return previousReading; }
    public void setPreviousReading(double previousReading) { this.previousReading = previousReading; }

    public double getConsumption() {
        return currentReading - previousReading;
    }

    @Override
    public String toString() {
        return "ElectricityMeter{" +
                "meterId='" + meterId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", currentReading=" + currentReading +
                ", previousReading=" + previousReading +
                '}';
    }
}