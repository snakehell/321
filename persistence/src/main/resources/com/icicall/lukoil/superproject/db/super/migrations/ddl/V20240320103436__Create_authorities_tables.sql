create table if not exists authorities (
    id                           uuid    not null,
    printed_form_authority       varchar not null,
    by_default                   boolean not null default false,
    responsible_person_id        uuid not null,

    constraint authorities_pk primary key (id),
    constraint authorities_responsible_person_id_fk foreign key (responsible_person_id) references responsible_persons (id)
);

create table if not exists authorities_aud (
    id                           uuid    not null,
    rev                          integer not null,
    revtype                      smallint,
    printed_form_authority       varchar,
    by_default                   boolean,
    responsible_person_id        uuid,

    constraint authorities_aud_pk primary key (id, rev),
    constraint authorities_aud_rev_fk foreign key (rev) references custom_revinfo(id)
    );
