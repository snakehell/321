create table if not exists transshipment_action_type_settings (
    id                      uuid        not null,
    action_type             varchar     not null,
    operation               varchar     not null,
    business_operation_id   uuid,

    constraint transshipment_action_type_settings_pk primary key (id),
    constraint transshipment_action_type_settings_business_operation_id_fk
        foreign key (business_operation_id) references business_operations (id)
);
