delete from loading_instruction_documents where loading_instruction_document_type_id = (select id
                                                                                        from loading_instruction_document_types
                                                                                        where name = 'MSDS (MATERIAL SAFETY DATA SHEET)');

delete from loading_instruction_document_types where name = 'MSDS (MATERIAL SAFETY DATA SHEET)';
