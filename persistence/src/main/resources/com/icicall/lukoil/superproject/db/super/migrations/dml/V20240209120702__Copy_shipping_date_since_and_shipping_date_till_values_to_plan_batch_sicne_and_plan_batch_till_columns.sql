update tankerloads
set plan_batch_since = date_trunc('month', shipping_date_since),
    plan_batch_till = date_trunc('month', shipping_date_till);
