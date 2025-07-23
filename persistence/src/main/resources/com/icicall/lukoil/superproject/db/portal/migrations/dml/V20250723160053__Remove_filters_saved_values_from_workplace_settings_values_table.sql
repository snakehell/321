delete from workplace_settings_values
using workplace_settings
where workplace_settings_values.workplace_settings_id = workplace_settings.id
    and ((workplace_settings.workplace_id in ('reports.refineryShipmentsBalance', 'reports.tankerShipments')
        and workplace_settings_values.name = 'refineryFilter')
    or (workplace_settings.workplace_id = 'reports.pipeOilSupplies'
        and workplace_settings_values.name = 'producerFilter'));
