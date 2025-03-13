FROM registry.access.redhat.com/ubi9:9.4-1181.1724035907 AS ubi-micro-build
RUN mkdir -p /mnt/rootfs
RUN dnf install --installroot /mnt/rootfs curl --releasever 9 --setopt install_weak_deps=false --nodocs -y && \
    dnf --installroot /mnt/rootfs clean all && \
    rpm --root /mnt/rootfs -e --nodeps setup

RUN rm -rf /mnt/rootfs/sys
RUN rm -rf /mnt/rootfs/proc

FROM quay.io/keycloak/keycloak:21.0.2
COPY --from=ubi-micro-build /mnt/rootfs /

COPY --chown=1000 setup.sh /opt/keycloak/

ENTRYPOINT ["/opt/keycloak/setup.sh"]
