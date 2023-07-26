create table if not exists custom_declaration_types (
    id   uuid    not null,
    code varchar not null,
    name varchar not null,

    constraint custom_declaration_types_pq primary key (id),
    constraint custom_declaration_types_uq unique (code)
);
