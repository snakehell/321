alter table if exists shipments
add column if not exists weight_with_impurities numeric(19, 3);

alter table if exists shipments_aud
add column if not exists weight_with_impurities numeric(19, 3);
