create index if not exists service_payments_search_by_service_idx
    on service_payments(order_service_id, deleted, related_service_payment_id, quantity_in, quantity_out);
