FROM registry.icicall.com/ideal/ideal-keycloak-theme:0.2.3 AS ideal-keycloak-theme

FROM sleighzy/keycloak:11.0.2-arm64
WORKDIR /opt/jboss/keycloak/

COPY --from=ideal-keycloak-theme /ideal-keycloak-theme.zip standalone/deployments/
RUN touch standalone/deployments/ideal-keycloak-theme.zip.dodeploy
