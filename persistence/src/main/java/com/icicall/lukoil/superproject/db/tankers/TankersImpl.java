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
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TANKER_SUB_SUB_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.TANKER_TYPES;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.TankerNameSearchStrategy.EQUALS;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.TankerNameSearchStrategy.LIKE;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.existsTankerName;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;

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
            condition = condition.and(existsTankerName(TANKERS.ID, searchCriteria, EQUALS));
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
        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(TANKERS.ID.in(searchCriteria.getIds()));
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
            condition = condition.and(existsTankerName(TANKERS.ID, searchCriteria, LIKE));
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

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(TANKERS.ID.in(searchCriteria.getIds()));
        }

        return condition;
    }
}
