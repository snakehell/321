create table if not exists authority_documents (
    id                          uuid    not null,
    document_type                    varchar not null,
    number                      varchar not null,
    since_date                  date,
    till_date                   date,
    authority_id                uuid    not null,

    constraint authority_documents_pk primary key (id),
    constraint authority_documents_authority_id_fk foreign key (authority_id) references authorities (id)
);

create table if not exists authority_documents_aud (
    id                          uuid    not null,
    rev                         integer not null,
    revtype                     smallint,
    document_type                    varchar,
    number                      varchar,
    since_date                  date,
    till_date                   date,
    authority_id                uuid,

    constraint authority_documents_aud_pk primary key (id, rev),
    constraint authority_documents_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists authority_documents_counterparties (
    counterparty_id              uuid   not null,
    authority_document_id        uuid   not null,

    constraint authority_documents_counterparties_pk primary key (counterparty_id, authority_document_id),
    constraint authority_documents_counterparties_counterparty_id_fk
        foreign key (counterparty_id) references counterparties (id),
    constraint authority_documents_counterparties_authority_document_id_fk
        foreign key (authority_document_id) references authority_documents (id)
);

create table if not exists authority_documents_counterparties_aud (
    rev                          integer not null,
    revtype                      smallint,
    counterparty_id              uuid    not null,
    authority_document_id        uuid    not null,

    constraint authority_documents_counterparties_aud_pk primary key (counterparty_id, authority_document_id, rev),
    constraint authority_documents_counterparties_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
