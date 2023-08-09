create table if not exists business_operation_cargo_types (
    business_operation_id   uuid        not null,
    cargo_type              varchar     not null,

    constraint business_operation_cargo_types_pk primary key (business_operation_id, cargo_type),
    constraint business_operation_cargo_types_business_operation_id_fk
        foreign key (business_operation_id) references business_operations (id)
);

create table if not exists business_operation_cargo_types_aud (
    rev                     integer     not null,
    revtype                 smallint,
    business_operation_id   uuid        not null,
    cargo_type              varchar     not null,

    constraint business_operation_cargo_types_aud_pk primary key (business_operation_id, cargo_type, rev),
    constraint business_operation_cargo_types_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
