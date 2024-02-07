create table if not exists tanker_types (
id                      uuid    not null,
type_name               varchar not null,
sub_type_nullable       boolean not null default false,
sub_sub_type_nullable   boolean not null default false,

constraint tanker_types_pk primary key (id),
constraint tanker_types_uq unique (type_name)
);

create table if not exists tanker_sub_types (
id                     uuid    not null,
sub_type_name          varchar not null,
type_id                uuid,
sub_sub_type_nullable  boolean not null default false,

constraint tanker_sub_types_pk primary key (id),
constraint tanker_sub_types_type_id_fk foreign key (type_id) references tanker_types (id),
constraint tanker_sub_types_uq unique (sub_type_name)
);

create table if not exists tanker_sub_sub_types (
id                              uuid    not null,
sub_sub_type_name               varchar not null,

constraint tanker_sub_sub_types_pk primary key (id),
constraint tanker_sub_sub_types_uq unique (sub_sub_type_name)
);

create table if not exists tanker_types_tanker_sub_sub_types (
type_id uuid not null,
sub_sub_type_id uuid not null,

constraint tanker_types_tanker_sub_sub_types_pk primary key (type_id, sub_sub_type_id),
constraint tanker_types_tanker_sub_sub_types_type_id_fk
    foreign key (type_id) references tanker_types (id),
constraint tanker_types_tanker_sub_sub_types_sub_sub_type_id_fk
    foreign key (sub_sub_type_id) references tanker_sub_sub_types (id)
);

create table if not exists tanker_sub_types_tanker_sub_sub_types (
sub_type_id         uuid not null,
sub_sub_type_id     uuid not null,

constraint tanker_sub_types_tanker_sub_sub_types_pk primary key (sub_type_id, sub_sub_type_id),
constraint tanker_sub_types_tanker_sub_sub_types_sub_type_id_fk
    foreign key (sub_type_id) references tanker_sub_types (id),
constraint tanker_sub_types_tanker_sub_sub_types_sub_sub_type_id_fk
    foreign key (sub_sub_type_id) references tanker_sub_sub_types (id)
);
