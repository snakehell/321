package com.icicall.lukoil.superproject.db.tankers;

import com.icicall.lukoil.superproject.application.tankers.Tankers;
import com.icicall.lukoil.superproject.common.tankers.SearchCriteria;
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

import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static org.jooq.impl.DSL.noCondition;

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
    public Collection<Tanker> getAll(@NonNull SearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(TANKERS)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, Tanker.class);
    }

    private Condition buildCondition(SearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate());

            condition = condition.and(TANKERS.NAME.likeIgnoreCase(template))
                    .or(TANKERS.NAME_RU.likeIgnoreCase(template))
                    .or(TANKERS.IMO.cast(String.class).like(template));
        }
        return condition;
    }
}
