alter table loading_instructions
    drop column if exists signing_conditions;

alter table loading_instructions_aud
    drop column if exists signing_conditions;
