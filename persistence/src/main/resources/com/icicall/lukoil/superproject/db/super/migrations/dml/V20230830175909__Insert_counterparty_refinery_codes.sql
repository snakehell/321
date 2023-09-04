-- VNPZ
insert into counterparty_codes(id, counterparty_id, code_type, value)
select md5(random()::text || clock_timestamp()::text)::uuid, c.id, 'KSSS_REFINERY', '2100'
    from counterparties c
    where c.code = '1078'
      and not exists(
          select * from counterparty_codes f where f.counterparty_id = c.id and f.code_type = 'KSSS_REFINERY');

-- NNOS
insert into counterparty_codes(id, counterparty_id, code_type, value)
select md5(random()::text || clock_timestamp()::text)::uuid, c.id, 'KSSS_REFINERY', '2200'
from counterparties c
where c.code = '160982'
  and not exists(
        select * from counterparty_codes f where f.counterparty_id = c.id and f.code_type = 'KSSS_REFINERY');

-- PNOS
insert into counterparty_codes(id, counterparty_id, code_type, value)
select md5(random()::text || clock_timestamp()::text)::uuid, c.id, 'KSSS_REFINERY', '2000'
from counterparties c
where c.code = '198349'
  and not exists(
        select * from counterparty_codes f where f.counterparty_id = c.id and f.code_type = 'KSSS_REFINERY');

-- UNP
insert into counterparty_codes(id, counterparty_id, code_type, value)
select md5(random()::text || clock_timestamp()::text)::uuid, c.id, 'KSSS_REFINERY', '2300'
from counterparties c
where c.code = '157143'
  and not exists(
        select * from counterparty_codes f where f.counterparty_id = c.id and f.code_type = 'KSSS_REFINERY');

-- Stavrolen
insert into counterparty_codes(id, counterparty_id, code_type, value)
select md5(random()::text || clock_timestamp()::text)::uuid, c.id, 'KSSS_REFINERY', '9200'
from counterparties c
where c.code = '2003'
  and not exists(
        select * from counterparty_codes f where f.counterparty_id = c.id and f.code_type = 'KSSS_REFINERY');

-- Saratovorgsintez
insert into counterparty_codes(id, counterparty_id, code_type, value)
select md5(random()::text || clock_timestamp()::text)::uuid, c.id, 'KSSS_REFINERY', '9300'
from counterparties c
where c.code = '1877'
  and not exists(
        select * from counterparty_codes f where f.counterparty_id = c.id and f.code_type = 'KSSS_REFINERY');
