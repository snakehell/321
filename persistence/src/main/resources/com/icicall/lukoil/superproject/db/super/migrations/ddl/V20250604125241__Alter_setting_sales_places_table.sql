alter table if exists setting_sales_places
    add column if not exists comment_id uuid,
    add column if not exists sort_number integer;

alter table setting_sales_places
    add constraint setting_sales_places_comment_id_fk
        foreign key (comment_id) references planned_order_comments (id);

alter table if exists setting_sales_places_aud
    add column if not exists comment_id uuid,
    add column if not exists sort_number integer;

alter table if exists setting_sales_places
    alter column direction drop not null;
