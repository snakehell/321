update shipping_document_texts as t
    set shipping_document_id = sd.id
from shipping_documents sd
    where sd.id = t.transportation_order_id;
