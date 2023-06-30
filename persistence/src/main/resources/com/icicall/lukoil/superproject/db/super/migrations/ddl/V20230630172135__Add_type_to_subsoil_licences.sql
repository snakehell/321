alter table if exists subsoil_licences
    add column if not exists type varchar;

alter table if exists subsoil_licences_aud
    add column if not exists type varchar;
