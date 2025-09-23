update workplace_settings_values
set value = value || ',nominationPositionFilter'
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id in ('main.planBatches', 'main.cargoMovement'))
  and name = 'filterOrder'
  and value not like '%nominationPositionFilter%';
