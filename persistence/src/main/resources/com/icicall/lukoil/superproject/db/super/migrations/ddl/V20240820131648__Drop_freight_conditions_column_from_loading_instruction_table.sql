alter table loading_instructions
    drop column if exists freight_conditions;

alter table loading_instructions_aud
    drop column if exists freight_conditions;
