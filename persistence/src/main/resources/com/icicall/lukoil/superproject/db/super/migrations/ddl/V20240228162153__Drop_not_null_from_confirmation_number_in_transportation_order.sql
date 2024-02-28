alter table if exists transportation_orders alter column confirmation_change_number drop not null;

alter table if exists transportation_orders alter column confirmation_change_number drop default;
