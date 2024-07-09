package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.InventorySurplusBalanceQuery;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static com.icicall.lukoil.superproject.db.views.RouteNodesViews.getRouteNodesAvailableInTransportHub;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventorySurplusBalanceQueryImpl implements InventorySurplusBalanceQuery {

    private static final Field<UUID> ROUTE_NODE_ID = field("route_node_id", UUID.class);
    private static final Field<UUID> INVENTORY_ID = field("inventory_id", UUID.class);

    Jooq jooq;

    @Override
    public Collection<InventorySurplusBalanceDto> perform(
            @NonNull InventorySurplusBalanceSearchCriteria searchCriteria) {

        val availableRouteNodes = getRouteNodesAvailableInTransportHub(
                searchCriteria.getTransshipmentPointId(), searchCriteria.getCargoType());

        val distributedVolume = getDistributedVolume();

        val availableVolume = INVENTORY_POSITIONS.QUANTITY.minus(
                coalesce(distributedVolume.field(VALUE), BigDecimal.ZERO));

        return  jooq.create()
                .withRecursive(availableRouteNodes)
                .select(INVENTORY_POSITIONS.ID.as(ID),
                        INVENTORIES.ID.as(INVENTORY_ID),
                        availableVolume.as(VALUE))
                .from(INVENTORY_POSITIONS)
                .join(INVENTORIES)
                    .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                .join(availableRouteNodes)
                    .on(INVENTORIES.TRANSSHIPMENT_POINT_ID.eq(availableRouteNodes.field(ROUTE_NODE_ID)))
                .outerApply(distributedVolume)
                .where(buildCondition(searchCriteria, availableVolume))
                .fetch(this::convert);
    }

    private Select<? extends Record> getDistributedVolume() {
        return select(sum(TRANSSHIPMENT_ACT_POSITIONS.VALUE).as(VALUE))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(Boolean.FALSE));
    }

    private Condition buildCondition(@NonNull InventorySurplusBalanceSearchCriteria searchCriteria,
                                     @NonNull Field<BigDecimal> availableVolume) {
        Condition condition = availableVolume.gt(BigDecimal.ZERO)
                .and(INVENTORY_POSITIONS.SHORTAGE_INDICATOR.isFalse())
                .and(INVENTORY_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMtrId()));

        if (searchCriteria.getDateSince() != null) {
            condition = condition.and(INVENTORIES.DATE.ge(searchCriteria.getDateSince()));
        }

        if (searchCriteria.getDateTill() != null) {
            condition = condition.and(INVENTORIES.DATE.le(searchCriteria.getDateTill()));
        }

        if (searchCriteria.getProducerId() != null) {
            condition = condition.and(INVENTORY_POSITIONS.REFINERY_ID.eq(searchCriteria.getProducerId()));
        }

        return condition;
    }

    private InventorySurplusBalanceDto convert(Record r) {
        var surplusData = InventoryPositionDataDto.builder()
                .inventoryPositionId(r.get(ID))
                .inventoryId(r.get(INVENTORY_ID))
                .build();

        return new InventorySurplusBalanceDto(surplusData, r.get(VALUE));
    }
}
