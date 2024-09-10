package com.icicall.lukoil.superproject.db.buyerrequirements;

import com.icicall.lukoil.superproject.application.buyerrequirements.BuyerRequirementReportQuery;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementReportDto;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.BUYER_REQUIREMENTS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_BUYER_REQUIREMENTS;
import static com.icicall.lukoil.superproject.db.buyerrequirements.BuyerRequirementInfoView.buildCondition;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BuyerRequirementReportQueryImpl implements BuyerRequirementReportQuery {

    Jooq jooq;

    @Override
    public List<BuyerRequirementReportDto> perform(@NonNull BuyerRequirementSearchCriteria searchCriteria) {
        Field<Boolean> canBeDeleted = field(exists(selectOne()
                .from(LOADING_INSTRUCTION_BUYER_REQUIREMENTS)
                .where(LOADING_INSTRUCTION_BUYER_REQUIREMENTS.BUYER_REQUIREMENT_ID.eq(BUYER_REQUIREMENTS.ID))));

        var query = jooq.create()
                .select(BUYER_REQUIREMENTS.ID,
                        BUYER_REQUIREMENTS.NAME,
                        BUYER_REQUIREMENTS.REQUIREMENT_TEXT,
                        BUYER_REQUIREMENTS.ACTIVE,
                        canBeDeleted)
                .from(BUYER_REQUIREMENTS)
                .where(buildCondition(searchCriteria))
                .orderBy(BUYER_REQUIREMENTS.ACTIVE.desc(), BUYER_REQUIREMENTS.NAME);

        return query.fetch(r -> BuyerRequirementReportDto.builder()
                .id(r.get(BUYER_REQUIREMENTS.ID))
                .name(r.get(BUYER_REQUIREMENTS.NAME))
                .requirementText(r.get(BUYER_REQUIREMENTS.REQUIREMENT_TEXT))
                .active(r.get(BUYER_REQUIREMENTS.ACTIVE))
                .canBeDeleted(r.get(canBeDeleted))
                .build());
    }
}
