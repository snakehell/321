package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.AlreadyReceivedTransshipmentActsFindQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AlreadyReceivedTransshipmentActsFindQueryImpl implements AlreadyReceivedTransshipmentActsFindQuery {
    Jooq jooq;

    @Override
    public boolean perform(TransshipmentActSearchCriteria searchCriteria) {
        val query = selectOne()
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .where(TRANSSHIPMENT_ACTS.ID.notEqual(searchCriteria.getExcludedTransshipmentActId())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(searchCriteria.getActionType().name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(Boolean.FALSE))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.in(searchCriteria.getPreviousActIds())));

        return jooq.create().fetchExists(query);
    }
}
