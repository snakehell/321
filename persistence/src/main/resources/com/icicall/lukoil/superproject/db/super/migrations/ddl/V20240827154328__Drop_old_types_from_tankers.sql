alter table if exists tankers
    drop column if exists type,
    drop column if exists sub_type,
    drop column if exists sub_sub_type;

alter table if exists tankers_aud
    drop column if exists type,
    drop column if exists sub_type,
    drop column if exists sub_sub_type;
