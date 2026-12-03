package model;

public class Payment {
    public static final String PENDING = "PENDING";
    public static final String PAID = "PAID";
    public static final String FAILED = "FAILED";
    public static final String REFUNDED = "REFUNDED";

    private String paymentId;
    private double amount;
    private String method;
    private String status;
    private String transactionRef;
    private String paidAt;
    private String payerName;

    public Payment(String paymentId, double amount, String method, String payerName) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.method = method;
        this.payerName = payerName;
        this.status = PENDING;
    }

    // Constructor 2 (overloaded)
    public Payment(String paymentId, double amount, String method) {
        this(paymentId, amount, method, "unknown");
    }

    /** DIP: depends on the PaymentProcessor interface, not on the concrete PaymentGateway. */
    public boolean process(PaymentProcessor gateway) {
        transactionRef = gateway.sendPaymentRequest(amount, method);
        if (transactionRef != null && gateway.getPaymentStatus(transactionRef).equals("SUCCESS")) {
            status = PAID;
            paidAt = "2026-11-22";
            return true;
        }
        status = FAILED;
        return false;
    }

    public boolean refund(PaymentProcessor gateway) {
        if (status.equals(PAID) && gateway.requestRefund(transactionRef, amount)) {
            status = REFUNDED;
            return true;
        }
        return false;
    }

    public Receipt generateReceipt() {
        if (status.equals(PAID)) {
            return new Receipt(this);
        }
        return null;
    }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getStatus() { return status; }
    public String getTransactionRef() { return transactionRef; }
    public String getPaidAt() { return paidAt; }
    public String getPayerName() { return payerName; }
    public void setPayerName(String payerName) { this.payerName = payerName; }
}
