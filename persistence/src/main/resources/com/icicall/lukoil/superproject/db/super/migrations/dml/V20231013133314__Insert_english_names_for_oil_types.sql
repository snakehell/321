update oil_types
set english_name = case
                       when code = '5601' then 'RUSSIAN EXPORT BLEND CRUDE OIL'
                       when code = '5602' then 'SIBERIAN LIGHT CRUDE OIL'
                       when code = '5603' then 'KALININGRAD CRUDE OIL'
                       when code = '5604' then 'CRUDE OIL'
                       when code = '5605' then 'CRUDE OIL'
                       when code = '5607' then 'SANDIBINSKAYA CRUDE OIL'
                       when code = '5608' then 'CRUDE OIL'
                       when code = '5609' then 'CRUDE OIL'
                       when code = '5610' then 'CRUDE OIL'
                       when code = '5611' then 'CRUDE OIL'
                       when code = '5614' then 'CRUDE OIL'
                       when code = '5612' then 'VARANDEY BLEND CRUDE OIL'
                       when code = '5613' then 'CRUDE OIL "ESPO"'
    end;
