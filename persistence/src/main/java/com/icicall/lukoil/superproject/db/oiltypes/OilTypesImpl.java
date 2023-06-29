package com.icicall.lukoil.superproject.db.oiltypes;

import com.icicall.lukoil.superproject.application.oiltypes.OilTypes;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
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

import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OilTypesImpl implements OilTypes {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<OilType> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(OIL_TYPES)
                .where(OIL_TYPES.CODE.eq(code));

        return jooq.fetchOptional(query, OilType.class);
    }

    @Override
    public OilType add(OilType oilType) {
        return entityManager.merge(oilType);
    }

    @Override
    public Collection<OilType> getAll(@NonNull OilTypeSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(OIL_TYPES)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, OilType.class);
    }

    @Override
    public OilType get(UUID id) {
        return entityManager.find(OilType.class, id);
    }

    private Condition buildCondition(OilTypeSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());

            condition = condition.and(OIL_TYPES.NAME.likeIgnoreCase(template));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(OIL_TYPES.CODE.eq(searchCriteria.getCode()));
        }

        return condition;
    }
}
