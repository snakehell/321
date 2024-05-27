create table if not exists tankerload_comments (
    id              uuid            not null,
    tankerload_id   uuid            not null,
    comment         varchar(512)    not null,

    constraint tankerload_comments_pk primary key (id),
    constraint tankerload_comments_tankerload_id_fk foreign key (tankerload_id) references tankerloads (id)
);

create table if not exists tankerload_comments_aud (
    id              uuid            not null,
    rev             integer         not null,
    revtype         smallint,
    tankerload_id   uuid,
    comment         varchar(512),

    constraint tankerload_comments_aud_pk primary key (id, rev),
    constraint tankerload_comments_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
