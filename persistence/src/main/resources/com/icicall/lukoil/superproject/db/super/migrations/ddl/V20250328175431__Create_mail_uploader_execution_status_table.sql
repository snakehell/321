create table if not exists mail_uploader_execution_status (
    last_execution_timestamp        timestamp   not null,
    additional_messages_to_upload   varchar,

    constraint mail_uploader_execution_status_pk primary key (last_execution_timestamp)
);

comment on table mail_uploader_execution_status is 'Статус работы коннектора БД для конвертера';
comment on column mail_uploader_execution_status.last_execution_timestamp is 'Дата/время последней успешной загрузки';
comment on column mail_uploader_execution_status.additional_messages_to_upload is 'Список Message-ID (разделитель ";") для повторной загрузки';
