package model;

/** Boundary class that hides the external payment provider (Assignment 3: PaymentGateway). */
public class PaymentGateway {
    private String gatewayUrl;
    private String merchantId;
    private int timeoutSec;
    private int txnCounter;

    public PaymentGateway(String gatewayUrl, String merchantId, int timeoutSec) {
        this.gatewayUrl = gatewayUrl;
        this.merchantId = merchantId;
        this.timeoutSec = timeoutSec;
        this.txnCounter = 1000;
    }

    public PaymentGateway() {
        this("https://pay.example.com", "HOSP-001", 30);
    }

    // simulated provider: CARD and WALLET are accepted, anything else is declined
    public String sendPaymentRequest(double amount, String method) {
        boolean validMethod = method.equals("CARD") || method.equals("WALLET");
        if (amount > 0 && validMethod) {
            txnCounter++;
            return "TXN" + txnCounter;
        }
        return "DECLINED";
    }

    public String getPaymentStatus(String txnRef) {
        if (txnRef.startsWith("TXN")) {
            return "SUCCESS";
        }
        return "FAILED";
    }

    public boolean requestRefund(String txnRef, double amount) {
        return txnRef.startsWith("TXN") && amount > 0;
    }

    public String getGatewayUrl() { return gatewayUrl; }
    public void setGatewayUrl(String gatewayUrl) { this.gatewayUrl = gatewayUrl; }
    public String getMerchantId() { return merchantId; }
    public int getTimeoutSec() { return timeoutSec; }
    public void setTimeoutSec(int timeoutSec) { this.timeoutSec = timeoutSec; }
}
