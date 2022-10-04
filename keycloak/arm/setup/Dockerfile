FROM sleighzy/keycloak:11.0.2-arm64

COPY --chown=1000 setup.sh /opt/jboss/keycloak/setup/

ENTRYPOINT ["/opt/jboss/keycloak/setup/setup.sh"]
