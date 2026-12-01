package com.larkspan.erp.billing;

import java.io.StringReader;
import java.math.BigDecimal;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/**
 * What billing needs from an OrderSubmitted message: which order, for whom, and
 * the total it expects the invoice to come to. The message format is
 * erp-order-service's (see its OrderSubmittedMessage); billing reads only the
 * root element's attributes and ignores the lines.
 */
public final class SubmittedOrder {

    private final String orderNumber;
    private final String customerNo;
    private final BigDecimal total;

    SubmittedOrder(String orderNumber, String customerNo, BigDecimal total) {
        this.orderNumber = orderNumber;
        this.customerNo = customerNo;
        this.total = total;
    }

    public static SubmittedOrder parse(String xml) {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            f.setExpandEntityReferences(false);
            DocumentBuilder b = f.newDocumentBuilder();
            Element root = b.parse(new InputSource(new StringReader(xml))).getDocumentElement();
            if (!"OrderSubmitted".equals(root.getTagName())) {
                throw new IllegalArgumentException("not an OrderSubmitted message: <" + root.getTagName() + ">");
            }
            String number = required(root, "orderNumber");
            return new SubmittedOrder(number, required(root, "customerNo"), new BigDecimal(required(root, "total")));
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException(e);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("unreadable OrderSubmitted message", e);
        }
    }

    private static String required(Element e, String name) {
        String v = e.getAttribute(name);
        if (v == null || v.isEmpty()) {
            throw new IllegalArgumentException("OrderSubmitted without " + name);
        }
        return v;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
