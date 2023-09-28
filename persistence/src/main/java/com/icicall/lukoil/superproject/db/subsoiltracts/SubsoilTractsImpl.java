package com.icicall.lukoil.superproject.db.subsoiltracts;

import com.icicall.lukoil.superproject.application.subsoiltracts.SubsoilTracts;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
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
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tables.SubsoilTracts.SUBSOIL_TRACTS;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilTractsImpl implements SubsoilTracts {

    Jooq jooq;
    EntityManager em;

    @Override
    public Optional<SubsoilTract> findByCode(Integer code) {
        val query = jooq.create()
                .selectFrom(SUBSOIL_TRACTS)
                .where(SUBSOIL_TRACTS.CODE.eq(code));

        return jooq.fetchOptional(query, SubsoilTract.class);
    }

    @Override
    public SubsoilTract add(SubsoilTract subsoilTract) {
        return em.merge(subsoilTract);
    }

    @Override
    public SubsoilTract get(UUID id) {
        return em.find(SubsoilTract.class, id);
    }

    @Override
    public Collection<SubsoilTract> getAll(@NonNull SubsoilTractSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(SUBSOIL_TRACTS)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, SubsoilTract.class);
    }

    private Condition buildCondition(SubsoilTractSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());

            condition = condition.and(SUBSOIL_TRACTS.NAME.likeIgnoreCase(template));
        }

        return condition;
    }
}
