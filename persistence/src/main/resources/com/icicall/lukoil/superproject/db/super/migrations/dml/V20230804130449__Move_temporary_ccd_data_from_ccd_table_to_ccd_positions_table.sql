update custom_cargo_declaration_positions as ccdp
set temporary_custom_declaration_id = ccd.temporary_custom_declaration_id
from (select ccd.id, ccd.temporary_custom_declaration_id
      from custom_cargo_declarations ccd) as ccd
where ccdp.custom_cargo_declaration_id = ccd.id;

update custom_cargo_declaration_positions_aud as ccdp
set temporary_custom_declaration_id = ccd.temporary_custom_declaration_id
from (select ccd.id, ccd.temporary_custom_declaration_id
      from custom_cargo_declarations_aud ccd) as ccd
where ccdp.custom_cargo_declaration_id = ccd.id;
