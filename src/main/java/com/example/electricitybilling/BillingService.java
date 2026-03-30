package com.example.electricitybilling;

import java.time.LocalDate;
import java.util.*;

public class BillingService {
    private List<Customer> customers = new ArrayList<>();
    private List<ElectricityMeter> meters = new ArrayList<>();
    private List<Bill> bills = new ArrayList<>();

    // ── Customers ──────────────────────────────────────────
    public void addCustomer(Customer c) { customers.add(c); }

    public boolean removeCustomer(String id) {
        Customer c = findCustomer(id);
        if (c == null) return false;
        customers.remove(c);
        return true;
    }

    public Customer findCustomer(String id) {
        return customers.stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);
    }

    public List<Customer> getCustomers() { return Collections.unmodifiableList(customers); }

    // ── Meters ──────────────────────────────────────────────
    public void addMeter(ElectricityMeter m) { meters.add(m); }

    public ElectricityMeter findMeter(String meterId) {
        return meters.stream().filter(m -> m.getMeterId().equals(meterId)).findFirst().orElse(null);
    }

    public List<ElectricityMeter> getMeters() { return Collections.unmodifiableList(meters); }

    public boolean updateMeterReading(String meterId, double newReading) {
        ElectricityMeter m = findMeter(meterId);
        if (m == null || newReading < m.getCurrentReading()) return false;
        m.setPreviousReading(m.getCurrentReading());
        m.setCurrentReading(newReading);
        return true;
    }

    // ── Bills ────────────────────────────────────────────────
    public Bill generateBill(String customerId, String meterId) {
        Customer customer = findCustomer(customerId);
        ElectricityMeter meter = meters.stream()
                .filter(m -> m.getMeterId().equals(meterId) && m.getCustomerId().equals(customerId))
                .findFirst().orElse(null);

        if (customer == null || meter == null)
            throw new IllegalArgumentException("Không tìm thấy khách hàng hoặc đồng hồ điện!");

        double consumption = meter.getConsumption();
        double amount = calcTieredAmount(consumption);
        String billId = "HD-" + System.currentTimeMillis();
        Bill bill = new Bill(billId, customer, meter, amount, LocalDate.now().plusDays(30));
        bills.add(bill);
        return bill;
    }

    // Biểu giá điện bậc thang (VND/kWh)
    private double calcTieredAmount(double kwh) {
        if (kwh <= 0) return 0;
        double total = 0;
        double[] limits = {50, 50, 100, 100, 100, Double.MAX_VALUE};
        double[] rates  = {1678, 1734, 2014, 2536, 2834, 2927};
        for (int i = 0; i < limits.length && kwh > 0; i++) {
            double use = Math.min(kwh, limits[i]);
            total += use * rates[i];
            kwh -= use;
        }
        return total;
    }

    public boolean payBill(String billId) {
        Bill b = bills.stream().filter(x -> x.getBillId().equals(billId)).findFirst().orElse(null);
        if (b == null || b.isPaid()) return false;
        b.setPaid(true);
        b.setPaidDate(LocalDate.now());
        return true;
    }

    public List<Bill> getBills() { return Collections.unmodifiableList(bills); }

    // ── Stats ────────────────────────────────────────────────
    public double getTotalRevenue() {
        return bills.stream().filter(Bill::isPaid).mapToDouble(Bill::getAmount).sum();
    }

    public long getUnpaidCount() {
        return bills.stream().filter(b -> !b.isPaid()).count();
    }
}