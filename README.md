> **Part of the [QorVertex live demo](https://qorvertex.com).** A small sample application that shows one part of Larkspan Outfitters, a fictional retailer whose repositories span two generations of technology, coupled through shared databases, message queues and API contracts. It is intentionally minimal and not production code.

# erp-billing

> **Larkspan Outfitters is a fictional company.** This repository is sample code
> written for the QorVertex demo; the business, its people and its data are invented.

Invoicing for the legacy order system, on **WildFly** (Java EE 8, Java 8). A
message-driven bean takes every order `erp-order-service` announces and
invoices it through the ERP's own stored procedure, using **MyBatis**.

| | |
|---|---|
| consumes | JMS topic `OrderSubmitted` (durable subscription `erp-billing`) |
| database | SQL Server, `erp` schema owned by `erp-db`: calls `erp.usp_PostInvoice`; reads `erp.Invoice`, `erp.Customer` for the dunning run |
| publishes | JMS queue `InvoicePosted` (properties `orderNumber`, `invoiceNo`) back to `erp-order-service` |
| runs on | WildFly 26, `standalone-full`, beside `erp-order-service`; `ErpDS` and the destinations come from that repository's `wildfly/configure.cli` |

The SQL is in `src/main/resources/com/larkspan/erp/billing/InvoiceMapper.xml`.
Posting is the procedure's business: billing never writes `erp.Invoice` itself.

## Build and test

```sh
mvn package          # Java 8; runs the unit tests and builds target/erp-billing.war
```

The unit tests cover reading the message and the posting flow against a fake
mapper. The mapper itself needs SQL Server and was not run for the demo.

## License

MIT

## Build and deploy

`Jenkinsfile`: Jenkins builds `target/erp-billing.war` and runs `erp-ops`'s
`playbooks/erp-billing.yml` against production, onto the same WildFly hosts as
erp-order-service. Never run.
