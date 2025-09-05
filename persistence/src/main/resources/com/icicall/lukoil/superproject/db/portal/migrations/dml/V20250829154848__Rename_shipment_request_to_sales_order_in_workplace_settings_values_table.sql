update workplace_settings_values
set value = replace(value, 'shipmentRequest', 'salesOrder')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.cargoMovement')
  and name in ('columnsWidth', 'columnOrder', 'columnVisibility');

update workplace_settings_values
set value = replace(value, 'shipmentRequestFilter', 'salesOrderNumberFilter')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.cargoMovement')
  and name = 'filterOrder';
