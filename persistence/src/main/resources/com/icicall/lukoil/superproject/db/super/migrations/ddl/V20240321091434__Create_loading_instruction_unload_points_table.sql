create table if not exists loading_instruction_unload_points (
    id                     uuid not null,
    loading_instruction_id uuid not null,
    unload_point_id        uuid not null,
    bill_of_lading_number  integer,

    constraint loading_instruction_unload_points_pk primary key (id),
    constraint loading_instruction_unload_points_unload_point_id_fk foreign key (unload_point_id) references unload_points (id),
    constraint loading_instruction_unload_points_loading_instruction_id_fk foreign key (loading_instruction_id) references loading_instructions (id)
);

create table if not exists loading_instruction_unload_points_aud (
    id                     uuid    not null,
    rev                    integer not null,
    revtype                smallint,
    loading_instruction_id uuid,
    unload_point_id        uuid,
    bill_of_lading_number  integer,

    constraint loading_instruction_unload_points_aud_pk primary key (id, rev),
    constraint loading_instruction_unload_points_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
