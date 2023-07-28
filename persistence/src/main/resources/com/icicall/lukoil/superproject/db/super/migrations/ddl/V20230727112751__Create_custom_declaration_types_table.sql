create table if not exists custom_declaration_types (
    id   uuid    not null,
    code varchar not null,
    name varchar not null,

    constraint custom_declaration_types_pq primary key (id),
    constraint custom_declaration_types_uq unique (code)
);

create table if not exists custom_declaration_types_aud (
    id      uuid    not null,
    rev     integer not null,
    revtype smallint,
    code    varchar,
    name    varchar,

    constraint custom_declaration_types_aud_pk primary key (id, rev),
    constraint custom_declaration_types_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
