create table if not exists tanker_names (
    id           uuid    not null,
    tanker_id    integer not null,
    english_name varchar not null,
    name         varchar,
    since_date   date    not null,
    till_date    date,

    constraint tanker_names_pk primary key (id),
    constraint tanker_names_tanker_id_fk foreign key (tanker_id) references tankers (id)
);

create table if not exists tanker_names_aud (
    id           uuid    not null,
    rev          integer not null,
    revtype      smallint,
    tanker_id    integer,
    english_name varchar,
    name         varchar,
    since_date   date,
    till_date    date,

    constraint tanker_names_aud_pk primary key (id, rev),
    constraint tanker_names_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
