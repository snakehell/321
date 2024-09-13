alter table if exists cargo_acceptance_types
    add column if not exists active boolean not null default true;

alter table if exists cargo_acceptance_types_aud
    add column if not exists active boolean;

alter table if exists cargo_acceptance_types
    add constraint cargo_acceptance_types_uq unique (name);
