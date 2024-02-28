create table if not exists sales_places_supply_directions (
    id                    uuid    not null,
    sales_place_id        uuid    not null,
    supply_direction_id   uuid    not null,

    constraint sales_places_supply_directions_pk primary key (id),
    constraint sales_places_supply_directions_sales_place_id_fk
        foreign key (sales_place_id) references sales_places (id),
    constraint sales_places_supply_directions_supply_direction_id_fk
        foreign key (supply_direction_id) references supply_directions (id)
)
