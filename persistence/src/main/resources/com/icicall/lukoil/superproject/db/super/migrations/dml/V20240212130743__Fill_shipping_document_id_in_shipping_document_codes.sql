update shipping_document_codes as c
    set shipping_document_id = sd.id
from shipping_documents sd
    where sd.id = c.transportation_order_id;
