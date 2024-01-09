insert into counterparty_roles(counterparty_id, role)
select c.id, 'THIRD_PARTY' from counterparties c where c.code in ('2068846', '120073', '147807', '153634', '2167041', '2118025', '49337', '139490');

insert into counterparty_roles(counterparty_id, role)
select c.id, 'SELLER' from counterparties c where c.code in ('2123702');
