-- Сначала переносим комментарии из районов сбыта, где они ранее были в формате varchar
with comments as (
    select distinct s.comment as comment, pos.planned_order_id as po_id
    from setting_sales_places s
        join planned_order_settings pos on pos.id = s.setting_id
    where s.comment is not null
)
insert into planned_order_comments(id, sort_number, comment, planned_order_id)
select gen_random_uuid(),
       null,
       c.comment,
       c.po_id
from comments c;

-- Переносим комментарии из самой заявки, где они ранее были в формате varchar
insert into planned_order_comments(id, sort_number, comment, planned_order_id)
select gen_random_uuid(),
       null,
       p.comment,
       p.id
from planned_orders p
where p.comment is not null
  and not exists(select *
                 from planned_order_comments
                 where comment = p.comment
                   and planned_order_id = p.id);
