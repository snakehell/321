alter table if exists loading_instructions
drop column counterparty_id;

alter table if exists loading_instructions_aud
drop column counterparty_id;

alter table if exists loading_instructions
drop column addressee;

alter table if exists loading_instructions_aud
drop column addressee;
