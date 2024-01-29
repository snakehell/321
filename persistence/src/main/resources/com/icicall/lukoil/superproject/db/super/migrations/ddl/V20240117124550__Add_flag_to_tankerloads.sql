alter table if exists tankerloads
    add column if not exists flag varchar;

alter table if exists tankerloads_aud
    add column if not exists flag varchar;
