create table if not exists user_restriction_route_nodes (
    id                      uuid not null,
    departure_point_id      uuid,
    destination_point_id    uuid,

    constraint user_restriction_route_nodes_pk primary key (id),
    constraint user_restriction_route_nodes_departure_point_id_fk
        foreign key (departure_point_id) references route_nodes (id),
    constraint user_restriction_route_nodes_destination_point_id_fk
        foreign key (destination_point_id) references route_nodes (id)
);

create table if not exists user_restriction_route_nodes_aud (
    id                      uuid not null,
    rev                     integer not null,
    revtype                 smallint,
    departure_point_id      uuid,
    destination_point_id    uuid,

    constraint user_restriction_route_nodes_aud_pk primary key (id, rev),
    constraint user_restriction_route_nodes_aud_rev_fk
        foreign key (rev) references custom_revinfo(id)
);
