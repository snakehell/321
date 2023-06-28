alter table if exists plan_batches
    drop column if exists goods_declaration;

alter table if exists plan_batches_aud
    drop column if exists goods_declaration;
