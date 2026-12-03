package service;

/** SRP: the only job of this class is to calculate fees (in Assignment 4 this was inside AppointmentController). */
public class FeeCalculator {
    private double onlineChargeRate;

    public FeeCalculator(double onlineChargeRate) {
        this.onlineChargeRate = onlineChargeRate;
    }

    // Constructor 2 (overloaded): default 2 % online charge
    public FeeCalculator() {
        this(0.02);
    }

    public double calculateTotal(double fee, boolean payOnline) {
        if (!payOnline) {
            return fee;
        }
        return fee + fee * onlineChargeRate;
    }

    public double getOnlineChargeRate() { return onlineChargeRate; }
    public void setOnlineChargeRate(double onlineChargeRate) { this.onlineChargeRate = onlineChargeRate; }
}
