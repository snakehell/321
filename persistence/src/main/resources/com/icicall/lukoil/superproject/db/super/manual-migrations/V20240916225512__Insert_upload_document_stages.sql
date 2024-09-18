insert into upload_document_stages(id, upload_document_event_id, type, status, start_timestamp, end_timestamp, description, created_timestamp)
select gen_random_uuid(),
       u.id,
       'PARSING',
       case when u.status = 'PARSING_ERROR'
           or (u.status = 'SYS_ERROR' and u.processed_timestamp is null)
                then u.status
            else 'PARSED' end,
       u.upload_timestamp,
       u.upload_timestamp,
       case when u.status = 'PARSING_ERROR'
           or (u.status = 'SYS_ERROR' and u.processed_timestamp is null)
                then u.description
           end,
       u.upload_timestamp
from upload_document_events u
where u.data_type = 'TRANSSHIPMENT_ACT_UPLOADS'
    and u.source = 'MANUAL_LOAD'
    and not exists(
        select * from upload_document_stages s
                 where s.upload_document_event_id = u.id and s.type = 'PARSING')
order by created_timestamp;


insert into upload_document_stages(id, upload_document_event_id, type, status, start_timestamp, end_timestamp, description, created_timestamp)
select gen_random_uuid(),
       u.id,
       'PROCESSING',
       case when u.status = 'PROCESSING_ERROR'
           or u.status = 'SYS_ERROR'
                then 'PROCESSING_ERROR'
            else 'PROCESSED' end,
       u.processed_timestamp,
       u.processed_timestamp,
       u.description,
       u.processed_timestamp
from upload_document_events u
where u.data_type = 'TRANSSHIPMENT_ACT_UPLOADS'
    and u.source = 'MANUAL_LOAD'
    and not exists(select * from upload_document_stages s
                            where s.upload_document_event_id = u.id and s.type = 'PROCESSING')
    and u.status <> 'PARSING_ERROR'
    and u.processed_timestamp is not null
order by created_timestamp;
