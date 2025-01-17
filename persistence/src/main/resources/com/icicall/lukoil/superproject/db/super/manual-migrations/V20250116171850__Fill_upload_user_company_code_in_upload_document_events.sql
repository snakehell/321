update upload_document_events as e set upload_user_company_code = v.company_code
from (values('aandreev', null, '1071'),
            ('abotvinnikova', null, '1071'),
            ('aburakova', null, '1071'),
            ('admin', null, '1071'),
            ('adyukova', null, '1071'),
            ('ashalaev', null, '1071'),
            ('chernyshog', null, '1071'),
            ('dkrasnov', null, '1071'),
            ('erikovaev', null, '1071'),
            ('fadeevaayu', null, '1071'),
            ('mbelyaeva', null, '1071'),
            ('morozvyu', null, '49109'),
            ('mosijkonv', null, '1071'),
            ('ovcharenkois', null, '1071'),
            ('pryakhiniv', null, '49109'),
            ('sdevyatkina', null, '292086'),
            ('umarovmb', null, '1071'),
            ('vashaevbh', null, '1071'),
            (null, 'OUTSIDE_LOAD', '2179')) as v (username, source, company_code)
where (v.source is not null and v.source = e.source)
   or v.username = e.upload_username;
