insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Handymax'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Handymax');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Handysize'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Handysize');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Large Capesize'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Large Capesize');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Minibulk'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Minibulk');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'OverPanamax'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'OverPanamax');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Panamax'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Panamax');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Small Capesize'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Small Capesize');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'VLOC'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'VLOC');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'General Cargo Vessels'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'General Cargo Vessels');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Passenger General Cargo Vessels'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Passenger General Cargo Vessels');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Oil Bulk Ore Carriers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Oil Bulk Ore Carriers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Special'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Special');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Urea Carriers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Urea Carriers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Containers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Containers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Vehicle Carriers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Vehicle Carriers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Anchor Handling Tug Supply'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Anchor Handling Tug Supply');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Crew / Supply'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Crew / Supply');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Drilling'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Drilling');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Offshore Tug / Supply'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Offshore Tug / Supply');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Pipe (various)'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Pipe (various)');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Platform / Storage'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Platform / Storage');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Platform Supply'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Platform Supply');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Support / Safety'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Support / Safety');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Crew Boats'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Crew Boats');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Landing Craft'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Landing Craft');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Mooring Vessels'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Mooring Vessels');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Unclassified'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Unclassified');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Buoy Lighthouse'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Buoy Lighthouse');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Cable Layers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Cable Layers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Crane Ships'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Crane Ships');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Dredgers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Dredgers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Fire Fighting'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Fire Fighting');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Hopper Dredgers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Hopper Dredgers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Hospitals'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Hospitals');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Icebreakers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Icebreakers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Naval / Naval Auxiliary'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Naval / Naval Auxiliary');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Patrol'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Patrol');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Pilot'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Pilot');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Pollution Control'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Pollution Control');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Power Ships'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Power Ships');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Research'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Research');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Sail Training'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Sail Training');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Salvage'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Salvage');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Search and Rescue'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Search and Rescue');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Tank Cleaning'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Tank Cleaning');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Training'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Training');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Trans-shipment'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Trans-shipment');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Utility'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Utility');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Waste Disposal'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Waste Disposal');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Work Repair'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Work Repair');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Barge Carriers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Barge Carriers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Heavy Load Carriers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Heavy Load Carriers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Livestock Carriers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Livestock Carriers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Nuclear Fuel Carriers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Nuclear Fuel Carriers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Stone Carriers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Stone Carriers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Pusher Tugs'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Pusher Tugs');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Tugs'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Tugs');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'LGC'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'LGC');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MGC'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'MGC');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'SGC'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'SGC');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'VLGC'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'VLGC');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Aframax / LRII'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Aframax / LRII');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Coastal'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Coastal');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Handy'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Handy');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Medium'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Medium');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Small'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Small');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Suezmax'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Suezmax');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'ULCC'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'ULCC');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'VLCC'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'VLCC');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Asphalt / Bitumen Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Asphalt / Bitumen Tankers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Bunkering Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Bunkering Tankers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Caprolactam Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Caprolactam Tankers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'CO2 Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'CO2 Tankers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Edible Oil Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Edible Oil Tankers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Fruit Juice Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Fruit Juice Tankers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Latex Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Latex Tankers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Molasses Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Molasses Tankers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Others'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Others');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Vegetable Oil Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Vegetable Oil Tankers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Water Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Water Tankers');

insert into tanker_sub_sub_types (id, sub_sub_type_name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Wine Tankers'
where not exists(select * from tanker_sub_sub_types where sub_sub_type_name = 'Wine Tankers');
