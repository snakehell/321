create table if not exists counterparty_codes (
    id              uuid    not null,
    counterparty_id uuid    not null,
    code_type       varchar not null,
    value           varchar not null,

    constraint counterparty_codes_pk primary key (id),
    constraint counterparty_codes_counterparty_id_fk
        foreign key (counterparty_id) references counterparties (id)
);

create table if not exists counterparty_codes_aud (
    id              uuid    not null,
    rev             integer not null,
    revtype         smallint,
    counterparty_id uuid,
    code_type       varchar,
    value           varchar,

    constraint counterparty_codes_aud_pk primary key (id, rev),
    constraint counterparty_codes_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
