package com.icicall.lukoil.superproject.db.freightconditions;

import com.icicall.lukoil.superproject.application.freightconditions.FreightConditionReportQuery;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionReportDto;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.FREIGHT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.freightconditions.FreightConditionsInfoView.buildCondition;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FreightConditionReportQueryImpl implements FreightConditionReportQuery {

    Jooq jooq;

    @Override
    public List<FreightConditionReportDto> perform(@NonNull FreightConditionsSearchCriteria searchCriteria) {
        var canBeDeleted = field(notExists(selectOne()
                .from(LOADING_INSTRUCTIONS)
                .where(LOADING_INSTRUCTIONS.FREIGHT_CONDITION_ID.eq(FREIGHT_CONDITIONS.ID))));

        var query = jooq.create()
                .select(FREIGHT_CONDITIONS.ID,
                        FREIGHT_CONDITIONS.NAME,
                        FREIGHT_CONDITIONS.ACTIVE,
                        canBeDeleted)
                .from(FREIGHT_CONDITIONS)
                .where(buildCondition(searchCriteria));

        return query.fetch(r -> FreightConditionReportDto.builder()
                .id(r.get(FREIGHT_CONDITIONS.ID))
                .name(r.get(FREIGHT_CONDITIONS.NAME))
                .active(r.get(FREIGHT_CONDITIONS.ACTIVE))
                .canBeDeleted(r.get(canBeDeleted))
                .build());
    }
}
