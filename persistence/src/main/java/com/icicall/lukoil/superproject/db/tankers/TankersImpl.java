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
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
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
            condition = condition.and(TANKERS.NAME.equalIgnoreCase(searchCriteria.getName().trim())
                    .or(TANKERS.NAME_RU.equalIgnoreCase(searchCriteria.getName().trim())));
        }
        if (StringUtils.hasText(searchCriteria.getSubSubType())) {
            condition = condition.and(TANKERS.SUB_SUB_TYPE.equalIgnoreCase(searchCriteria.getSubSubType().trim()));
        }
        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(TANKERS.DELETED.eq(false));
        }
        if (searchCriteria.getImo() != null) {
            condition = condition.and(TANKERS.IMO.eq(searchCriteria.getImo()));
        }
        if (searchCriteria.getId() != null) {
            condition = condition.and(TANKERS.ID.eq(searchCriteria.getId()));
        }

        val tankerId = field("tanker_id", Integer.class);
        val numberOfFound = field("number_of_found", Integer.class);
        val filteredTankersByCondition = select(TANKERS.ID.as(tankerId),
                    count().over().as(numberOfFound))
                .from(TANKERS)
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
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, Tanker.class);
    }

    private Condition buildCondition(TankerSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate());

            condition = condition.and(TANKERS.NAME.likeIgnoreCase(template))
                    .or(TANKERS.NAME_RU.likeIgnoreCase(template))
                    .or(TANKERS.IMO.cast(String.class).like(template));
        }

        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(TANKERS.DELETED.eq(false));
        }

        if (searchCriteria.getDraft() != null) {
            condition = condition.and(TANKERS.DRAFT.eq(searchCriteria.getDraft()));
        }
        return condition;
    }
}
