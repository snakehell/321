create table if not exists freight_conditions (
    id          uuid        not null,
    name        varchar     not null,
    active      boolean     not null default true,

    constraint freight_conditions_pk primary key (id),
    constraint freight_conditions_name_uq unique (name)
);

create table if not exists freight_conditions_aud (
    id          uuid        not null,
    rev         integer     not null,
    revtype     smallint,
    name        varchar,
    active      boolean,

    constraint freight_conditions_aud_pk primary key (id, rev),
    constraint freight_conditions_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

alter table if exists loading_instructions
    add column if not exists freight_condition_id uuid;

alter table if exists loading_instructions
    add constraint loading_instructions_freight_condition_id_fk foreign key (freight_condition_id) references freight_conditions(id);

alter table if exists loading_instructions_aud
    add column if not exists freight_condition_id uuid;
