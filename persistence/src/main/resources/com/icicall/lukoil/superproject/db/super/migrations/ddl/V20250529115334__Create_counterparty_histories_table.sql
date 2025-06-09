create table if not exists counterparty_histories (
    id                  uuid        not null,
    end_date            date        not null,
    start_date          date        not null,
    name                varchar,
    full_name           varchar,
    english_name        varchar,
    inn                 varchar,
    okpo                varchar,
    address             varchar,
    post_address        varchar,
    country_id          uuid,
    counterparty_id     uuid        not null,

    constraint counterparty_histories_pk primary key (id),
    constraint counterparty_histories_country_id_fk foreign key (country_id) references countries (id),
    constraint counterparty_histories_counterparty_id_fk foreign key (counterparty_id) references counterparties (id)
);

create table if not exists counterparty_histories_aud (
    id                  uuid        not null,
    rev                 integer     not null,
    revtype             smallint,
    end_date            date,
    start_date          date,
    name                varchar,
    full_name           varchar,
    english_name        varchar,
    inn                 varchar,
    okpo                varchar,
    address             varchar,
    post_address        varchar,
    country_id          uuid,
    counterparty_id     uuid,

    constraint counterparty_histories_aud_pk primary key (id, rev)
);
