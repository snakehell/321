alter table if exists upload_messages
    add column if not exists host_sender varchar;
