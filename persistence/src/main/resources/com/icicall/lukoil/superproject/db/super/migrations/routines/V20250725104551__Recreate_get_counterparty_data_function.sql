create or replace function get_counterparty_data(counterparty_id        uuid,
                                                 on_date                date    default null,

                                                 out    code            varchar,
                                                 out    name            varchar,
                                                 out    full_name       varchar,
                                                 out    english_name    varchar,
                                                 out    country_id      uuid,
                                                 out    historical      boolean)
    returns setof record
    language SQL
    stable
as $$
    select c.code,
           coalesce(hist.name, c.name) as name,
           coalesce(hist.full_name, c.full_name) as full_name,
           coalesce(hist.english_name, c.english_name) as english_name,
           coalesce(hist.country_id, c.country_id) as country_id,
           coalesce(hist.historical, false) as historical
    from counterparties c
             left join lateral (
        select h.name,
               h.full_name,
               h.english_name,
               h.country_id,
               true as historical
        from counterparty_histories h
        where h.counterparty_id = c.id
          and $2 is not null
          and $2 between h.start_date and h.end_date
        order by h.start_date, h.end_date desc, name, id
        limit 1) hist on $2 is not null
    where c.id = $1
$$;
