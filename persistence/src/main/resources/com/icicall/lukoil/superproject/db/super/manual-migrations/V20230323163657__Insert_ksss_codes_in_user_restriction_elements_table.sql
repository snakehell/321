insert into user_restriction_elements(username, type, value)
select 'admin', 'PRODUCT_CLASS', c.code
from material_technical_resource_classes c
where c.parent_code in ('602010000000000', '602050100000000', '602050200000000');
