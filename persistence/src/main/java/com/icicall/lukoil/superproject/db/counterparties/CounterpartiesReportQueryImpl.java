package com.icicall.lukoil.superproject.db.counterparties;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartiesReportQuery;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyReportDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTRIES;
import static com.icicall.lukoil.superproject.db.counterparties.CounterpartiesView.buildActiveNameSearchCondition;
import static com.icicall.lukoil.superproject.db.counterparties.CounterpartiesView.buildCondition;
import static com.icicall.lukoil.superproject.db.counterparties.CounterpartiesView.buildHistoryExistsCondition;
import static com.icicall.lukoil.superproject.db.views.JooqFields.FOUND_BY_HISTORY_NAME;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartiesReportQueryImpl implements CounterpartiesReportQuery {

    Jooq jooq;

    @Override
    public List<CounterpartyReportDto> perform(@NonNull CounterpartySearchCriteria searchCriteria) {
        val foundByHistoryName = getFoundByHistoryNameField(COUNTERPARTIES.ID, searchCriteria.getNameTemplate());

        val query = jooq.create()
                .select(COUNTERPARTIES.ID,
                        COUNTERPARTIES.CODE,
                        COUNTERPARTIES.NAME,
                        COUNTERPARTIES.ACTIVE,
                        COUNTRIES.NAME,
                        foundByHistoryName.as(FOUND_BY_HISTORY_NAME))
                .from(COUNTERPARTIES)
                .leftJoin(COUNTRIES)
                    .on(COUNTRIES.ID.eq(COUNTERPARTIES.COUNTRY_ID))
                .where(buildCondition(searchCriteria, foundByHistoryName))
                .orderBy(FOUND_BY_HISTORY_NAME);

        return query.fetch(record -> CounterpartyReportDto.builder()
                .id(record.get(COUNTERPARTIES.ID))
                .code(record.get(COUNTERPARTIES.CODE))
                .name(record.get(COUNTERPARTIES.NAME))
                .active(record.get(COUNTERPARTIES.ACTIVE))
                .countryName(record.get(COUNTRIES.NAME))
                .foundByHistoryName(record.get(FOUND_BY_HISTORY_NAME))
                .build());
    }

    private Field<Boolean> getFoundByHistoryNameField(@NonNull Field<UUID> id,
                                                      String searchNameTemplate) {
        if (!StringUtils.hasText(searchNameTemplate)) {
            return inline(false);
        }

        val template = QueryUtils.getPatternToLikeCondition(searchNameTemplate);

        return when(buildActiveNameSearchCondition(template), false)
                .otherwise(field(buildHistoryExistsCondition(id, template)));
    }
}
