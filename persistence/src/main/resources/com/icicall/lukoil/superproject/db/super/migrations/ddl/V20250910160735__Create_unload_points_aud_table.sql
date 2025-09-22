create table if not exists unload_points_aud (
    id          uuid    not null,
    rev         integer not null,
    revtype     smallint,
    destination varchar,
    active      boolean,

    constraint unload_points_aud_pk primary key (id, rev),
    constraint unload_points_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
