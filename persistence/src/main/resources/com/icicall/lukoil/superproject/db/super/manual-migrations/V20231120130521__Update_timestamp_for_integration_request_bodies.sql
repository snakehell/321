update integration_request_bodies as b
set timestamp = f.timestamp
from (
    select r.id, coalesce(sent_timestamp.last_sent, r.timestamp) timestamp
    from integration_requests r
        left join (
            select s.integration_request_id,
                   max(s.timestamp) last_sent
            from inventory_integration_request_statuses s
            where s.status = 'SENT'
                group by s.integration_request_id
            union all
            select s.integration_request_id,
                   max(s.timestamp) last_sent
            from plan_batch_integration_request_statuses s
            where s.status = 'SENT'
                group by s.integration_request_id
            union all
            select s.integration_request_id,
                   max(s.timestamp) last_sent
            from route_integration_request_statuses s
            where s.status = 'SENT'
                group by s.integration_request_id
            union all
            select s.integration_request_id,
                   max(s.timestamp) last_sent
            from tanker_integration_request_statuses s
            where s.status = 'SENT'
                group by s.integration_request_id
            union all
            select s.integration_request_id,
                   max(s.timestamp) last_sent
            from transportation_order_integration_request_statuses s
            where s.status = 'SENT'
                group by s.integration_request_id
            union all
            select s.integration_request_id,
                   max(s.timestamp) last_sent
            from transshipment_act_integration_request_statuses s
            where s.status = 'SENT'
                group by s.integration_request_id
        ) sent_timestamp on r.id = sent_timestamp.integration_request_id
    ) f
where f.id = b.integration_request_id;
