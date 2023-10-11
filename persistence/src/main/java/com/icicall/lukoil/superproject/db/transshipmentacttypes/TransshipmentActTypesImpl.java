package com.icicall.lukoil.superproject.db.transshipmentacttypes;

import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.common.web.transshipmentacttypes.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActTypesImpl implements TransshipmentActTypes {
    Jooq jooq;

    @Override
    public Collection<TransshipmentActType> getAll(@NonNull TransshipmentActTypeSearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectFrom(TRANSSHIPMENT_ACT_TYPES)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, TransshipmentActType.class);
    }

    private Condition buildCondition(TransshipmentActTypeSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(TRANSSHIPMENT_ACT_TYPES.ID.in(searchCriteria.getIds()));
        }

        return condition;
    }

    @Override
    public Optional<TransshipmentActType> findByName(@NonNull String actName) {
        val query = jooq.create()
                .selectFrom(TRANSSHIPMENT_ACT_TYPES)
                .where(TRANSSHIPMENT_ACT_TYPES.NAME.eq(actName));

        return jooq.fetchOptional(query, TransshipmentActType.class);
    }
}
