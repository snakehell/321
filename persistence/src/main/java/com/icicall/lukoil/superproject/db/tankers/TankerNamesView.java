package com.icicall.lukoil.superproject.db.tankers;

import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.db.tables.Tankerloads;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.NonNull;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tables.TankerNames.TANKER_NAMES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_RU;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.localDate;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.when;

public class TankerNamesView {
    public static final Field<Boolean> FOUND_BY_HISTORY_NAME = field("found_by_history_name", Boolean.class);
    public static final Field<UUID> TANKER_NAME_ID = field("tanker_name_id", UUID.class);

    public static Select<? extends Record> getTankerNameByDate(Field<Integer> tankerId, Field<LocalDate> date) {
        return select(TANKER_NAMES.ID.as(TANKER_NAME_ID),
                TANKER_NAMES.ENGLISH_NAME.as(TANKER_NAME_ENGLISH),
                TANKER_NAMES.NAME.as(TANKER_NAME_RU))
                .from(TANKER_NAMES)
                .where(TANKER_NAMES.TANKER_ID.eq(tankerId)).and(buildTankerNamesDateCondition(date));
    }

    public static Field<LocalDate> getTankerloadDateForTankerName(@NonNull Tankerloads tankerloads) {
        return when(tankerloads.TRANSFERRING,
                QueryUtils.getLastDayOfMonthForYearMonth(tankerloads.PLAN_BATCH_TILL))
                .otherwise(tankerloads.SHIPPING_DATE_TILL);
    }

    @SuppressWarnings("all")
    public static Condition existsTankerName(Field<Integer> tankerId,
                                             TankerSearchCriteria searchCriteria,
                                             TankerNameSearchStrategy searchStrategy) {
        return exists(selectOne()
                .from(TANKER_NAMES)
                .where(TANKER_NAMES.TANKER_ID.eq(tankerId)
                        .and(buildTankerNamesCondition(searchCriteria, searchStrategy))));
    }

    public static Field<Boolean> getFoundByHistoryNameField(Field<String> tankerEnglishName,
                                                            Field<String> tankerName,
                                                            String searchTankerName) {
        if (!StringUtils.hasText(searchTankerName)) {
            return inline(false);
        }

        val nameTemplate = QueryUtils.getPatternToLikeCondition(searchTankerName.trim());

        return when(tankerEnglishName.likeIgnoreCase(nameTemplate)
                .or(tankerName.likeIgnoreCase(nameTemplate)), false)
                .otherwise(true);
    }

    private static Condition buildTankerNamesCondition(TankerSearchCriteria searchCriteria,
                                                       TankerNameSearchStrategy tankerNameSearchStrategy) {
        Condition condition = noCondition();

        if (searchCriteria.isSearchByActiveName()) {
            condition = condition.and(TANKER_NAMES.TILL_DATE.isNull());
        }

        LocalDate tankerNameSearchDate = searchCriteria.getTankerNameSearchDate();
        if (tankerNameSearchDate != null) {
            condition = condition.and(buildTankerNamesDateCondition(localDate(tankerNameSearchDate)));
        }

        if (StringUtils.hasText(searchCriteria.getName())) {
            condition = condition.and(
                    tankerNameSearchStrategy.getNameSearchingCondition(searchCriteria.getName().trim()));
        }

        return condition;
    }

    protected static Condition buildTankerNamesDateCondition(Field<LocalDate> date) {
        return date.ge(TANKER_NAMES.SINCE_DATE)
                .and(date.le(TANKER_NAMES.TILL_DATE)
                        .or(TANKER_NAMES.TILL_DATE.isNull()));
    }

    protected enum TankerNameSearchStrategy {
        LIKE {
            @Override
            protected Condition getNameSearchingCondition(String searchingName) {
                val nameTemplate = QueryUtils.getPatternToLikeCondition(searchingName);

                return TANKER_NAMES.ENGLISH_NAME.likeIgnoreCase(nameTemplate)
                        .or(TANKER_NAMES.NAME.likeIgnoreCase(nameTemplate));
            }
        },
        EQUALS {
            @Override
            protected Condition getNameSearchingCondition(String searchingName) {
                return TANKER_NAMES.ENGLISH_NAME.equalIgnoreCase(searchingName)
                        .or(TANKER_NAMES.NAME.equalIgnoreCase(searchingName));
            }
        };

        protected abstract Condition getNameSearchingCondition(String searchingName);
    }
}
