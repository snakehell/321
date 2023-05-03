alter table if exists plan_batches
    add column if not exists head_loss_calculated boolean not null default false;

alter table if exists plan_batches_aud
    add column if not exists head_loss_calculated boolean;
