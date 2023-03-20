insert into user_restriction_elements (username, type, value)
select 'admin', 'PRODUCT_CLASS', c.code from material_technical_resource_classes c
where c.parent_code in (select ci.parent_code from material_technical_resource_classes ci
                 where ci.parent_code like '6%');

insert into user_restriction_elements (username, type, value)
select 'admin', 'PRODUCT_CLASS', c.code from material_technical_resource_classes c
where c.parent_code in (select ci.parent_code from material_technical_resource_classes ci
                 where ci.parent_code like '9%');
