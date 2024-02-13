update plan_batches as p
    set shipping_document_id = sd.id
from shipping_documents sd
    where sd.plan_batch_id = p.id;
