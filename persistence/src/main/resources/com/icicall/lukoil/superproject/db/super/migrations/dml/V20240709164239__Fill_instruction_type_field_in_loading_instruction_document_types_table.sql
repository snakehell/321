update loading_instruction_document_types set instruction_type = 'BILLS_OF_LADING' where name = 'BILLS OF LADING';
update loading_instruction_document_types set instruction_type = 'CERTIFICATES' where name = 'CERTIFICATE OF QUALITY';
update loading_instruction_document_types set instruction_type = 'CERTIFICATES' where name = 'CERTIFICATE OF QUANTITY';
update loading_instruction_document_types set instruction_type = 'CERTIFICATE_OF_ORIGIN' where name = 'CERTIFICATE OF ORIGIN';
update loading_instruction_document_types set instruction_type = 'CARGO_MANIFEST' where name = 'CARGO MANIFEST';
update loading_instruction_document_types set instruction_type = 'OTHERS' where instruction_type is null;
