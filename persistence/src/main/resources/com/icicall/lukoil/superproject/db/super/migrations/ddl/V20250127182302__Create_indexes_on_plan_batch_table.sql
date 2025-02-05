create index if not exists plan_batches_shipping_period_index
    on plan_batches (shipping_period);

create index if not exists payment_assignment_statuses_shipping_document_id_index
    on payment_assignment_statuses(shipping_document_id);

create index if not exists related_plan_batches_plan_batch_parent_id_index
    on related_plan_batches(plan_batch_parent_id);

create index if not exists related_plan_batches_plan_batch_child_id_index
    on related_plan_batches(plan_batch_child_id);

create index if not exists ccd_positions_temporary_custom_declaration_id_index
    on custom_cargo_declaration_positions(temporary_custom_declaration_id);
