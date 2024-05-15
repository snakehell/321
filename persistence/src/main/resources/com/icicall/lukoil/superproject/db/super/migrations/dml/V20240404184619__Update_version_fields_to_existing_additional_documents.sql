update integration_request_entities as re
set entity_integration_version = sub.version
from (select r.id,
             r.timestamp as version
      from integration_requests as r
      where r.data_flow = 'ACT_ADDITIONAL_DOCUMENTS') as sub
where re.integration_request_id = sub.id;

update transshipment_acts act
set additional_documents_version = sub.version
from (select max(re.entity_integration_version) as version,
             re.entity_id
      from integration_request_entities re
               join integration_requests r on re.integration_request_id = r.id
      where r.data_flow = 'ACT_ADDITIONAL_DOCUMENTS'
      group by re.entity_id) as sub
where act.id::varchar = sub.entity_id;

update transshipment_acts
set additional_documents_version = approval_status_timestamp
where additional_documents_version is null
    and exists(select 1
        from transshipment_act_additional_docs docs
        where docs.act_id = transshipment_acts.id);
