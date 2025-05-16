-- create tables
create table if not exists messages (
    id                  uuid        not null,
    message_id          varchar     not null,
    subject             varchar,
    sent_timestamp      timestamp   not null,
    sender              varchar,
    received_timestamp  timestamp,
    uploaded_timestamp  timestamp,
    content_type        varchar,
    content             varchar,
    size                integer,
    receiver            varchar     not null,
    host                varchar     not null,
    mail_account_user   varchar     not null,
    created_timestamp   timestamp   not null default current_timestamp,
    modified_timestamp  timestamp,

    constraint messages_pk primary key (id)
);

create table if not exists attachments_headers (
    id                  uuid        not null,
    message_id          uuid        not null,
    file_name           varchar     not null,
    content_type        varchar,
    size                integer,
    created_timestamp   timestamp   not null default current_timestamp,
    modified_timestamp  timestamp,

    constraint attachments_headers_pk primary key (id),
    constraint attachments_headers_message_id_fk
       foreign key (message_id) references messages(id) on delete cascade
);

create table if not exists attachments (
    attachment_header_id    uuid    not null,
    content     bytea,
    created_timestamp   timestamp   not null default current_timestamp,
    modified_timestamp  timestamp,

    constraint attachments_pk primary key (attachment_header_id),
    constraint attachments_id_fk
       foreign key (attachment_header_id) references attachments_headers(id) on delete cascade
);

--add comments
comment on table messages is 'Метаинформация писем';
comment on column messages.id is 'ID';
comment on column messages.message_id is 'Идентификатор письма';
comment on column messages.subject is 'Тема письма';
comment on column messages.sent_timestamp is 'Дата и время отправки письма';
comment on column messages.sender is 'Отправитель';
comment on column messages.received_timestamp is 'Дата и время первого прочтения';
comment on column messages.uploaded_timestamp is 'Дата и время загрузки письма путём сохранения в БД';
comment on column messages.content_type is 'Тип контента';
comment on column messages.content is 'Текст письма';
comment on column messages.size is 'Размер в байтах';
comment on column messages.receiver is 'Получатель (ящик, с которого получено письмо)';
comment on column messages.host is 'Адрес почтового сервера';
comment on column messages.mail_account_user is 'Пользователь, под которым выполнено подключение к почтовому серверу';
comment on column messages.created_timestamp is 'Дата и время создания записи в бд (автогенерация)';
comment on column messages.modified_timestamp is 'Дата и время изменения записи в бд (автогенерация)';

comment on table attachments_headers is 'Заголовки вложений';
comment on column attachments_headers.id is 'ID';
comment on column attachments_headers.message_id is 'Ссылка на идентификатор записи в таблице messages';
comment on column attachments_headers.file_name is 'Наименование файла';
comment on column attachments_headers.content_type is 'Тип контента';
comment on column attachments_headers.size is 'Размер файла в байтах';
comment on column attachments_headers.created_timestamp is 'Дата и время создания записи в бд (автогенерация)';
comment on column attachments_headers.modified_timestamp is 'Дата и время изменения записи в бд (автогенерация)';

comment on table attachments is 'Содержимое вложений';
comment on column attachments.attachment_header_id is 'ID, ссылка на идентификатор записи в таблице attachments_headers';
comment on column attachments.content is 'Содержимое файла';
comment on column attachments.created_timestamp is 'Дата и время создания записи в бд (автогенерация)';
comment on column attachments.modified_timestamp is 'Дата и время изменения записи в бд (автогенерация)';
