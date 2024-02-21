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
import org.jooq.Record;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.sql.Timestamp;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TANKER_TYPES;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankersReportQueryImpl implements TankersReportQuery {

    Jooq jooq;

    @Override
    public List<TankerReportDto> perform(@NonNull TankerSearchCriteria searchCriteria) {
        return jooq.create()
                .select(TANKERS.ID,
                        TANKERS.LAST_CHANGE_TIMESTAMP,
                        TANKERS.IMO,
                        TANKERS.MMSI,
                        TANKERS.NAME,
                        TANKERS.NAME_RU,
                        TANKER_TYPES.TYPE_NAME,
                        TANKERS.DWT,
                        TANKERS.REGISTERED_OWNER,
                        TANKERS.DELETED)
                .from(TANKERS)
                .leftJoin(TANKER_TYPES)
                    .on(TANKER_TYPES.ID.eq(TANKERS.TANKER_TYPE_ID))
                .where(buildCondition(searchCriteria))
                .fetch(this::convert);
    }

    private TankerReportDto convert(Record record) {
        return TankerReportDto.builder()
                .id(record.get(TANKERS.ID))
                .lastChangeTimestamp(Timestamp.valueOf(record.get(TANKERS.LAST_CHANGE_TIMESTAMP)).toInstant())
                .imo(record.get(TANKERS.IMO))
                .mmsi(record.get(TANKERS.MMSI))
                .englishName(record.get(TANKERS.NAME))
                .name(record.get(TANKERS.NAME_RU))
                .type(record.get(TANKER_TYPES.TYPE_NAME))
                .dwt(record.get(TANKERS.DWT))
                .owner(record.get(TANKERS.REGISTERED_OWNER))
                .deleted(record.get(TANKERS.DELETED))
                .build();
    }

    private Condition buildCondition(TankerSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getName())) {
            val nameTemplate = QueryUtils.getPatternToLikeCondition(searchCriteria.getName().trim());

            condition = condition.and(TANKERS.NAME.likeIgnoreCase(nameTemplate))
                    .or(TANKERS.NAME_RU.likeIgnoreCase(nameTemplate));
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
