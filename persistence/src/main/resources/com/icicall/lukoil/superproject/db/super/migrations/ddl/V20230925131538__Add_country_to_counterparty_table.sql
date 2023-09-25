alter table if exists counterparties
    add column if not exists country_id uuid;

alter table counterparties
    add constraint counterparties_country_id_fk foreign key (country_id) references countries (id);

alter table if exists counterparties_aud
    add column if not exists country_id uuid;
