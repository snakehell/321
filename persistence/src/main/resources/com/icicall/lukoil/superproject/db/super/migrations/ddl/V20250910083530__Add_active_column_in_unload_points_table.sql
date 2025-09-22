alter table if exists unload_points
    add column if not exists active boolean not null default true;
