alter table if exists plan_batches
    add column if not exists goods_declaration varchar,
    add column if not exists port_position_number varchar,
    add column if not exists shipping_date_since date,
    add column if not exists shipping_date_till date,
    add column if not exists note varchar,
    add column if not exists attorney varchar,
    add column if not exists attorney_representative varchar;


alter table if exists plan_batches_aud
    add column if not exists goods_declaration varchar,
    add column if not exists port_position_number varchar,
    add column if not exists shipping_date_since date,
    add column if not exists shipping_date_till date,
    add column if not exists note varchar,
    add column if not exists attorney varchar,
    add column if not exists attorney_representative varchar;
