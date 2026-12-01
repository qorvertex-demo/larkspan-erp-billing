package com.larkspan.erp.billing;

/** Parameter object for usp_PostInvoice: IN order number, OUT invoice number. */
public class PostInvoice {

    private String orderNumber;
    private Integer invoiceNo;

    public PostInvoice() {
    }

    public PostInvoice(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Integer getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(Integer invoiceNo) {
        this.invoiceNo = invoiceNo;
    }
}
