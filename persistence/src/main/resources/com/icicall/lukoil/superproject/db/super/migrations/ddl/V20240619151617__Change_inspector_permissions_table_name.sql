alter table if exists inspectors_permissions
    rename to inspector_permissions;

alter table if exists inspector_permissions
rename constraint inspectors_permissions_pk to inspector_permissions_pk;

alter table if exists inspector_permissions
    rename constraint inspectors_permissions_inspector_id_fk to inspector_permissions_inspector_id_fk;

alter table if exists inspector_permissions
    rename constraint inspectors_permissions_port_id_fk to inspector_permissions_port_id_fk;

alter table if exists inspector_permissions
    rename constraint inspectors_permissions_contract_id_fk to inspector_permissions_contract_id_fk;

alter table if exists inspector_permissions
    rename constraint inspectors_permissions_producer_id_fk to inspector_permissions_producer_id_fk;

alter table if exists inspector_permissions
    rename constraint inspectors_permissions_product_id_fk to inspector_permissions_product_id_fk;

alter table if exists inspectors_permissions_aud
    rename to inspector_permissions_aud;

alter table if exists inspector_permissions_aud
    rename constraint inspectors_permissions_aud_pk to inspector_permissions_aud_pk;

alter table if exists inspector_permissions_aud
    rename constraint inspectors_permissions_aud_rev_fk to inspector_permissions_aud_rev_fk;
