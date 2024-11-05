update tanker_names
set name =
        case
            when name = 'ВОЛГОНЕФТ' then 'ВОЛГОНЕФТЬ'
            when name = 'ВОЛГОНЕФТ134' then 'ВОЛГОНЕФТЬ-134'
            when name like 'ВОЛГОНЕФТ %' then replace(name, 'ВОЛГОНЕФТ ', 'ВОЛГОНЕФТЬ-')
            when name like 'ВОЛГОНЕФТ-%' then replace(name, 'ВОЛГОНЕФТ-', 'ВОЛГОНЕФТЬ-')
            when name like 'ВОЛГОНЕФТИ %' then replace(name, 'ВОЛГОНЕФТИ ', 'ВОЛГОНЕФТЬ-')
            when name like 'ВОЛГОНЕФТИ-%' then replace(name, 'ВОЛГОНЕФТИ-', 'ВОЛГОНЕФТЬ-')
            when name like 'ВОЛГОНЕФТЬ %' then replace(name, 'ВОЛГОНЕФТЬ ', 'ВОЛГОНЕФТЬ-')
            else name
        end,
    english_name =
        case
            when english_name = 'VOLGONEFT134' then 'VOLGONEFT-134'
            when english_name like 'VOLGONEFT %' then replace(english_name, 'VOLGONEFT ', 'VOLGONEFT-')
            when english_name like 'VOLGONEFTY %' then replace(english_name, 'VOLGONEFTY ', 'VOLGONEFT-')
            when english_name like 'VOLGONEFTY-%' then replace(english_name, 'VOLGONEFTY-', 'VOLGONEFT-')
            else english_name
        end
where name like 'ВОЛГОНЕФТ%';

update tanker_names
set name =
        case
            when name = 'ЛЕНАНЕФТ' then 'ЛЕНАНЕФТЬ'
            when name like 'ЛЕНАНЕФТ %' then replace(name, 'ЛЕНАНЕФТ ', 'ЛЕНАНЕФТЬ-')
            when name like 'ЛЕНАНЕФТ-%' then replace(name, 'ЛЕНАНЕФТ-', 'ЛЕНАНЕФТЬ-')
            when name like 'ЛЕНАНЕФТИ-%' then replace(name, 'ЛЕНАНЕФТИ-', 'ЛЕНАНЕФТЬ-')
            when name like 'ЛЕНАНЕФТЬ %' then replace(name, 'ЛЕНАНЕФТЬ ', 'ЛЕНАНЕФТЬ-')
            else name
        end,
    english_name =
        case
            when english_name like 'LENANEFT %' then replace(english_name, 'LENANEFT ', 'LENANEFT-')
            when english_name like 'LENANEFTY-%' then replace(english_name, 'LENANEFTY-', 'LENANEFT-')
            else english_name
        end
where name like 'ЛЕНАНЕФТ%';
