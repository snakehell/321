update upload_document_events set source =
    case
        when upload_username ~ '^.+@.+[.][A-Za-z]+$' then 'OUTSIDE_LOAD'
        else 'MANUAL_LOAD'
    end;
