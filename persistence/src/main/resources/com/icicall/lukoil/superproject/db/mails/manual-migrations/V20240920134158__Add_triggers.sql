--add triggers
create function table_aud() returns trigger as $$
    begin
        if (tg_op = 'INSERT') then
            new.created_timestamp := current_timestamp;
            new.modified_timestamp := null;
        elsif (tg_op = 'UPDATE') then
            new.modified_timestamp := current_timestamp;
        end if;
        return new;
    end;
$$ language plpgsql;

create trigger messages_aud before insert or update on messages
    for each row execute function table_aud();
create trigger attachments_headers_aud before insert or update on attachments_headers
    for each row execute function table_aud();
create trigger attachments_aud before insert or update on attachments
    for each row execute function table_aud();
