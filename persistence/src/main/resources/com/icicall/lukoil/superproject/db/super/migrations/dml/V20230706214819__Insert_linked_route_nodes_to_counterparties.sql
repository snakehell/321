insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '1007'
                                                           and rn.code in ('8792',
                                                                          '9051',
                                                                          '9214',
                                                                          '9225',
                                                                          '8886',
                                                                          '9041',
                                                                          '8940',
                                                                          '8885',
                                                                          '8939',
                                                                          '12815',
                                                                          '8884',
                                                                          '12837',
                                                                          '18778');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '1023'
                                                           and rn.code in ('8864',
                                                                          '9236',
                                                                          '8744',
                                                                          '9308');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '4925'
                                                           and rn.code in ('8872',
                                                                          '16393',
                                                                          '18983',
                                                                          '9101');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '1689'
                                                           and rn.code in ('9056',
                                                                          '9216',
                                                                          '8772',
                                                                          '8884',
                                                                          '12837',
                                                                          '16662',
                                                                          '16663');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '964'
                                                           and rn.code in ('9049');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '7875'
                                                           and rn.code in ('9236',
                                                                          '9308',
                                                                          '9250');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '4909'
                                                           and rn.code in ('8744');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '2201'
                                                           and rn.code in ('8885');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '373'
                                                           and rn.code in ('8772');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '198349'
                                                           and rn.code in ('9255',
                                                                          '9086');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '1078'
                                                           and rn.code in ('9091',
                                                                           '19373',
                                                                          '19086',
                                                                          '18928');

insert into counterparties_route_nodes(counterparty_id, route_node_id)
select c.id, rn.id from counterparties c, route_nodes rn where c.code = '160982'
                                                           and rn.code in ('16365',
                                                                           '9035',
                                                                           '19431');
