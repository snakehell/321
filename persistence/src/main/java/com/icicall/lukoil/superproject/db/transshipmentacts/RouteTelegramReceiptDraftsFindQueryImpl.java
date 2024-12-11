package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.RouteTelegramReceiptDraftsFindQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.countDistinct;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramReceiptDraftsFindQueryImpl implements RouteTelegramReceiptDraftsFindQuery {
    Jooq jooq;

    @Override
    public List<UUID> perform(@NonNull CargoType cargoType,
                              @NonNull YearMonth month,
                              @NonNull Collection<UUID> excludeActs) {
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();
        Field<Integer> positionsCount = field("positionsCount", Integer.class);
        Field<Integer> conditionPositionsCount = field("conditionPositionsCount", Integer.class);

        val positionsInfo = select(
                    count(TRANSSHIPMENT_ACT_POSITIONS.ID).as(positionsCount),
                    countDistinct(TRANSSHIPMENT_ACT_POSITIONS.ID).filterWhere(
                            TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.isNotNull()
                                    .and(TRANSSHIPMENT_ACT_POSITIONS.VALUE.isNotNull())
                                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                                    .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.isNull())
                                    .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                                    .and(TRANSSHIPMENT_ACT_POSITIONS.CONTAINER_NUMBER.isNull())
                                    .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull())
                                    .and(TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION.isNull()))
                            .as(conditionPositionsCount))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID));

        return jooq.create()
                .select(TRANSSHIPMENT_ACTS.ID)
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS).on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .crossApply(positionsInfo)
                .where(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(cargoType.name())
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.PIPE))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                        .and(TRANSSHIPMENT_ACTS.DATE.between(startDate, endDate))
                        .and(TRANSSHIPMENT_ACTS.ID.notIn(excludeActs))
                        .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.DRAFT.name()))
                        .and(positionsInfo.field(positionsCount).eq(1))
                        .and(positionsInfo.field(conditionPositionsCount).eq(1)))
                .fetch(TRANSSHIPMENT_ACTS.ID);
    }
}
