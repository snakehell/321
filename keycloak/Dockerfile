FROM registry.icicall.com/ideal/ideal-keycloak-theme:0.2.4 AS ideal-keycloak-theme

FROM registry.access.redhat.com/ubi9:9.4-1181.1724035907 AS ubi-micro-build
RUN mkdir -p /mnt/rootfs
RUN dnf install --installroot /mnt/rootfs unzip --releasever 9 --setopt install_weak_deps=false --nodocs -y && \
    dnf --installroot /mnt/rootfs clean all && \
    rpm --root /mnt/rootfs -e --nodeps setup

RUN rm -rf /mnt/rootfs/sys
RUN rm -rf /mnt/rootfs/proc

FROM quay.io/keycloak/keycloak:21.1.2
COPY --from=ubi-micro-build /mnt/rootfs /

USER root

# Add lukoil certificates
WORKDIR /
COPY /cert /certificates
COPY add-lukoil-certificates-to-cacerts.sh .
RUN chmod +x add-lukoil-certificates-to-cacerts.sh

RUN ./add-lukoil-certificates-to-cacerts.sh

# Add ideal theme
COPY --from=ideal-keycloak-theme /ideal-keycloak-theme.zip /opt/keycloak/themes/
WORKDIR /opt/keycloak/themes/
RUN unzip ideal-keycloak-theme.zip -d ideal-keycloak-theme

RUN cp -R ideal-keycloak-theme/theme/iDEAL . && \
    rm ideal-keycloak-theme.zip && \
    rm -rf ideal-keycloak-theme
