update order_services as s
    set shipping_document_id = sd.id
from shipping_documents sd
    where sd.id = s.transportation_order_id;
