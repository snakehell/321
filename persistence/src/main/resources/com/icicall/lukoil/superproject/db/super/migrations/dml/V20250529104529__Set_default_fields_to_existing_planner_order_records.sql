update planned_orders
set addressee = E'В ОТДЕЛ ГРАФИКОВ ТРАНСПОРТИРОВКИ\nНЕФТИ И НЕФТЕПРОДУКТОВ\nПАО "ТРАНСНЕФТЬ"'
where addressee is null;

update planned_orders
set header = 'НА ТРАНСПОРТИРОВКУ НЕФТИ ПО СИСТЕМЕ МАГИСТРАЛЬНЫХ НЕФТЕПРОВОДОВ ПАО "ТРАНСНЕФТЬ"'
where header is null;

update planned_orders
set consignor_id = (select id from counterparties where code = '1071')
where consignor_id is null;
