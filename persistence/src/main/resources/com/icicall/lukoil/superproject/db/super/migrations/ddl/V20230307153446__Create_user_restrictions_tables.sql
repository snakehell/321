create table user_restrictions
(
    username varchar(255) not null,

    constraint user_restrictions_pkey primary key (username)
);

create table if not exists user_restrictions_aud
(
    username                    varchar(255)    not null,
    rev                         integer         not null,
    revtype                     smallint,

    constraint user_restrictions_aud_pkey primary key (username, rev),
    constraint user_restrictions_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table user_restriction_elements
(
    username varchar(255) not null,
    type    varchar(255) not null,
    value   varchar(255),

    constraint user_restriction_elements_user_id_fk foreign key (username) references user_restrictions
);
