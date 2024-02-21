insert into tanker_names(id, tanker_id, english_name, name, since_date, till_date)
    (select md5(random()::text || clock_timestamp()::text)::uuid,
            tanker_name.id,
            tanker_name.name,
            tanker_name.name_ru,
            tanker_name.since_date,
            tanker_name.till_date
     from (select null_ex_name.id,
                  null_ex_name.name,
                  null_ex_name.name_ru,
                  coalesce(null_ex_name.built::date, '2000-01-01'::date) as since_date,
                  null::date                                             as till_date
           from tankers null_ex_name
           where null_ex_name.ex_name is null
           union all
           select actual_name_where_present_ex_name.id,
                  actual_name_where_present_ex_name.name,
                  actual_name_where_present_ex_name.name_ru,
                  coalesce(actual_name_where_present_ex_name.built::date + count_ex_names.ex_names_number,
                           '2000-01-01'::date + count_ex_names.ex_names_number) as since_date,
                  null::date                                                    as till_date
           from tankers actual_name_where_present_ex_name
                    left join lateral (
               select count(*)::integer as ex_names_number
               from (select (unnest(string_to_array(actual_name_where_present_ex_name.ex_name, ';;')))
                     from tankers inner_ex_names
                     where inner_ex_names.id = actual_name_where_present_ex_name.id) as list_ex_names
               ) count_ex_names on actual_name_where_present_ex_name.ex_name is not null
           where actual_name_where_present_ex_name.ex_name is not null
             and (actual_name_where_present_ex_name.name not like '-' and
                  actual_name_where_present_ex_name.name not like '(-)')
           union all
           select ex_name.id,
                  split_names.splitted_name as name_en,
                  null                      as name,
                  case
                      when ex_name.built is not null
                          then case
                                   when (row_number() over (partition by ex_name.id)::integer - 1) = 0
                                       then ex_name.built + row_number() over (partition by ex_name.id)::integer - 1
                                   else ex_name.built +
                                        ((row_number() over (partition by ex_name.id)::integer - 1)) end
                      else case
                               when (row_number() over (partition by ex_name.id)::integer - 1) = 0
                                   then '2000-01-01'::date + row_number() over (partition by ex_name.id)::integer - 1
                               else '2000-01-01'::date +
                                    ((row_number() over (partition by ex_name.id)::integer - 1)) end
                      end                   as since_date,
                  case
                      when ex_name.built is not null
                          then case
                                   when (row_number() over (partition by ex_name.id)::integer - 1) = 0
                                       then ex_name.built + row_number() over (partition by ex_name.id)::integer - 1
                                   else ex_name.built +
                                        ((row_number() over (partition by ex_name.id)::integer - 1)) end
                      else case
                               when (row_number() over (partition by ex_name.id)::integer - 1) = 0
                                   then '2000-01-01'::date + row_number() over (partition by ex_name.id)::integer - 1
                               else '2000-01-01'::date +
                                    ((row_number() over (partition by ex_name.id)::integer - 1)) end
                      end                   as till_date
           from tankers ex_name
                    left join lateral (
               select trim(unnest(string_to_array(ex_name.ex_name, ';;'))) as splitted_name
               ) split_names on ex_name.ex_name is not null
           where ex_name.ex_name is not null
             and (split_names.splitted_name not like '-' and split_names.splitted_name not like '(-)')) as tanker_name
     order by tanker_name.id, tanker_name.since_date desc);
