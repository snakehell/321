alter table if exists transshipment_acts
    add column if not exists selected_by_fifo boolean not null default false;

alter table if exists transshipment_acts_aud
    add column if not exists selected_by_fifo boolean;
