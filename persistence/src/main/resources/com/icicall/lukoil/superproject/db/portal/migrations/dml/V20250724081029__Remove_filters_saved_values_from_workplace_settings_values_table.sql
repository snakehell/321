delete from workplace_settings_values wsv
using workplace_settings ws
where wsv.workplace_settings_id = ws.id
    and ws.workplace_id in ('reports.oilQuality', 'reports.fullRegisterShipmentData')
    and wsv.name in ('tankerFilter', 'producerFilter');
