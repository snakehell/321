create table if not exists cargo_acceptance_types (
                                                    id      uuid    not null,
                                                    name    varchar not null,

    constraint cargo_acceptance_types_pk primary key (id)
    );

create table if not exists cargo_acceptance_types_aud (
                                                    id      uuid    not null,
                                                    rev     integer not null,
                                                    revtype smallint,
                                                    name    varchar,

    constraint cargo_acceptance_types_aud_pk primary key (id, rev),
    constraint cargo_acceptance_types_rev_fk foreign key (rev) references custom_revinfo(id)
    );

create table if not exists consignees (
                                    id      uuid    not null,
                                    name    varchar not null,

    constraint consignees_pk primary key (id)
    );

create table if not exists consignees_aud (
                                    id      uuid    not null,
                                    rev     integer not null,
                                    revtype smallint,
                                    name    varchar,

    constraint consignees_aud_pk primary key (id, rev),
    constraint consignees_rev_fk foreign key (rev) references custom_revinfo(id)
    );

create table if not exists notify_parties (
                                          id        uuid    not null,
                                          name      varchar not null,

    constraint notify_parties_pk primary key (id)
    );

create table if not exists notify_parties_aud (
                                          id        uuid    not null,
                                          rev       integer not null,
                                          revtype   smallint,
                                          name      varchar,

    constraint notify_parties_aud_pk primary key (id, rev),
    constraint notify_parties_rev_fk foreign key (rev) references custom_revinfo(id)
    );
