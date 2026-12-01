package com.larkspan.erp.billing;

import java.math.BigDecimal;
import java.util.Date;

public class OpenInvoice {

    private int invoiceNo;
    private String customerNo;
    private String customerName;
    private String billingEmail;
    private Date dueDate;
    private BigDecimal balance;

    public int getInvoiceNo() {
        return invoiceNo;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getBillingEmail() {
        return billingEmail;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
