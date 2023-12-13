package com.icicall.lukoil.superproject.db.transshipmentacttypes;

import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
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
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPE_SHIPMENT_CONDITIONS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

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

        if (searchCriteria.getActionType() != null) {
            condition = condition.and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(searchCriteria.getActionType().name()));
        }

        if (searchCriteria.getOutside() != null) {
            condition = condition.and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.eq(searchCriteria.getOutside()));
        }

        if (searchCriteria.getShipmentCondition() != null) {
            condition = condition.and(exists(selectOne()
                    .from(TRANSSHIPMENT_ACT_TYPE_SHIPMENT_CONDITIONS)
                    .where(TRANSSHIPMENT_ACT_TYPE_SHIPMENT_CONDITIONS.TRANSSHIPMENT_ACT_TYPE_ID
                            .eq(TRANSSHIPMENT_ACT_TYPES.ID))
                    .and(TRANSSHIPMENT_ACT_TYPE_SHIPMENT_CONDITIONS.SHIPMENT_CONDITION_ID
                            .eq(searchCriteria.getShipmentCondition().getId()))));
        }

        return condition;
    }

    @Override
    public Optional<TransshipmentActType> find(@NonNull TransshipmentActTypeSearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectFrom(TRANSSHIPMENT_ACT_TYPES)
                .where(buildCondition(searchCriteria));

        val result = jooq.fetch(query, TransshipmentActType.class);

        if (result.size() == 1) {
            return Optional.of(result.get(0));
        }
        return Optional.empty();
    }
}
