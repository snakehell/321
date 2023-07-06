create table if not exists counterparty_roles (
    counterparty_id uuid    not null,
    role            varchar not null,

    constraint counterparty_roles_pk primary key (counterparty_id, role),
    constraint counterparty_roles_counterparty_id_fk foreign key (counterparty_id) references counterparties (id)
);

create table if not exists counterparty_roles_aud (
    rev             integer not null,
    revtype         smallint,
    counterparty_id uuid    not null,
    role            varchar not null,

    constraint counterparty_roles_aud_pk primary key (counterparty_id, role, rev),
    constraint counterparty_roles_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
