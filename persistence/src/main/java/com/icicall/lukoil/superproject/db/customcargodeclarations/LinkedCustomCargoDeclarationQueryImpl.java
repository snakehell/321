package com.icicall.lukoil.superproject.db.customcargodeclarations;

import com.icicall.lukoil.superproject.application.customcargodeclarations.LinkedCustomCargoDeclarationQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.LinkedCustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATION_POSITIONS;
import static com.icicall.lukoil.superproject.db.tables.CustomCargoDeclarationSubPositions.CUSTOM_CARGO_DECLARATION_SUB_POSITIONS;
import static com.icicall.lukoil.superproject.db.tables.Uoms.UOMS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static org.jooq.impl.DSL.sum;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LinkedCustomCargoDeclarationQueryImpl implements LinkedCustomCargoDeclarationQuery {

    Jooq jooq;

    @Override
    public List<LinkedCustomCargoDeclarationDto> perform(@NonNull UUID documentId) {
        var query = jooq.create()
                .select(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                        sum(CUSTOM_CARGO_DECLARATION_SUB_POSITIONS.QUANTITY).as(MASS_GOST),
                        UOMS.NAME)
                .from(CUSTOM_CARGO_DECLARATIONS)
                .join(CUSTOM_CARGO_DECLARATION_POSITIONS)
                    .on(CUSTOM_CARGO_DECLARATION_POSITIONS.CUSTOM_CARGO_DECLARATION_ID.eq(CUSTOM_CARGO_DECLARATIONS.ID))
                .join(CUSTOM_CARGO_DECLARATION_SUB_POSITIONS)
                    .on(CUSTOM_CARGO_DECLARATION_SUB_POSITIONS.POSITION_ID.eq(CUSTOM_CARGO_DECLARATION_POSITIONS.ID))
                .join(UOMS)
                    .on(CUSTOM_CARGO_DECLARATION_SUB_POSITIONS.UOM_ID.eq(UOMS.ID))
                .where(CUSTOM_CARGO_DECLARATION_SUB_POSITIONS.ACT_ID.eq(documentId))
                .groupBy(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER, UOMS.NAME);

        return query.fetch(r -> new LinkedCustomCargoDeclarationDto(
                r.get(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER),
                r.get(MASS_GOST),
                r.get(UOMS.NAME)));
    }
}
