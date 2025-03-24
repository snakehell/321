package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.DraftTransshipmentActsFindQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActContent;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Condition;
import org.jooq.Record;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DraftTransshipmentActsFindQueryImpl implements DraftTransshipmentActsFindQuery {

    Jooq jooq;

    @Override
    public Collection<TransshipmentActContent> perform(@NonNull Collection<UUID> ids) {
        return jooq.create()
                .select(TRANSSHIPMENT_ACTS.NUMBER, TRANSSHIPMENT_ACTS.DATE)
                .from(TRANSSHIPMENT_ACTS)
                .where(buildCondition(ids))
                .fetch(this::convert);
    }

    private Condition buildCondition(@NonNull Collection<UUID> ids) {
        return TRANSSHIPMENT_ACTS.ID.in(ids)
                .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.DRAFT.name()))
                .and(exists(selectOne()
                        .from(TRANSSHIPMENT_ACT_POSITIONS)
                        .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                                .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED))));
    }

    private TransshipmentActContent convert(Record r) {
        return new TransshipmentActContent() {
            @Override
            public String getNumber() {
                return r.get(TRANSSHIPMENT_ACTS.NUMBER);
            }

            @Override
            public LocalDate getDate() {
                return r.get(TRANSSHIPMENT_ACTS.DATE);
            }
        };
    }
}
