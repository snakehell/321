create table if not exists signing_conditions (
    id          uuid        not null,
    name        varchar     not null,
    active      boolean     not null default true,

    constraint signing_conditions_pk primary key (id),
    constraint signing_conditions_name_uq unique (name)
);

create table if not exists signing_conditions_aud (
    id          uuid        not null,
    rev         integer     not null,
    revtype     smallint,
    name        varchar,
    active      boolean,

    constraint signing_conditions_aud_pk primary key (id, rev),
    constraint signing_conditions_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

alter table if exists loading_instructions
    add column if not exists signing_condition_id uuid;

alter table if exists loading_instructions
    add constraint loading_instructions_signing_condition_id_fk foreign key (signing_condition_id) references signing_conditions(id);

alter table if exists loading_instructions_aud
    add column if not exists signing_condition_id uuid;
