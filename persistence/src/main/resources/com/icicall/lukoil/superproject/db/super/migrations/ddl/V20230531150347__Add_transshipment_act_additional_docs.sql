create table if not exists transshipment_act_additional_docs (
    id          uuid        not null,
    act_id      uuid        not null,
    type        varchar     not null,
    number      varchar     not null,
    date        date        not null,

    constraint transshipment_act_additional_docs_pk primary key (id),
    constraint transshipment_act_additional_docs_act_id_fk
        foreign key (act_id) references transshipment_acts (id)
);

create table if not exists transshipment_act_additional_docs_aud (
    id          uuid        not null,
    rev         integer     not null,
    revtype     smallint,
    act_id      uuid,
    type        varchar,
    number      varchar,
    date        date,

    constraint transshipment_act_additional_docs_aud_pk primary key (id, rev),
    constraint transshipment_act_additional_docs_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);