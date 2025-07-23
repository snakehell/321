delete from workplace_settings_values
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.cargoMovement'
) and name in ('tankerFilter', 'manufacturerFilter');
