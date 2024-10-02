create table if not exists external_linked_document_types (
    id                      uuid        not null,
    name                    varchar     not null,
    code                    varchar     not null,
    search_keyword          varchar,

    constraint external_linked_document_types_pk primary key (id)
);
