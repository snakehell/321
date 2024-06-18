alter table if exists loading_instructions
alter column counterparty_id drop not null;

alter table if exists loading_instructions
alter column addressee drop not null;
