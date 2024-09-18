alter table if exists upload_document_events
    add column if not exists upload_configuration_id uuid;

alter table if exists upload_document_events
    add constraint upload_document_events_upload_configuration_id_fk foreign key (upload_configuration_id) references upload_configurations(id);
