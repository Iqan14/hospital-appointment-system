package model;

/** Proof of a successful payment; implements the Exportable interface (Assignment 3: Receipt). */
public class Receipt implements Exportable {
    private String receiptNo;
    private String issuedAt;
    private double amount;
    private String patientName;
    private String transactionRef;

    public Receipt(String receiptNo, double amount, String patientName) {
        this(receiptNo, amount, patientName, "2026-11-22");
    }

    public Receipt(String receiptNo, double amount, String patientName, String issuedAt) {
        this.receiptNo = receiptNo;
        this.amount = amount;
        this.patientName = patientName;
        this.issuedAt = issuedAt;
        this.transactionRef = "none";
    }

    public void generate(Payment p) {
        this.amount = p.getAmount();
        this.transactionRef = p.getTransactionRef();
    }

    public String getDetails() {
        return "Receipt " + receiptNo + " | " + patientName + " | Rs. " + amount + " | " + issuedAt;
    }

    // Exportable: printable text of the receipt (the amount is also shown as a whole number)
    public String export() {
        int wholeRupees = (int) amount;
        return "----- PAYMENT RECEIPT -----\n"
             + "Receipt no : " + receiptNo + "\n"
             + "Patient    : " + patientName + "\n"
             + "Amount     : Rs. " + amount + " (about Rs. " + wholeRupees + ")\n"
             + "Txn ref    : " + transactionRef + "\n"
             + "Issued on  : " + issuedAt + "\n"
             + "---------------------------";
    }

    public String getTitle() {
        return "Receipt " + receiptNo;
    }

    public String getReceiptNo() { return receiptNo; }
    public String getIssuedAt() { return issuedAt; }
    public double getAmount() { return amount; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
}
