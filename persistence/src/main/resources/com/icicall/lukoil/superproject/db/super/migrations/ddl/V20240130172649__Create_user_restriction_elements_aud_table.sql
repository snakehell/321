create table if not exists user_restriction_elements_aud (
    id       uuid    not null,
    rev      integer not null,
    revtype  smallint,
    username varchar,
    type     varchar,
    value    varchar,

    constraint user_restriction_elements_aud_pk primary key (id, rev),
    constraint user_restriction_elements_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
