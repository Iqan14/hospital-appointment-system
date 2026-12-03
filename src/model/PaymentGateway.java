package model;

/** Boundary class that simulates the external payment provider. */
public class PaymentGateway implements PaymentProcessor {
    private String gatewayUrl;
    private String merchantId;
    private int timeoutSec;
    private String[] supportedMethods;
    private int txnCounter = 1000;

    public PaymentGateway(String gatewayUrl, String merchantId, String[] supportedMethods) {
        this.gatewayUrl = gatewayUrl;
        this.merchantId = merchantId;
        this.supportedMethods = supportedMethods;
        this.timeoutSec = 30;
    }

    // Constructor 2 (overloaded): default provider that accepts CARD and WALLET
    public PaymentGateway() {
        this("https://pay.hospital.local", "HOSP-001", new String[] { "CARD", "WALLET" });
    }

    @Override
    public String sendPaymentRequest(double amount, String method) {
        if (amount <= 0 || !isSupported(method)) {
            return null;
        }
        txnCounter++;
        return "TXN" + txnCounter;
    }

    @Override
    public String getPaymentStatus(String txnRef) {
        return txnRef == null ? "FAILED" : "SUCCESS";
    }

    @Override
    public boolean requestRefund(String txnRef, double amount) {
        return txnRef != null && amount > 0;
    }

    @Override
    public String[] getSupportedMethods() {
        String[] copy = new String[supportedMethods.length];
        for (int i = 0; i < copy.length; i++) {
            copy[i] = supportedMethods[i];
        }
        return copy;
    }

    private boolean isSupported(String method) {
        if (method == null) {
            return false;
        }
        for (int i = 0; i < supportedMethods.length; i++) {
            if (supportedMethods[i].equalsIgnoreCase(method)) {
                return true;
            }
        }
        return false;
    }

    public String getGatewayUrl() { return gatewayUrl; }
    public void setGatewayUrl(String gatewayUrl) { this.gatewayUrl = gatewayUrl; }
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }
    public int getTimeoutSec() { return timeoutSec; }
    public void setTimeoutSec(int timeoutSec) { this.timeoutSec = timeoutSec; }
}
