alter table if exists tankerloads
    drop column if exists destination_point_id;

alter table if exists tankerloads_aud
    drop column if exists destination_point_id;
