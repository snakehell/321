create table if not exists counterparties (
    id              uuid    not null,
    code            varchar not null,
    name            varchar not null,
    short_name      varchar,
    full_name       varchar,
    english_name    varchar,
    address         varchar,
    post_address    varchar,
    phone           varchar,
    okpo            varchar,
    inn             varchar,
    railway_code    varchar,
    active          boolean not null,

    constraint counterparties_pk primary key (id),
    constraint counterparties_uq unique (code)
);

create table if not exists counterparties_aud (
    id              uuid    not null,
    rev             integer not null,
    revtype         smallint,
    code            varchar,
    name            varchar,
    short_name      varchar,
    full_name       varchar,
    english_name    varchar,
    address         varchar,
    post_address    varchar,
    phone           varchar,
    okpo            varchar,
    inn             varchar,
    railway_code    varchar,
    active          boolean,

    constraint counterparties_aud_pk primary key (id, rev),
    constraint counterparties_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
