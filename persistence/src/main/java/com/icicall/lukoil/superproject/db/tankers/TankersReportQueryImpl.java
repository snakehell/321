package com.icicall.lukoil.superproject.db.tankers;

import com.icicall.lukoil.superproject.application.tankers.TankersReportQuery;
import com.icicall.lukoil.superproject.common.tankers.TankerReportDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.sql.Timestamp;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TANKER_TYPES;
import static com.icicall.lukoil.superproject.db.tables.TankerNames.TANKER_NAMES;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.FOUND_BY_HISTORY_NAME;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.TankerNameSearchStrategy.LIKE;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.existsTankerName;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getFoundByHistoryNameField;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_RU;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankersReportQueryImpl implements TankersReportQuery {
    Jooq jooq;

    @Override
    public List<TankerReportDto> perform(@NonNull TankerSearchCriteria searchCriteria) {
        val foundByHistoryName = getFoundByHistoryNameField(
                TANKER_NAMES.ENGLISH_NAME, TANKER_NAMES.NAME, searchCriteria.getName());

        val query = jooq.create()
                .select(
                        TANKERS.ID,
                        TANKERS.LAST_CHANGE_TIMESTAMP,
                        TANKERS.IMO,
                        TANKERS.MMSI,
                        TANKER_NAMES.ENGLISH_NAME.as(TANKER_NAME_ENGLISH),
                        TANKER_NAMES.NAME.as(TANKER_NAME_RU),
                        TANKER_TYPES.TYPE_NAME,
                        TANKERS.DWT,
                        TANKERS.REGISTERED_OWNER,
                        TANKERS.DELETED,
                        foundByHistoryName.as(FOUND_BY_HISTORY_NAME))
                .from(TANKERS)
                .join(TANKER_NAMES)
                    .on(TANKER_NAMES.TANKER_ID.eq(TANKERS.ID).and(TANKER_NAMES.TILL_DATE.isNull()))
                .leftJoin(TANKER_TYPES)
                    .on(TANKER_TYPES.ID.eq(TANKERS.TANKER_TYPE_ID))
                .where(buildCondition(searchCriteria))
                .orderBy(FOUND_BY_HISTORY_NAME, TANKER_NAME_ENGLISH);

        return query.fetch(record -> TankerReportDto.builder()
                .id(record.get(TANKERS.ID))
                .lastChangeTimestamp(Timestamp.valueOf(record.get(TANKERS.LAST_CHANGE_TIMESTAMP)).toInstant())
                .imo(record.get(TANKERS.IMO))
                .mmsi(record.get(TANKERS.MMSI))
                .englishName(record.get(TANKER_NAME_ENGLISH))
                .name(record.get(TANKER_NAME_RU))
                .type(record.get(TANKER_TYPES.TYPE_NAME))
                .dwt(record.get(TANKERS.DWT))
                .owner(record.get(TANKERS.REGISTERED_OWNER))
                .deleted(record.get(TANKERS.DELETED))
                .foundByHistoryName(record.get(FOUND_BY_HISTORY_NAME))
                .build());
    }

    private Condition buildCondition(TankerSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getName())) {
            Condition searchTankerNameCondition = searchCriteria.isSearchByActiveName()
                    ? LIKE.getNameSearchingCondition(searchCriteria.getName())
                    : existsTankerName(TANKERS.ID, searchCriteria, LIKE);

            condition = condition.and(searchTankerNameCondition);
        }

        if (StringUtils.hasText(searchCriteria.getImo())) {
            val imoTemplate = QueryUtils.getPatternToLikeCondition(searchCriteria.getImo().trim());

            condition = condition.and(TANKERS.IMO.cast(String.class).like(imoTemplate));
        }

        if (StringUtils.hasText(searchCriteria.getMmsi())) {
            val mmsiTemplate = QueryUtils.getPatternToLikeCondition(searchCriteria.getMmsi().trim());

            condition = condition.and(TANKERS.MMSI.cast(String.class).like(mmsiTemplate));
        }

        return condition;
    }
}
