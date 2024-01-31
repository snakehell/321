update transportation_order_documents as d set route_telegram_number = t.route_telegram_number
from transportation_orders t
    where t.id = d.transportation_order_id
        and d.type = 'ROUTE_TELEGRAM';
