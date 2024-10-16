create table if not exists shipping_document_uploads (
     id                             uuid    not null,
     payment_assignment_number      varchar not null,
     payment_assignment_text_sent   boolean not null default false,
     route_telegram_text_sent       boolean not null default false,
     route_telegram_correction_text_sent            boolean not null default false,
     payment_assignment_integration_request_sent    boolean not null default false,
     route_telegram_integration_request_sent        boolean not null default false,
     upload_process                 varchar,
     created_timestamp              timestamp   not null,
     modified_timestamp             timestamp,

     constraint shipping_document_uploads_pk primary key (id)
);
