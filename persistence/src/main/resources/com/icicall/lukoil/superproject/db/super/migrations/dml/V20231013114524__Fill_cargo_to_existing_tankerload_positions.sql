update tankerload_positions tp
set material_id =
        case
            when t.cargo_type = 'OIL'
                then (select id from material_technical_resources where code = '2054')

            when tp.plan_batch_id is not null and t.cargo_type = 'OIL_PRODUCT'
                then (select material_id from plan_batches where id = tp.plan_batch_id)

            when tp.plan_batch_id is null and exists(
                    select 1
                    from transshipment_act_positions tap
                    where tap.tankerload_position_id = tp.id
                )
                then (select ta.material_id
                      from transshipment_act_positions tap
                               join transshipment_acts ta on ta.id = tap.act_id
                      where tap.tankerload_position_id = tp.id
                      limit 1)
            end

from tankerloads t
where tp.tankerload_id = t.id and tp.material_id is null;
