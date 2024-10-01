insert into counterparty_roles(counterparty_id, role)
select c.id, 'SCHEDULE_OWNER' from counterparties c where c.code = '1071';
