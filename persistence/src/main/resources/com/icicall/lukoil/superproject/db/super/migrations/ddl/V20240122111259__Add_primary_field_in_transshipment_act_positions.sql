alter table if exists transshipment_act_positions
add column if not exists primary_position boolean not null default false;

alter table if exists transshipment_act_positions_aud
add column if not exists primary_position boolean;
