create table if not exists external_linked_documents
(
    id                                        uuid        not null,
    external_linked_document_header_id        uuid        not null,
    previous_document_number                  varchar     not null,
    document_number                           varchar     not null,
    document_position_number                  varchar,
    document_id                               varchar,
    document_external_number                  varchar     not null,
    document_type_code                        varchar     not null,
    document_date                             date,
    document_creation_date                    date        not null,
    document_author                           varchar     not null,

    constraint external_linked_documents_pk primary key (id),
    constraint external_linked_documents_header_id_fk foreign key (external_linked_document_header_id)
        references external_linked_document_headers (id)
);

create table if not exists external_linked_documents_aud (
    id                                        uuid      not null,
    rev                                       integer   not null,
    revtype                                   smallint,
    external_linked_document_header_id        uuid,
    previous_document_number                  varchar,
    document_number                           varchar,
    document_position_number                  varchar,
    document_id                               varchar,
    document_external_number                  varchar,
    document_type_code                        varchar,
    document_date                             date,
    document_creation_date                    date,
    document_author                           varchar,

    constraint external_linked_documents_aud_pk primary key (id, rev),
    constraint external_linked_documents_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
