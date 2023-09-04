create table if not exists payment_documents (
    id                      uuid    not null,
    transportation_order_id uuid    not null,
    document_type           varchar,
    document_type_id        integer,
    create_date             date,
    modified_date           date,
    payment_code            varchar,
    payment_assignment_number       varchar,
    payment_assignment_order_number integer,
    document_postfix        varchar,
    bank_account            varchar,
    correspondent_account   varchar,
    bic                     varchar,
    document_header_id      uuid,

    constraint payment_documents_pk primary key (id),
    constraint payment_documents_transportation_order_id_fk
        foreign key (transportation_order_id) references transportation_orders (id)
);

create table if not exists payment_documents_aud (
    id                      uuid    not null,
    rev                     integer not null,
    revtype                 smallint,
    transportation_order_id uuid,
    document_type           varchar,
    document_type_id        integer,
    create_date             date,
    modified_date           date,
    payment_code            varchar,
    payment_assignment_number       varchar,
    payment_assignment_order_number integer,
    document_postfix        varchar,
    bank_account            varchar,
    correspondent_account   varchar,
    bic                     varchar,
    document_header_id      uuid,

    constraint payment_documents_aud_pk primary key (id, rev),
    constraint payment_documents_rev_fk foreign key (rev) references custom_revinfo(id)
);
