create table if not exists custom_cargo_declaration_sub_positions (
    id                                          uuid            not null,
    position_id                                 uuid            not null,
    act_id                                      uuid            not null,
    quantity                                    numeric(13,3)   not null,
    uom_id                                      uuid            not null,

    constraint custom_cargo_declaration_sub_positions_pk primary key (id),
    constraint custom_cargo_declaration_sub_positions_position_id_fk foreign key (position_id)
        references custom_cargo_declaration_positions (id) on delete cascade,
    constraint custom_cargo_declaration_sub_positions_uom_id_fk foreign key (uom_id)
        references uoms (id),
    constraint custom_cargo_declaration_sub_positions_act_id_fk foreign key (act_id)
        references transshipment_acts (id)
);

create table if not exists custom_cargo_declaration_sub_positions_aud (
    id                                          uuid            not null,
    rev                                         integer         not null,
    revtype                                     smallint,
    position_id                                 uuid,
    act_id                                      uuid,
    quantity                                    numeric(13,3),
    uom_id                                      uuid,

    constraint custom_cargo_declaration_sub_positions_aud_pk primary key (id, rev),
    constraint custom_cargo_declaration_sub_positions_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
