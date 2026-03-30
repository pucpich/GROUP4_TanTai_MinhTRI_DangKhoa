package com.example.electricitybilling;

import java.time.LocalDate;

public class Bill {
    private String billId;
    private Customer customer;
    private ElectricityMeter meter;
    private double amount;
    private LocalDate dueDate;
    private boolean isPaid;
    private LocalDate paidDate;

    public Bill(String billId, Customer customer, ElectricityMeter meter, double amount, LocalDate dueDate) {
        this.billId = billId;
        this.customer = customer;
        this.meter = meter;
        this.amount = amount;
        this.dueDate = dueDate;
        this.isPaid = false;
    }

    public String getBillId() { return billId; }
    public Customer getCustomer() { return customer; }
    public ElectricityMeter getMeter() { return meter; }
    public double getAmount() { return amount; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isPaid() { return isPaid; }
    public void setPaid(boolean paid) { this.isPaid = paid; }
    public LocalDate getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDate paidDate) { this.paidDate = paidDate; }

    @Override
    public String toString() {
        return "Bill{billId='" + billId + "', customer=" + customer.getName() +
               ", amount=" + amount + ", dueDate=" + dueDate + ", paid=" + isPaid + "}";
    }
}