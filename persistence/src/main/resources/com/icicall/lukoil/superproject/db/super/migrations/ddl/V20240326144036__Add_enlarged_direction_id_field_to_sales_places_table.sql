alter table if exists sales_places
    add column if not exists enlarged_direction_id uuid;

alter table if exists sales_places
    add constraint sales_places_enlarged_direction_id_fk foreign key (enlarged_direction_id) references enlarged_directions (id);

alter table if exists sales_places_aud
    add column if not exists enlarged_direction_id uuid;
