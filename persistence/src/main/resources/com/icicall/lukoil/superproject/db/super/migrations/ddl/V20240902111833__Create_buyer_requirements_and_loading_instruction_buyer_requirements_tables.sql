create table if not exists buyer_requirements (
     id                     uuid not null,
     name                   varchar not null,
     requirement_text       varchar not null,
     active                 boolean not null default true,

     constraint buyer_requirements_pk primary key (id)
);

create table if not exists buyer_requirements_aud (
     id                     uuid    not null,
     rev                    integer not null,
     revtype                smallint,
     name                   varchar,
     requirement_text       varchar,
     active                 boolean,

     constraint buyer_requirements_aud_pk primary key (id, rev),
     constraint buyer_requirements_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

create table if not exists loading_instruction_buyer_requirements (
      id                     uuid not null,
      loading_instruction_id uuid not null,
      buyer_requirement_id   uuid not null,
      number                 integer not null,

      constraint loading_instruction_buyer_requirements_pk primary key (id),
      constraint loading_instruction_buyer_requirements_buyer_requirement_id_fk foreign key (buyer_requirement_id) references buyer_requirements (id),
      constraint buyer_requirements_loading_instruction_id_fk foreign key (loading_instruction_id) references loading_instructions (id)
);

create table if not exists loading_instruction_buyer_requirements_aud (
      id                     uuid    not null,
      rev                    integer not null,
      revtype                smallint,
      loading_instruction_id uuid,
      buyer_requirement_id   uuid,
      number                 integer,

      constraint loading_instruction_buyer_requirements_aud_pk primary key (id, rev),
      constraint loading_instruction_buyer_requirements_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
