create table if not exists loading_instructions (
                                              id                        uuid    not null,
                                              number                    varchar not null,
                                              creation_date             date    not null,
                                              counterparty_id           uuid    not null,
                                              addressee                 varchar not null,
                                              load_type                 varchar,
                                              executor                  varchar,
                                              freight_conditions        varchar,
                                              cargo_acceptance_type_id  uuid,
                                              consignee_id              uuid,
                                              notify_party_id           uuid,
                                              signing_conditions        varchar,

    constraint loading_instructions_pk primary key (id),
    constraint loading_instructions_counterparty_id_fk foreign key (counterparty_id) references counterparties (id),
    constraint loading_instructions_cargo_acceptance_type_id_fk foreign key (cargo_acceptance_type_id) references cargo_acceptance_types (id),
    constraint loading_instructions_consignee_id_fk foreign key (consignee_id) references consignees (id),
    constraint loading_instructions_notify_party_id_fk foreign key (notify_party_id) references notify_parties (id)
    );

create table if not exists loading_instructions_aud (
                                              id                        uuid    not null,
                                              rev                       integer not null,
                                              revtype                   smallint,
                                              number                    varchar,
                                              creation_date             date,
                                              counterparty_id           uuid,
                                              addressee                 varchar,
                                              load_type                 varchar,
                                              executor                  varchar,
                                              freight_conditions        varchar,
                                              cargo_acceptance_type_id  uuid,
                                              consignee_id              uuid,
                                              notify_party_id           uuid,
                                              signing_conditions        varchar,

    constraint loading_instructions_aud_pk primary key (id, rev),
    constraint loading_instructions_rev_fk foreign key (rev) references custom_revinfo(id)
    );
