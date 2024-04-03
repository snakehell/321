create table if not exists responsible_persons (
    id                          uuid    not null,
    login                       varchar,
    last_name                   varchar not null,
    english_last_name           varchar,
    name                        varchar not null,
    english_name                varchar,
    middle_name                 varchar,
    company_id                  uuid,
    post                        varchar,
    english_post                varchar,
    phone                       varchar,
    email                       varchar,
    refer_name                  varchar,

    constraint responsible_persons_pk primary key (id),
    constraint responsible_persons_company_id_fk foreign key (company_id) references counterparties (id)
);

create table if not exists responsible_persons_aud (
    id                          uuid    not null,
    rev                         integer not null,
    revtype                     smallint,
    login                       varchar,
    last_name                   varchar,
    english_last_name           varchar,
    name                        varchar,
    english_name                varchar,
    middle_name                 varchar,
    company_id                  uuid,
    post                        varchar,
    english_post                varchar,
    phone                       varchar,
    email                       varchar,
    refer_name                  varchar,

    constraint responsible_persons_aud_pk primary key (id, rev),
    constraint responsible_persons_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
