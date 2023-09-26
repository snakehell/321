update loading_instruction_document_types set name = 'MASTER''S RECEIPT FOR SAMPLES' where name = 'MSTR''S RCPT FOR SAMPLES';
update loading_instruction_document_types set name = 'MASTER''S RECEIPT FOR DOCUMENTS' where name = 'MSTR''S RCPT FOR DOCUMENTS';
update loading_instruction_document_types set name = 'MATERIAL SAFETY DATA SHEET' where name = 'MSDS';

update loading_instruction_document_types set default_copies_number = '3' where name = 'BILLS OF LADING';
