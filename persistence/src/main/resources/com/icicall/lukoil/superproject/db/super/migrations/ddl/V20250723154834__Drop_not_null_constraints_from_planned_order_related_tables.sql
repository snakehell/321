alter table if exists planned_orders
    alter column outgoing_number drop not null,
    alter column letter_date drop not null,
    alter column header drop not null,
    alter column addressee drop not null;

alter table if exists planned_order_items
    alter column departure_point_id drop not null;

alter table if exists producers_route_nodes
    alter column departure_point_id drop not null;

alter table if exists setting_sales_places
    alter column sales_place_id drop not null;
