create table if not exists countries (
    id               uuid       not null,
    code             varchar    not null,
    name             varchar    not null,
    english_name     varchar    not null,
    iso_alpha_2_code varchar    not null,
    iso_alpha_3_code varchar,

    constraint countries_pkey primary key (id),
    constraint countries_uq unique (code)
);
