package com.icicall.lukoil.superproject.db.signingconditions;

import com.icicall.lukoil.superproject.application.singningconditions.SigningConditionsReportQuery;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionReportDto;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.SIGNING_CONDITIONS;
import static com.icicall.lukoil.superproject.db.signingconditions.SigningConditionsInfoView.buildCondition;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SigningConditionsReportQueryImpl implements SigningConditionsReportQuery {

    Jooq jooq;

    @Override
    public List<SigningConditionReportDto> perform(@NonNull SigningConditionsSearchCriteria searchCriteria) {
        var canBeDeleted = field(notExists(selectOne()
                .from(LOADING_INSTRUCTIONS)
                .where(LOADING_INSTRUCTIONS.SIGNING_CONDITION_ID.eq(SIGNING_CONDITIONS.ID))));

        var query = jooq.create()
                .select(SIGNING_CONDITIONS.ID,
                        SIGNING_CONDITIONS.NAME,
                        SIGNING_CONDITIONS.ACTIVE,
                        canBeDeleted)
                .from(SIGNING_CONDITIONS)
                .where(buildCondition(searchCriteria));

        return query.fetch(r -> SigningConditionReportDto.builder()
                .id(r.get(SIGNING_CONDITIONS.ID))
                .name(r.get(SIGNING_CONDITIONS.NAME))
                .active(r.get(SIGNING_CONDITIONS.ACTIVE))
                .canBeDeleted(r.get(canBeDeleted))
                .build());
    }
}
