with ranked_positions as (
    select tp.id as position_id,
           row_number() over (partition by tp.plan_batch_id
               order by t.shipping_date_since desc nulls last,
                   t.shipping_date_till desc nulls last,
                   tp.net_volume desc) as priority
    from tankerload_positions tp
    join tankerloads t on t.id = tp.tankerload_id
    join plan_batches pb on pb.id = tp.plan_batch_id
    where pb.deleted is false
      and not exists (select 1
                      from tankerload_positions tp2
                      where tp2.plan_batch_id = pb.id
                        and tp2.initial = true)
)
update tankerload_positions
set initial = true
where exists (select 1
              from ranked_positions rp
              where rp.position_id = tankerload_positions.id and rp.priority = 1);
