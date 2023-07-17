FROM registry.icicall.com/ideal/ideal-keycloak-theme:0.2.3 AS ideal-keycloak-theme

FROM sleighzy/keycloak:11.0.2-arm64

# Add lukoil certificates
USER root

RUN apt-get update && \
    apt-get -y install unzip

USER jboss

WORKDIR /opt/jboss/keycloak/certificates_setup

COPY --chown=jboss:jboss cert.zip .
RUN unzip cert.zip -d certificates && \
    rm cert.zip

COPY --chown=jboss:jboss add-lukoil-certificates-to-cacerts.sh .
RUN chmod +x add-lukoil-certificates-to-cacerts.sh

USER root
RUN ./add-lukoil-certificates-to-cacerts.sh

USER jboss

WORKDIR /opt/jboss/keycloak/

COPY --from=ideal-keycloak-theme /ideal-keycloak-theme.zip standalone/deployments/
RUN touch standalone/deployments/ideal-keycloak-theme.zip.dodeploy
