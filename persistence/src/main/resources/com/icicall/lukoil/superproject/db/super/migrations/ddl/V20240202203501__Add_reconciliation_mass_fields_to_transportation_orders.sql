alter table if exists transportation_orders
    add column if not exists reconciliation_route_telegram_mass numeric(16,3);

alter table if exists transportation_orders_aud
    add column if not exists reconciliation_route_telegram_mass numeric(16,3);

alter table if exists transportation_orders
    add column if not exists reconciliation_actual_mass numeric(16,3);

alter table if exists transportation_orders_aud
    add column if not exists reconciliation_actual_mass numeric(16,3);
