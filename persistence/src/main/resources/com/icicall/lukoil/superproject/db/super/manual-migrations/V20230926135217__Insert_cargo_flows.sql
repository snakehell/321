INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8792'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8792'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8792'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8792'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8792'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8792'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8792'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8792'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8792'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8792'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '13372'),
       (select id from sales_places where code = '2093'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '16669'),
       (select id from sales_places where code = '1717'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '16698'),
       (select id from sales_places where code = '1717'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '13372'),
       (select id from sales_places where code = '2093'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '16669'),
       (select id from sales_places where code = '1717'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '16698'),
       (select id from sales_places where code = '1717'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8939'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       'SULPHUR',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       'SULPHUR',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9041'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9214'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9214'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9214'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9214'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9214'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9214'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9214'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9214'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9214'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9214'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '13372'),
       (select id from sales_places where code = '2093'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '16669'),
       (select id from sales_places where code = '1717'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '16698'),
       (select id from sales_places where code = '1717'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '9225'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '13372'),
       (select id from sales_places where code = '2093'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '16669'),
       (select id from sales_places where code = '1717'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '16698'),
       (select id from sales_places where code = '1717'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '12815'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '16669'),
       (select id from sales_places where code = '1717'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '16698'),
       (select id from sales_places where code = '1717'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1007'),
       (select id from route_nodes where code = '18778'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       'SULPHUR',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       'SULPHUR',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       'SULPHUR',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8864'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8864'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8864'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8864'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8864'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8864'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8864'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8864'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '8864'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '1023'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '8872'),
       (select id from route_nodes where code = '9036'),
       (select id from sales_places where code = '1198'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '8872'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       'PARAFFIN',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '8872'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '8872'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '9101'),
       (select id from route_nodes where code = '9036'),
       (select id from sales_places where code = '1198'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '9101'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       'PARAFFIN',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '9101'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '9101'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '18983'),
       (select id from route_nodes where code = '9036'),
       (select id from sales_places where code = '1198'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '18983'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       'PARAFFIN',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '18983'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '4925'),
       (select id from route_nodes where code = '18983'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'PARAFFIN',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9236'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9250'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9250'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9250'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9250'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9250'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9250'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9250'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '7875'),
       (select id from route_nodes where code = '9308'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2046005'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       'SULPHUR',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2046005'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       'SULPHUR',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2046005'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       'SULPHUR',
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2046005'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2046005'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2046005'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2046005'),
       (select id from route_nodes where code = '8744'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8884'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '8940'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2078817'),
       (select id from route_nodes where code = '12837'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2164988'),
       (select id from route_nodes where code = '8885'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '9315'),
       (select id from sales_places where code = '88'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '13372'),
       (select id from sales_places where code = '2093'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '16669'),
       (select id from sales_places where code = '1717'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '16698'),
       (select id from sales_places where code = '1717'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2165442'),
       (select id from route_nodes where code = '8886'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '8772'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '8772'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '8772'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '8772'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9056'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9056'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9056'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9056'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9216'),
       (select id from route_nodes where code = '9061'),
       (select id from sales_places where code = '1211'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9216'),
       (select id from route_nodes where code = '19363'),
       (select id from sales_places where code = '2094'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9216'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9216'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9216'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9216'),
       (select id from route_nodes where code = '9177'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9216'),
       (select id from route_nodes where code = '9059'),
       (select id from sales_places where code = '70'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9216'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '9216'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16662'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16662'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16662'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16662'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16662'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16662'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16663'),
       (select id from route_nodes where code = '8774'),
       (select id from sales_places where code = '87'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16663'),
       (select id from route_nodes where code = '8979'),
       (select id from sales_places where code = '2120'),
       NULL,
       'INTERNAL',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16663'),
       (select id from route_nodes where code = '13537'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16663'),
       (select id from route_nodes where code = '8822'),
       (select id from sales_places where code = '66'),
       NULL,
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16663'),
       (select id from route_nodes where code = '8929'),
       (select id from sales_places where code = '34'),
       'SULPHUR',
       'EXPORT',
       'OIL';

INSERT INTO cargo_flows (id, producer_id, departure_point_id, destination_point_id, sales_places_id,
                         compounding_condition, market, cargo_type)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       (select id from counterparties where code = '2595253'),
       (select id from route_nodes where code = '16663'),
       (select id from route_nodes where code = '8926'),
       (select id from sales_places where code = '131'),
       'SULPHUR',
       'EXPORT',
       'OIL';
