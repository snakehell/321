create table if not exists loading_instruction_document_types (
                                                    id                        uuid          not null,
                                                    name                      varchar       not null,
                                                    binding                   boolean       not null,

                                                    constraint loading_instruction_document_types_pk primary key (id)
    );

create table if not exists loading_instruction_document_types_aud (
                                                        id                        uuid      not null,
                                                        rev                       integer   not null,
                                                        revtype                   smallint,
                                                        name                      varchar,
                                                        binding                   boolean,

    constraint loading_instruction_document_types_aud_pk primary key (id, rev),
    constraint loading_instruction_document_types_rev_fk foreign key (rev) references custom_revinfo(id)
    );

create table if not exists loading_instruction_documents (
                                                    id                                      uuid        not null,
                                                    loading_instruction_document_type_id    uuid        not null,
                                                    loading_instruction_id                  uuid        not null,
                                                    copies_number                           varchar     not null,
                                                    originals_number                        varchar     not null,
                                                    independent_inspectors_countersign      boolean     not null,

    constraint loading_instruction_documents_pk primary key (id),
    constraint loading_instruction_documents_document_type_id_fk foreign key (loading_instruction_document_type_id) references loading_instruction_document_types (id),
    constraint loading_instruction_documents_loading_instruction_id_fk foreign key (loading_instruction_id) references loading_instructions (id)
    );

create table if not exists loading_instruction_documents_aud (
                                                        id                                      uuid    not null,
                                                        rev                                     integer not null,
                                                        revtype                                 smallint,
                                                        loading_instruction_document_type_id    uuid,
                                                        loading_instruction_id                  uuid,
                                                        copies_number                           varchar,
                                                        originals_number                        varchar,
                                                        independent_inspectors_countersign      boolean,

    constraint loading_instruction_documents_aud_pk primary key (id, rev),
    constraint loading_instruction_documents_rev_fk foreign key (rev) references custom_revinfo(id)
    );
