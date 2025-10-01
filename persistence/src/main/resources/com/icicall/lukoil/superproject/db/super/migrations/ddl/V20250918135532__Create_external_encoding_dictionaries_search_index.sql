create index if not exists external_encoding_dictionaries_search_idx
    on external_encoding_dictionaries (belonging, document_type, dictionary_code);
