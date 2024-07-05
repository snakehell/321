create table if not exists payment_assignment_statuses (
    id                   uuid    not null,
    payment_order_status varchar not null,
    shipping_document_id uuid    not null,

    constraint payment_assignment_statuses_pk primary key (id),
    constraint payment_assignment_statuses_shipping_document_id_fk foreign key (shipping_document_id) references shipping_documents (id)
);

create table if not exists payment_assignment_statuses_aud (
    id                   uuid    not null,
    rev                  integer not null,
    revtype              smallint,
    payment_order_status varchar,
    shipping_document_id uuid,

    constraint payment_assignment_statuses_aud_pk primary key (id, rev),
    constraint payment_assignment_statuses_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
