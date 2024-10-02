insert into external_linked_document_types (id, name, code, search_keyword)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Акты отгрузки', 'ACDP', 'DISPATCH'
    where not exists(select * from external_linked_document_types where code = 'ACDP' and search_keyword = 'DISPATCH');

insert into external_linked_document_types (id, name, code, search_keyword)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Акты приема', 'ACRC', 'RECEIPT'
    where not exists(select * from external_linked_document_types where code = 'ACRC' and search_keyword = 'RECEIPT');
