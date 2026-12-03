package model;

public class Receipt implements Exportable {
    private String receiptNo;
    private String issuedAt;
    private double amount;
    private String patientName;
    private String transactionRef;

    public Receipt(String receiptNo, String issuedAt, double amount, String patientName, String transactionRef) {
        this.receiptNo = receiptNo;
        this.issuedAt = issuedAt;
        this.amount = amount;
        this.patientName = patientName;
        this.transactionRef = transactionRef;
    }

    // Constructor 2 (overloaded): built from a successful payment
    public Receipt(Payment p) {
        this("RC-" + p.getPaymentId(), p.getPaidAt(), p.getAmount(), p.getPayerName(), p.getTransactionRef());
    }

    @Override
    public String export() {
        int wholeRupees = (int) amount;      // casting
        return "----- PAYMENT RECEIPT -----\n"
                + "Receipt no : " + receiptNo + "\n"
                + "Patient    : " + patientName + "\n"
                + "Amount     : Rs. " + amount + " (about Rs. " + wholeRupees + ")\n"
                + "Txn ref    : " + transactionRef + "\n"
                + "Issued on  : " + issuedAt + "\n"
                + "---------------------------";
    }

    @Override
    public String getTitle() { return "Receipt " + receiptNo; }

    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }
    public String getIssuedAt() { return issuedAt; }
    public void setIssuedAt(String issuedAt) { this.issuedAt = issuedAt; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }
}
