create table if not exists plan_batch_subsoil_tract_volumes (
    id                  uuid           not null,
    plan_batch_id       integer        not null,
    subsoil_tract_id    uuid           not null,
    quantity            numeric(16, 3),
    uom_id              uuid,

    constraint plan_batch_subsoil_tract_volumes_pk primary key (id),
    constraint plan_batch_subsoil_tract_volumes_plan_batch_id_fk foreign key (plan_batch_id) references plan_batches (id),
    constraint plan_batch_subsoil_tract_volumes_subsoil_tract_id_fk foreign key (subsoil_tract_id) references subsoil_tracts (id),
    constraint plan_batch_subsoil_tract_volumes_uom_id_fk foreign key (uom_id) references uoms (id)
);

create table if not exists plan_batch_subsoil_tract_volumes_aud (
    id                  uuid        not null,
    rev                 integer     not null,
    revtype             smallint,
    plan_batch_id       integer,
    subsoil_tract_id    uuid,
    quantity            numeric(16, 3),
    uom_id              uuid,

    constraint plan_batch_subsoil_tract_volumes_aud_pk primary key (id, rev),
    constraint plan_batch_subsoil_tract_volumes_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
