package com.larkspan.erp.billing;

import java.util.List;
import java.util.logging.Logger;

import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.inject.Inject;

import org.apache.ibatis.session.SqlSession;

/** Each weekday morning, lists invoices more than 14 days overdue for the credit team. */
@Singleton
public class DunningRun {

    static final int GRACE_DAYS = 14;

    private static final Logger LOG = Logger.getLogger(DunningRun.class.getName());

    @Inject
    private MyBatis mybatis;

    @Schedule(dayOfWeek = "Mon-Fri", hour = "6", minute = "30", persistent = false)
    void run() {
        try (SqlSession session = mybatis.open()) {
            List<OpenInvoice> overdue = session.getMapper(InvoiceMapper.class).openInvoices(GRACE_DAYS);
            for (OpenInvoice i : overdue) {
                LOG.info("overdue: invoice " + i.getInvoiceNo() + " " + i.getCustomerNo()
                        + " balance " + i.getBalance() + " due " + i.getDueDate());
            }
        }
    }
}
