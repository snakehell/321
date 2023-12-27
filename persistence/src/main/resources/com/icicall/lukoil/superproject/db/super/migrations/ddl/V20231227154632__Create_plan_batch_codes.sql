create table if not exists plan_batch_codes (
    id              uuid    not null,
    plan_batch_id   integer not null,
    code_type       varchar not null,
    value           varchar not null,

    constraint plan_batch_codes_pk primary key (id),
    constraint plan_batch_codes_plan_batch_id_fk foreign key (plan_batch_id) references plan_batches (id)
);

create table if not exists plan_batch_codes_aud (
    id              uuid    not null,
    rev             integer not null,
    revtype         smallint,
    plan_batch_id   integer,
    code_type       varchar,
    value           varchar,

    constraint plan_batch_codes_aud_pk primary key (id, rev),
    constraint plan_batch_codes_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
