package com.larkspan.erp.billing;

import java.util.logging.Logger;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.TextMessage;

import org.apache.ibatis.session.SqlSession;

/**
 * Every order erp-order-service takes is invoiced here. A durable subscription,
 * so orders submitted while billing is down are invoiced when it returns. A
 * failure rolls back and the message is redelivered; the procedure is
 * idempotent per order, so redelivery cannot invoice twice.
 */
@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/topic/OrderSubmitted"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "erp-billing"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "erp-billing")
})
public class OrderSubmittedListener implements MessageListener {

    private static final Logger LOG = Logger.getLogger(OrderSubmittedListener.class.getName());

    @Inject
    private MyBatis mybatis;

    @Inject
    private InvoicePostedPublisher publisher;

    @Override
    public void onMessage(Message message) {
        SubmittedOrder order;
        try {
            order = SubmittedOrder.parse(((TextMessage) message).getText());
        } catch (JMSException | ClassCastException | IllegalArgumentException e) {
            // A message billing cannot read will never become readable; do not redeliver it forever.
            LOG.severe("OrderSubmitted message dropped: " + e.getMessage());
            return;
        }
        try (SqlSession session = mybatis.open()) {
            int invoiceNo = new Billing(session.getMapper(InvoiceMapper.class), publisher).invoice(order);
            LOG.info("invoiced " + order.getOrderNumber() + " as " + invoiceNo);
        }
    }
}
