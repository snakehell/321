alter table if exists subsoil_licences
    add constraint subsoil_licences_code_uq unique (code);

drop view if exists v_ships_licence_zone;
drop view if exists v_shipviewer;

alter table if exists subsoil_licences
    drop column if exists external_id,
    drop column if exists historical_right_holder_code,
    drop column if exists addition_end_date;

alter table if exists subsoil_licences_aud
    drop column if exists external_id,
    drop column if exists historical_right_holder_code,
    drop column if exists addition_end_date;

alter table if exists subsoil_licences
    rename column tract_licence_name to name;

alter table if exists subsoil_licences
    rename column right_holder_id to company_id;
alter table if exists subsoil_licences
    rename constraint subsoil_licences_right_holder_id_fk to subsoil_licences_company_id_fk;

alter table if exists subsoil_licences
    rename column type to kind;

alter table if exists subsoil_licences_aud
    rename column tract_licence_name to name;
alter table if exists subsoil_licences_aud
    rename column right_holder_id to company_id;
alter table if exists subsoil_licences_aud
    rename column type to kind;

alter table if exists subsoil_licences
    add column if not exists type              varchar,
    add column if not exists conclusion_date   date,
    add column if not exists remark            varchar,
    add column if not exists blocked           boolean,
    add column if not exists document_end_date date;

alter table if exists subsoil_licences_aud
    add column if not exists type              varchar,
    add column if not exists conclusion_date   date,
    add column if not exists remark            varchar,
    add column if not exists blocked           boolean,
    add column if not exists document_end_date date;

alter table if exists subsoil_licences
    alter column number type varchar;
alter table if exists subsoil_licences_aud
    alter column number type varchar;

alter table subsoil_licences
    alter column end_date drop not null;
