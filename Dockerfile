# erp-billing deploys into the same WildFly as erp-order-service (see that
# repository's wildfly/configure.cli for ErpDS and the JMS destinations).
#   docker build -t larkspan/erp-billing .
FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B dependency:go-offline -q
COPY src src
RUN mvn -B package

FROM quay.io/wildfly/wildfly:26.1.3.Final-jdk11
COPY --from=build /src/target/erp-billing.war /opt/jboss/wildfly/standalone/deployments/
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-c", "standalone-full.xml", "-b", "0.0.0.0"]
