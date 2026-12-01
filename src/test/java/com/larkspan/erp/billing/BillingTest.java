package com.larkspan.erp.billing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class BillingTest {

    private final List<String> sent = new ArrayList<String>();

    private Billing billing(final Integer invoiceNo) {
        InvoiceMapper mapper = new InvoiceMapper() {
            @Override
            public void postInvoice(PostInvoice call) {
                call.setInvoiceNo(invoiceNo);
            }

            @Override
            public List<OpenInvoice> openInvoices(int olderThanDays) {
                return Collections.emptyList();
            }
        };
        return new Billing(mapper, (order, no) -> sent.add(order + "=" + no));
    }

    @Test
    public void postsTheInvoiceAndTellsTheOrderSystem() {
        int no = billing(500123).invoice(new SubmittedOrder("E0001234", "C-000042", BigDecimal.TEN));
        assertEquals(500123, no);
        assertEquals(Collections.singletonList("E0001234=500123"), sent);
    }

    @Test
    public void aCallThatReturnsNoInvoiceIsAnErrorAndNothingIsSent() {
        try {
            billing(null).invoice(new SubmittedOrder("E0001234", "C-000042", BigDecimal.TEN));
            fail();
        } catch (IllegalStateException expected) {
            assertTrue(sent.isEmpty());
        }
    }
}
