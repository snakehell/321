alter table if exists loading_instructions
    drop column consignee_id;

alter table if exists loading_instructions_aud
    drop column consignee_id;

alter table if exists loading_instructions
    add column if not exists consignee varchar;

alter table if exists loading_instructions_aud
    add column if not exists consignee varchar;

drop table if exists consignees_aud;
drop table if exists consignees;
