update workplace_settings_values
set value = value || ',tankersFilter'
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.planBatches')
  and name = 'filterOrder'
  and value not like '%tankersFilter%';
