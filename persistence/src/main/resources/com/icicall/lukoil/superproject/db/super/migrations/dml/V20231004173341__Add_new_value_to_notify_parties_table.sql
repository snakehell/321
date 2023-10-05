insert into notify_parties values
                               (md5(random()::text || clock_timestamp()::text)::uuid, 'STAR RAFINERI A.S.');
