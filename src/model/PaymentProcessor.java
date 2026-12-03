package model;

/**
 * Abstraction of the external payment provider (DIP).
 * High-level classes (Payment, AppointmentService) depend on this interface,
 * not on the concrete PaymentGateway.
 */
public interface PaymentProcessor {
    String sendPaymentRequest(double amount, String method);   // returns a transaction reference or null
    String getPaymentStatus(String txnRef);                    // "SUCCESS" or "FAILED"
    boolean requestRefund(String txnRef, double amount);
    String[] getSupportedMethods();
}
