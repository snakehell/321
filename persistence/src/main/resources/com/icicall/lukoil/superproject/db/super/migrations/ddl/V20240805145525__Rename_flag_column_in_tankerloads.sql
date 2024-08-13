alter table if exists tankerloads
    rename column flag to tanker_flag;

alter table if exists tankerloads_aud
    rename column flag to tanker_flag;
