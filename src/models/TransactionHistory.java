/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package models;

/**
 *
 * @author ADVAN
 */

public class TransactionHistory {
    private String invoiceNumber;
    private String transactionDate;
    private double subTotal;
    private double tax;
    private double grandTotal;

    public TransactionHistory(String invoiceNumber, String transactionDate, double subTotal, double tax, double grandTotal) {
        this.invoiceNumber = invoiceNumber;
        this.transactionDate = transactionDate;
        this.subTotal = subTotal;
        this.tax = tax;
        this.grandTotal = grandTotal;
    }

    public String getInvoiceNumber() { return invoiceNumber; }
    public String getTransactionDate() { return transactionDate; }
    public double getSubTotal() { return subTotal; }
    public double getTax() { return tax; }
    public double getGrandTotal() { return grandTotal; }
}