alter table if exists planned_orders
    add column if not exists addressee              varchar,
    add column if not exists header                 varchar,
    add column if not exists consignor_id           uuid,
    add column if not exists authority_document_id  uuid,
    add column if not exists comment                varchar;

alter table if exists planned_orders
    add constraint planned_orders_consignor_id_fk
        foreign key (consignor_id) references counterparties (id),
    add constraint planned_orders_authority_document_id_fk
        foreign key (authority_document_id) references authority_documents (id);

alter table if exists planned_orders_aud
    add column if not exists addressee              varchar,
    add column if not exists header                 varchar,
    add column if not exists consignor_id           uuid,
    add column if not exists authority_document_id  uuid,
    add column if not exists comment                varchar;
