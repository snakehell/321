package com.icicall.lukoil.superproject.db.uoms;

import com.icicall.lukoil.superproject.application.uoms.Uoms;
import com.icicall.lukoil.superproject.common.web.uoms.UomSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UomsImpl implements Uoms {
    Jooq jooq;

    @Override
    public Optional<Uom> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(UOMS)
                .where(UOMS.CODE.eq(code));

        return jooq.fetchOptional(query, Uom.class);
    }

    @Override
    public Collection<Uom> getAll(@NonNull UomSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(UOMS)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, Uom.class);
    }

    private Condition buildCondition(UomSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());

            condition = condition.and(UOMS.NAME.likeIgnoreCase(template));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(UOMS.CODE.eq(searchCriteria.getCode()));
        }

        return condition;
    }
}
