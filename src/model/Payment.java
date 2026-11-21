package model;

/** Online payment of the consultation fee (Assignment 3: Payment). */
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
    private String payerName;

    public Payment(String paymentId, double amount, String method, String payerName) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.method = method;
        this.payerName = payerName;
        this.status = PENDING;
        this.transactionRef = "none";
    }

    // overloaded: the default method is CARD
    public Payment(String paymentId, double amount, String payerName) {
        this(paymentId, amount, "CARD", payerName);
    }

    public boolean process(PaymentGateway gw) {
        String ref = gw.sendPaymentRequest(amount, method);
        if (ref.equals("DECLINED")) {
            status = FAILED;
            return false;
        }
        transactionRef = ref;
        if (gw.getPaymentStatus(ref).equals("SUCCESS")) {
            status = PAID;
            return true;
        }
        status = FAILED;
        return false;
    }

    public boolean refund(PaymentGateway gw) {
        if (status.equals(PAID) && gw.requestRefund(transactionRef, amount)) {
            status = REFUNDED;
            return true;
        }
        return false;
    }

    public Receipt generateReceipt() {
        if (status.equals(PAID)) {
            Receipt r = new Receipt("RC-" + paymentId, amount, payerName);
            r.generate(this);
            return r;
        }
        return null;
    }

    public String getStatus() { return status; }
    public String getPaymentId() { return paymentId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getTransactionRef() { return transactionRef; }
    public String getPayerName() { return payerName; }
}
