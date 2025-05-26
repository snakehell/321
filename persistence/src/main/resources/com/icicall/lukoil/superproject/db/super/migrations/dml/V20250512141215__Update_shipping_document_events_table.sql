update shipping_document_events set data_flow = 'PAYMENT_ASSIGNMENTS' where data_type = 'TN_PAYMENT_DOCUMENT' and event_type = 'INTEGRATION_REQUEST';

update shipping_document_events set data_flow = 'ROUTE_TELEGRAMS' where data_type = 'TN_MPDOC' and event_type = 'INTEGRATION_REQUEST';

insert into shipping_document_events(id, shipping_document_external_code, shipping_document_order_number, data_type, data_flow, event_type, event_status, created_timestamp)
select gen_random_uuid(),
       s.external_code,
       s.order_number,
       'TN_PAYMENT_DOCUMENT',
       'FREIGHT_COSTS',
       'INTEGRATION_REQUEST',
       'ACTIVE',
       request.timestamp
from shipping_documents s
    cross join lateral (
        select st.timestamp
        from shipping_document_integration_request_statuses st
            join integration_requests i on i.id = st.integration_request_id
        where i.data_flow = 'FREIGHT_COSTS'
          and st.entity_id = s.id::varchar
        order by i.timestamp, st.timestamp
        limit 1
    ) request
where s.closure_quantity is not null
  and not exists(select *
                 from shipping_document_events e
                 where e.shipping_document_external_code = s.external_code
                   and e.data_flow = 'FREIGHT_COSTS');
