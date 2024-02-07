alter table if exists transshipment_acts
    drop column selected_by_fifo;

alter table if exists transshipment_acts_aud
    drop column selected_by_fifo;
