package com.larkspan.erp.billing;

/**
 * Invoices one submitted order and reports the invoice. Kept free of the
 * container so it can be tested on its own; the MDB supplies the mapper and the
 * publisher.
 */
public class Billing {

    /** Where the invoice number goes once it exists. */
    public interface Notifier {
        void invoicePosted(String orderNumber, int invoiceNo);
    }

    private final InvoiceMapper invoices;
    private final Notifier notifier;

    public Billing(InvoiceMapper invoices, Notifier notifier) {
        this.invoices = invoices;
        this.notifier = notifier;
    }

    public int invoice(SubmittedOrder order) {
        PostInvoice call = new PostInvoice(order.getOrderNumber());
        invoices.postInvoice(call);
        if (call.getInvoiceNo() == null) {
            throw new IllegalStateException("usp_PostInvoice returned no invoice for " + order.getOrderNumber());
        }
        notifier.invoicePosted(order.getOrderNumber(), call.getInvoiceNo());
        return call.getInvoiceNo();
    }
}
