alter table if exists subsoil_tracts
    add column if not exists full_doc_name varchar,
    add column if not exists start_date date,
    add column if not exists end_date date,
    add column if not exists remark varchar,
    add column if not exists short_name varchar,
    add column if not exists blocked boolean;


alter table if exists subsoil_tracts_aud
    add column if not exists full_doc_name varchar,
    add column if not exists start_date date,
    add column if not exists end_date date,
    add column if not exists remark varchar,
    add column if not exists short_name varchar,
    add column if not exists blocked boolean;
