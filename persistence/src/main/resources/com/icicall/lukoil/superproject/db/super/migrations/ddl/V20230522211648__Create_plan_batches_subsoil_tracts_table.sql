create table if not exists plan_batches_subsoil_tracts (
    plan_batch_id       integer not null,
    subsoil_tract_id    uuid not null,

    constraint plan_batches_subsoil_tracts_pk primary key (plan_batch_id, subsoil_tract_id),
    constraint plan_batches_subsoil_tracts_plan_batch_id_fk
        foreign key (plan_batch_id) references plan_batches (id),
    constraint plan_batches_subsoil_tracts_subsoil_tract_id_fk
        foreign key (subsoil_tract_id) references subsoil_tracts (id)
);

create table if not exists plan_batches_subsoil_tracts_aud (
    rev                 integer not null,
    revtype             smallint,
    plan_batch_id       integer,
    subsoil_tract_id    uuid,

    constraint plan_batches_subsoil_tracts_aud_pk primary key (plan_batch_id, subsoil_tract_id, rev),
    constraint plan_batches_subsoil_tracts_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
