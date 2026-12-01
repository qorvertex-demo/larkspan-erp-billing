package com.larkspan.erp.billing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.math.BigDecimal;

import org.junit.Test;

public class SubmittedOrderTest {

    @Test
    public void readsTheOrderFromTheMessage() {
        SubmittedOrder o = SubmittedOrder.parse(
                "<OrderSubmitted orderNumber=\"E0001234\" customerNo=\"C-000042\" total=\"178.90\" source=\"PARTNER\">"
                        + "<Line sku=\"TNT-2P-GRN\" quantity=\"1\" unitPrice=\"129.90\"/></OrderSubmitted>");
        assertEquals("E0001234", o.getOrderNumber());
        assertEquals("C-000042", o.getCustomerNo());
        assertEquals(new BigDecimal("178.90"), o.getTotal());
    }

    @Test
    public void refusesAnotherMessage() {
        try {
            SubmittedOrder.parse("<InvoicePosted/>");
            fail();
        } catch (IllegalArgumentException expected) {
            assertEquals("not an OrderSubmitted message: <InvoicePosted>", expected.getMessage());
        }
    }

    @Test
    public void refusesAMessageWithoutAnOrderNumber() {
        try {
            SubmittedOrder.parse("<OrderSubmitted customerNo=\"C-000042\" total=\"1.00\"/>");
            fail();
        } catch (IllegalArgumentException expected) {
            assertEquals("OrderSubmitted without orderNumber", expected.getMessage());
        }
    }

    @Test
    public void refusesADoctype() {
        try {
            SubmittedOrder.parse("<!DOCTYPE x [<!ENTITY e SYSTEM \"file:///etc/passwd\">]><OrderSubmitted orderNumber=\"&e;\"/>");
            fail();
        } catch (IllegalArgumentException expected) {
            assertEquals("unreadable OrderSubmitted message", expected.getMessage());
        }
    }
}
