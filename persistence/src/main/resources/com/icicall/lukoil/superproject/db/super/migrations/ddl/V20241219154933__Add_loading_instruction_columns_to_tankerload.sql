alter table if exists tankerloads add column if not exists original_certificates_number integer;

alter table if exists tankerloads_aud add column if not exists original_certificates_number integer;
