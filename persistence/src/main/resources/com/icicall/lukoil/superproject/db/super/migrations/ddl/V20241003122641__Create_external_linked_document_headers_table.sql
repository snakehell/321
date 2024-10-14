create table if not exists external_linked_document_headers
(
    id                              uuid            not null,
    message_guid                    varchar         not null,
    message_timestamp               timestamp       not null,
    message_request_guid            varchar,
    message_request_timestamp       timestamp,
    previous_document_id            uuid            not null,
    previous_document_type          varchar         not null,
    system_receiver                 varchar         not null,
    system_sender                   varchar         not null,

    constraint external_linked_document_headers_pk primary key (id)
);

create table if not exists external_linked_document_headers_aud (
    id                              uuid      not null,
    rev                             integer   not null,
    revtype                         smallint,
    message_guid                    varchar,
    message_timestamp               timestamp,
    message_request_guid            varchar,
    message_request_timestamp       timestamp,
    previous_document_id            uuid,
    previous_document_type          varchar,
    system_receiver                 varchar,
    system_sender                   varchar,

    constraint external_linked_document_headers_aud_pk primary key (id, rev),
    constraint external_linked_document_headers_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
