create table if not exists tankerload_positions (
                                                    id                                      uuid           not null,
                                                    plan_batch_id                           integer        not null,
                                                    tankerload_id                           uuid           not null,
                                                    loading_instruction_id                  uuid,
                                                    net_volume                              numeric(16, 3) not null,
                                                    initial                                 boolean        not null,

    constraint tankerload_positions_pk primary key (id),
    constraint tankerload_positions_plan_batch_id_fk foreign key (plan_batch_id) references plan_batches (id),
    constraint tankerload_positions_tankerload_id_fk foreign key (tankerload_id) references tankerloads (id),
    constraint tankerload_positions_loading_instruction_id_fk foreign key (loading_instruction_id) references loading_instructions (id)
    );

create table if not exists tankerload_positions_aud (
                                                    id                                      uuid    not null,
                                                    rev                                     integer not null,
                                                    revtype                                 smallint,
                                                    plan_batch_id                           integer,
                                                    tankerload_id                           uuid,
                                                    loading_instruction_id                  uuid,
                                                    net_volume                              numeric(16, 3),
                                                    initial                                 boolean,

    constraint tankerload_positions_aud_pk primary key (id, rev),
    constraint tankerload_positions_rev_fk foreign key (rev) references custom_revinfo(id)
    );
