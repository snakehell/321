-- Обновляем порядок колонок: добавляем drainDeviation сразу после remains.
-- Обрабатываем два случая:
-- 1. Если remains не последняя - вставляем drainDeviation между remains и следующей колонкой
-- 2. Если remains последняя - добавляем drainDeviation в конец списка
update workplace_settings_values
set value = case
                when value like '%remains,%' then replace(value, 'remains,', 'remains,drainDeviation,')
                when value like '%remains' then value || ',drainDeviation'
                else value
            end
where workplace_settings_id in (select id
                                from workplace_settings
                                where workplace_id = 'main.cargoMovement')
  and name = 'columnOrder';

-- Обновляем видимость колонок: добавляем drainDeviation в список скрытых колонок
-- Добавление происходит только если в текущем списке уже присутствует колонка remains
update workplace_settings_values
set value = value || ',drainDeviation'
where workplace_settings_id in (select id
                                from workplace_settings
                                where workplace_id = 'main.cargoMovement')
  and name = 'columnVisibility'
  and value like '%remains%';

-- Обновляем ширины колонок: добавляем drainDeviation с такой же шириной как у remains
-- Регулярное выражение 'remains:([^,]+)' работает так:
-- - Ищет шаблон "remains:" в строке
-- - ([^,]+) - группа захвата, которая извлекает один или более любых символов, кроме запятой
-- - Таким образом извлекается числовое значение ширины из формата "remains:150" до следующей запятой или конца строки
update workplace_settings_values
set value = value || ',drainDeviation:' || substring(value from 'remains:([^,]+)')
where workplace_settings_id in (select id
                                from workplace_settings
                                where workplace_id = 'main.cargoMovement')
  and name = 'columnsWidth';

-- Обновляем видимость значений в инфопанели: добавляем summaryDrainDeviationSubtotalId в список
-- Добавление происходит только если в текущем списке уже присутствует значение summaryRemainsSubtotalId
update workplace_settings_values
set value = value || ',summaryDrainDeviationSubtotalId'
where workplace_settings_id in (select id
                                from workplace_settings
                                where workplace_id = 'main.cargoMovement')
  and name = 'subtotalsVisibility'
  and value like '%summaryRemainsSubtotalId%';

-- Обновляем видимость значений в инфопанели: добавляем summaryDrainDeviationBySelectedItemsSubtotalId в список
-- Добавление происходит только если в текущем списке уже присутствует значение summaryRemainsBySelectedItemsSubtotalId
update workplace_settings_values
set value = value || ',summaryDrainDeviationBySelectedItemsSubtotalId'
where workplace_settings_id in (select id
                                from workplace_settings
                                where workplace_id = 'main.cargoMovement')
  and name = 'subtotalsVisibility'
  and value like '%summaryRemainsBySelectedItemsSubtotalId%';
