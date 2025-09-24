package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsByExternalCodeFindQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActCreator;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_CODES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsByExternalCodeFindQueryImpl implements TransshipmentActsByExternalCodeFindQuery {

    Jooq jooq;

    @Override
    public Collection<TransshipmentAct> perform(@NonNull String externalCode,
                                                @NonNull String codeType,
                                                ActionType actionType,
                                                TransshipmentActCreator creator) {
        val query = jooq.create()
                .select(TRANSSHIPMENT_ACTS.asterisk())
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(actionType.name())
                        .and(TRANSSHIPMENT_ACTS.CREATOR.eq(creator.name()))
                        .and(buildCondition(externalCode, codeType)));
        return jooq.fetch(query, TransshipmentAct.class);
    }

    private Condition buildCondition(@NonNull String externalCode,
                                     @NonNull String codeType) {
        return exists(select()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITION_CODES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITION_CODES.POSITION_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED)
                        .and(TRANSSHIPMENT_ACT_POSITION_CODES.TYPE.eq(codeType))
                        .and(TRANSSHIPMENT_ACT_POSITION_CODES.VALUE.eq(externalCode))));
    }
}
