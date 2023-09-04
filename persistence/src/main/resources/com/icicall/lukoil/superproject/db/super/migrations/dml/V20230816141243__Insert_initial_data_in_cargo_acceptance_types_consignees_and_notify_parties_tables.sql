insert into cargo_acceptance_types values
                             (md5(random()::text || clock_timestamp()::text)::uuid, '"CLEAN ON BOARD"'),
                             (md5(random()::text || clock_timestamp()::text)::uuid, '"CLEAN ON BOARD" and "RECEIVED ON BOARD"'),
                             (md5(random()::text || clock_timestamp()::text)::uuid, '"CLEAN ON BOARD" and "SHIPPED ON BOARD"');

insert into consignees values
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'TO THE ORDER OF LITASCO SA');

insert into notify_parties values
                        (md5(random()::text || clock_timestamp()::text)::uuid, '"S.C. RAFO S,A., ONESTI"'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, '"TUPRAS, Turkish Petroleum Refineries Corp. Izmit/Turkey"'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'LITASCO SA'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, '"LIKOIL NEFTOCHIM BOURGAS AD"'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, '"OMV SUPPLY AND TRADING AG ZUG"'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'S.C. "OIL TERMINAL "S.A."'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'S.C. "PETROTEL LUKOIL "S.A."'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'TUPRAS - TURKISH PETROLEUM REFINERIES CORP."'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'VALERO MARKETING AND SUPPLY COMPANY, SAN ANTONIO, TEXAS'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'GS CALTEX CORPORATION'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'OMV PETROM S.A. -22 Coralilor Street (PETROM CITY), zip code 013329, sector 1, Bucharest, Romania'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'SHANDONG TIANHONG CHEMICAL CO., WEST OF GANG 1 ROAD NORTH OF GANGBEI 1 ROAD DONGYING PORT, SHANDONG CHINA 257200NOTIFY PARTY: SHANDONG TIANHONG CHEMICAL CO., LTD WEST OF GANGXI 1 ROAG NORTH OF GANGBEI 1 ROAD DONGYING PORT, SHANDON'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'STATOIL ASA'),
                        (md5(random()::text || clock_timestamp()::text)::uuid, 'SHANDONG TIANHONG CHEMICAL CO., LTD WEST OF GANgXI 1 ROAD NORTH OF GANGBEI 1 ROAD DONGYING PORT, SHANDONG CHINA 257200');
