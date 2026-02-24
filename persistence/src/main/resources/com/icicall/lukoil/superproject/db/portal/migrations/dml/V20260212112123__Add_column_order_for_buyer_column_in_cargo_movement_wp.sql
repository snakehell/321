with cargo_movement_settings as (
    select
        wsv.workplace_settings_id,
        max(wsv.value) filter (where wsv.name = 'cargoTypeFilter') as cargo_type,
        max(wsv.value) filter (where wsv.name = 'reportDataTypeFilter') as report_type
    from workplace_settings_values wsv
    join workplace_settings ws
        on ws.id = wsv.workplace_settings_id
    where ws.workplace_id = 'main.cargoMovement'
        and wsv.name in ('cargoTypeFilter', 'reportDataTypeFilter')
    group by wsv.workplace_settings_id
)

-- Условия для добавления согласно условиям отображения соответствующих столбцов в рабочем месте
update workplace_settings_values wsv
set value =
    case
        when cms.cargo_type = 'OIL_PRODUCT'
            then replace(wsv.value, 'contract', 'contract,buyer')

        when cms.cargo_type in ('OIL', 'GAS_CONDENSATE')
                 and cms.report_type in ('TRANSSHIPMENT', 'RECEIPT_TRANSSHIPMENT')
            then replace(wsv.value, 'salesContract', 'salesContract,buyer')
        else wsv.value
    end
from cargo_movement_settings cms
where wsv.workplace_settings_id = cms.workplace_settings_id
    and wsv.name = 'columnOrder';
