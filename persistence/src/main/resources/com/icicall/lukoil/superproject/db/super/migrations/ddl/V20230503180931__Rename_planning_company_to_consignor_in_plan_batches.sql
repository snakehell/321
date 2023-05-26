alter table if exists plan_batches
    rename column planning_company_id to consignor_id;
alter table plan_batches
    rename constraint plan_batches_planning_company_id_fk to plan_batches_consignor_id_fk;

alter table if exists plan_batches_aud
    rename column planning_company_id to consignor_id;
