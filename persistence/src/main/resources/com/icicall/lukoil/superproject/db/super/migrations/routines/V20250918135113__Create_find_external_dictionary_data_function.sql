create or replace function find_external_dictionary_data(belonging          varchar,
                                                         document_type      varchar,
                                                         dictionary_code    varchar,

                                                         out    external_code   varchar,
                                                         out    description     varchar)
    returns setof record
    language SQL
    stable
as $$
    select min(d.external_code) as external_code,
           min(d.description)   as description
    from external_encoding_dictionaries d
    where d.belonging = $1 and d.document_type = $2 and d.dictionary_code = $3
    group by d.dictionary_code
    having count(*) = 1
$$;
