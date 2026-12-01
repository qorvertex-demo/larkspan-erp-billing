package com.larkspan.erp.billing;

import javax.annotation.Resource;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.jms.JMSContext;
import javax.jms.Queue;

/** Tells erp-order-service an order has been invoiced. */
@ApplicationScoped
public class InvoicePostedPublisher implements Billing.Notifier {

    @Inject
    private JMSContext jms;

    @Resource(lookup = "java:/jms/queue/InvoicePosted")
    private Queue invoicePosted;

    @Override
    public void invoicePosted(String orderNumber, int invoiceNo) {
        jms.createProducer()
                .setProperty("orderNumber", orderNumber)
                .setProperty("invoiceNo", invoiceNo)
                .send(invoicePosted, "");
    }
}
