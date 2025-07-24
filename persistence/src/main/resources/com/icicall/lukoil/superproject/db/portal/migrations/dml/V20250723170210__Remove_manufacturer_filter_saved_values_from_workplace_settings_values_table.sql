delete from workplace_settings_values
using workplace_settings
where workplace_settings_values.workplace_settings_id = workplace_settings.id
    and (workplace_settings.workplace_id = 'main.supplyChains'
        and workplace_settings_values.name in ('manufacturerFilter', 'tankerFilter'));
