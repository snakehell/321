with subsoil_licence_kinds (kind_en, kind_ru) AS (VALUES ('VE', 'ВЭ'),
                                                         ('ZE', 'ЗЭ'),
                                                         ('ME', 'МЭ'),
                                                         ('NP', 'НП'),
                                                         ('NR', 'НР'),
                                                         ('NE', 'НЭ'),
                                                         ('PR', 'ПР'),
                                                         ('PE', 'ПЭ'),
                                                         ('TR', 'ТР'),
                                                         ('BRDZH', 'БРДЗХ'),
                                                         ('OE', 'ОЭ'),
                                                         ('PG', 'ПГ'))
update subsoil_licences sl
set kind = (select kind_ru from subsoil_licence_kinds where kind_en = sl.kind);
