insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Dry Bulk') and sst.sub_sub_type_name in ('Handymax', 'Handysize', 'Large Capesize', 'Minibulk', 'OverPanamax', 'Panamax', 'Small Capesize', 'VLOC');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('General Cargo') and sst.sub_sub_type_name in ('General Cargo Vessels', 'Passenger General Cargo Vessels');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Other Dry') and sst.sub_sub_type_name in ('Oil Bulk Ore Carriers', 'Special', 'Urea Carriers');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Containers') and sst.sub_sub_type_name in ('Containers');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Ro-Ros') and sst.sub_sub_type_name in ('Vehicle Carriers');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Offshore') and sst.sub_sub_type_name in ('Anchor Handling Tug Supply', 'Crew / Supply', 'Drilling', 'Offshore Tug / Supply', 'Pipe (various)', 'Platform / Storage', 'Platform Supply', 'Support / Safety');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Other Miscellaneous') and sst.sub_sub_type_name in ('Crew Boats', 'Landing Craft', 'Landing Craft', 'Mooring Vessels', 'Unclassified');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Service') and sst.sub_sub_type_name in ('Buoy Lighthouse', 'Cable Layers', 'Crane Ships', 'Dredgers', 'Fire Fighting', 'Hopper Dredgers', 'Hospitals', 'Icebreakers', 'Naval / Naval Auxiliary', 'Patrol', 'Pilot',
                                                                    'Pollution Control', 'Power Ships', 'Research', 'Sail Training', 'Salvage', 'Search and Rescue', 'Tank Cleaning', 'Training', 'Trans-shipment', 'Utility', 'Waste Disposal', 'Work Repair');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Specialized Carriers') and sst.sub_sub_type_name in ('Barge Carriers', 'Heavy Load Carriers', 'Livestock Carriers', 'Nuclear Fuel Carriers', 'Stone Carriers');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Tugs') and sst.sub_sub_type_name in ('Pusher Tugs', 'Tugs');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('LPG Tankers') and sst.sub_sub_type_name in ('LGC', 'MGC', 'SGC', 'VLGC');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Chemical Tankers', 'LNG', 'Oil Tankers', 'Oil Products Tanker') and sst.sub_sub_type_name in ('Aframax / LRII', 'Coastal', 'Handy', 'Medium', 'Panamax', 'Small', 'Suezmax', 'ULCC', 'VLCC');

insert into tanker_sub_types_tanker_sub_sub_types(sub_type_id, sub_sub_type_id)
select st.id, sst.id from tanker_sub_types st, tanker_sub_sub_types sst
where st.sub_type_name in ('Other Tankers') and sst.sub_sub_type_name in ('Asphalt / Bitumen Tankers', 'Bunkering Tankers', 'Caprolactam Tankers', 'CO2 Tankers', 'Edible Oil Tankers',
                                                                          'Fruit Juice Tankers', 'Latex Tankers', 'Molasses Tankers', 'Others', 'Vegetable Oil Tankers', 'Water Tankers', 'Wine Tankers');
