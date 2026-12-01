package com.larkspan.erp.billing;

import java.util.List;

/** MyBatis mapper; the SQL is in InvoiceMapper.xml beside this interface's package. */
public interface InvoiceMapper {

    /** Runs erp.usp_PostInvoice; sets {@link PostInvoice#getInvoiceNo()} from the OUT parameter. */
    void postInvoice(PostInvoice call);

    /** Invoices with a balance still owed, oldest first, for the dunning run. */
    List<OpenInvoice> openInvoices(int olderThanDays);
}
