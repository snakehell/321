update workplace_settings_values
set name = 'salesPlacesFilter'
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id in ('reports.oilQuality', 'reports.fullRegisterShipmentData', 'reports.pipeOilSupplies'))
  and name = 'salesPlaceFilter';
