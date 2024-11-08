alter table if exists tankerloads
    add column if not exists surveyor_id uuid;

alter table if exists tankerloads
    add constraint tankerloads_surveyor_id_fk foreign key (surveyor_id) references counterparties (id);

alter table if exists tankerloads_aud
    add column if not exists surveyor_id uuid;
