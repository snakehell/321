alter table if exists external_encoding_dictionaries
rename column ksss_code to dictionary_code;

alter table if exists external_encoding_dictionaries_aud
rename column ksss_code to dictionary_code;
