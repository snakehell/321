package com.icicall.lukoil.superproject.db.cargoacceptance;

import com.icicall.lukoil.superproject.application.cargoacceptance.CargoAcceptanceTypeReportQuery;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeReportDto;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.CARGO_ACCEPTANCE_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.cargoacceptance.CargoAcceptanceTypeInfoView.buildCondition;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoAcceptanceTypeReportQueryImpl implements CargoAcceptanceTypeReportQuery {

    Jooq jooq;

    @Override
    public List<CargoAcceptanceTypeReportDto> perform(@NonNull CargoAcceptanceTypeSearchCriteria searchCriteria) {
        var canBeDeleted = field(notExists(selectOne()
                .from(LOADING_INSTRUCTIONS)
                .where(LOADING_INSTRUCTIONS.CARGO_ACCEPTANCE_TYPE_ID.eq(CARGO_ACCEPTANCE_TYPES.ID))));

        var query = jooq.create()
                .select(CARGO_ACCEPTANCE_TYPES.ID,
                        CARGO_ACCEPTANCE_TYPES.NAME,
                        CARGO_ACCEPTANCE_TYPES.ACTIVE,
                        canBeDeleted)
                .from(CARGO_ACCEPTANCE_TYPES)
                .where(buildCondition(searchCriteria));

        return query.fetch(r -> CargoAcceptanceTypeReportDto.builder()
                .id(r.get(CARGO_ACCEPTANCE_TYPES.ID))
                .name(r.get(CARGO_ACCEPTANCE_TYPES.NAME))
                .active(r.get(CARGO_ACCEPTANCE_TYPES.ACTIVE))
                .canBeDeleted(r.get(canBeDeleted))
                .build());
    }
}
