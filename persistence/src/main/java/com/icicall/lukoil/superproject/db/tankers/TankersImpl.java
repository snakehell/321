package com.icicall.lukoil.superproject.db.tankers;

import com.icicall.lukoil.superproject.application.tankers.Tankers;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TANKER_SUB_SUB_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.TANKER_TYPES;
import static com.icicall.lukoil.superproject.db.tables.TankerNames.TANKER_NAMES;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.localDate;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankersImpl implements Tankers {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    @Transactional
    public Tanker add(Tanker tanker) {
        return entityManager.merge(tanker);
    }

    @Override
    public Tanker get(Integer id) {
        return entityManager.find(Tanker.class, id);
    }

    @Override
    public Optional<Tanker> find(@NonNull TankerSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getName())) {
            condition = condition.andExists(selectOne()
                    .from(TANKER_NAMES)
                    .where(TANKER_NAMES.TANKER_ID.eq(TANKERS.ID)
                            .and(buildTankerNamesCondition(searchCriteria, TankerNameSearchStrategy.EQUALS))));
        }
        if (StringUtils.hasText(searchCriteria.getSubSubType())) {
            condition = condition.and(TANKER_SUB_SUB_TYPES.SUB_SUB_TYPE_NAME
                    .equalIgnoreCase(searchCriteria.getSubSubType().trim()));
        }
        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(TANKERS.DELETED.eq(false));
        }
        if (StringUtils.hasText(searchCriteria.getImo())) {
            condition = condition.and(TANKERS.IMO.cast(String.class).eq(searchCriteria.getImo().strip()));
        }
        if (searchCriteria.getId() != null) {
            condition = condition.and(TANKERS.ID.eq(searchCriteria.getId()));
        }

        val tankerId = field("tanker_id", Integer.class);
        val numberOfFound = field("number_of_found", Integer.class);
        val filteredTankersByCondition = select(TANKERS.ID.as(tankerId),
                    count().over().as(numberOfFound))
                .from(TANKERS)
                .leftJoin(TANKER_SUB_SUB_TYPES).on(TANKERS.TANKER_SUB_SUB_TYPE_ID.eq(TANKER_SUB_SUB_TYPES.ID))
                .where(condition);

        val query = jooq.create()
                .select(TANKERS.asterisk())
                .from(TANKERS)
                .join(filteredTankersByCondition).on(filteredTankersByCondition.field(tankerId).eq(TANKERS.ID))
                .where(filteredTankersByCondition.field(numberOfFound).eq(1));

        return jooq.fetchOptional(query, Tanker.class);
    }

    @Override
    public Collection<Tanker> getAll(@NonNull TankerSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(TANKERS)
                .leftJoin(TANKER_TYPES)
                    .on(TANKERS.TANKER_TYPE_ID.eq(TANKER_TYPES.ID))
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, Tanker.class);
    }

    private Condition buildCondition(TankerSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getName())) {
            condition = condition.andExists(selectOne()
                    .from(TANKER_NAMES)
                    .where(TANKER_NAMES.TANKER_ID.eq(TANKERS.ID)
                            .and(buildTankerNamesCondition(searchCriteria, TankerNameSearchStrategy.LIKE))));
        }

        if (StringUtils.hasText(searchCriteria.getImo())) {
            val imoTemplate = QueryUtils.getPatternToLikeCondition(searchCriteria.getImo().trim());

            condition = condition.and(TANKERS.IMO.cast(String.class).like(imoTemplate));
        }

        if (StringUtils.hasText(searchCriteria.getMmsi())) {
            val mmsiTemplate = QueryUtils.getPatternToLikeCondition(searchCriteria.getMmsi().trim());

            condition = condition.and(TANKERS.MMSI.cast(String.class).like(mmsiTemplate));
        }

        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(TANKERS.DELETED.eq(false));
        }

        if (searchCriteria.getDraft() != null) {
            condition = condition.and(TANKERS.DRAFT.eq(searchCriteria.getDraft()));
        }

        if (searchCriteria.getTypeCargoType() != null) {
            condition = condition.and(TANKER_TYPES.CARGO_TYPE.eq(searchCriteria.getTypeCargoType().name()));
        }
        return condition;
    }

    private Condition buildTankerNamesCondition(TankerSearchCriteria searchCriteria,
                                                TankerNameSearchStrategy tankerNameSearchStrategy) {
        Condition condition = noCondition();

        if (searchCriteria.isSearchByActiveName()) {
            condition = condition.and(TANKER_NAMES.TILL_DATE.isNull());
        }

        LocalDate tankerNameSearchDate = searchCriteria.getTankerNameSearchDate();
        if (tankerNameSearchDate != null) {
            Field<LocalDate> convertedTankerNameSearchDate = localDate(tankerNameSearchDate);
            condition = condition.and(convertedTankerNameSearchDate.ge(TANKER_NAMES.SINCE_DATE)
                            .and(convertedTankerNameSearchDate.le(TANKER_NAMES.TILL_DATE)
                                    .or(TANKER_NAMES.TILL_DATE.isNull())));
        }

        return condition.and(tankerNameSearchStrategy.getNameSearchingCondition(searchCriteria.getName().trim()));
    }

    private enum TankerNameSearchStrategy {
        LIKE {
            @Override
            Condition getNameSearchingCondition(String searchingName) {
                val nameTemplate = QueryUtils.getPatternToLikeCondition(searchingName);

                return TANKER_NAMES.ENGLISH_NAME.likeIgnoreCase(nameTemplate)
                        .or(TANKER_NAMES.NAME.likeIgnoreCase(nameTemplate));
            }
        },
        EQUALS {
            @Override
            Condition getNameSearchingCondition(String searchingName) {
                return TANKER_NAMES.ENGLISH_NAME.equalIgnoreCase(searchingName)
                        .or(TANKER_NAMES.NAME.equalIgnoreCase(searchingName));
            }
        };

        abstract Condition getNameSearchingCondition(String searchingName);
    }
}
