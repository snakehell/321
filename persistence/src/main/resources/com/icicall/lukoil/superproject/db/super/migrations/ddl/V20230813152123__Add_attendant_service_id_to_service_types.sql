alter table if exists service_types
    add column if not exists attendant_service_id uuid;

alter table if exists service_types
    add constraint service_payments_attendant_service_id_fk
    foreign key (attendant_service_id) references material_technical_resources (id);

alter table if exists service_types_aud
    add column if not exists attendant_service_id uuid;
