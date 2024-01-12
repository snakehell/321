package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.InventoriesReportQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryReportDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.ApprovalStatusConverter;
import com.icicall.lukoil.superproject.db.converters.TransferStatusConverter;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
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
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static org.jooq.impl.DSL.boolAnd;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.values;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoriesReportQueryImpl implements InventoriesReportQuery {
    private static final Field<Integer> POSITIONS_COUNT = field("positions_count", Integer.class);
    private static final Field<Boolean> DELETED = field("deleted", Boolean.class);

    Jooq jooq;

    @Override
    public List<InventoryReportDto> perform(@NonNull InventorySearchCriteria searchCriteria) {
        val positionsInfo = buildPositionsInfo();
        val currentRequestStatus = buildCurrentRequestStatus(INVENTORIES.ID.cast(String.class),
                INVENTORIES.APPROVAL_STATUS_TIMESTAMP,
                INVENTORY_INTEGRATION_REQUEST_STATUSES,
                DataFlow.INVENTORY_ACTS);
        val defaultStatusValues = values(row(TransferStatus.ACTUAL_VERSION_NOT_SENT.name()),
                row(TransferStatus.UNAVAILABLE.name()))
                .as("defaultStatuses", STATUS.getName());
        val approvalStatusConverter = new ApprovalStatusConverter();
        val transferStatusConverter = new TransferStatusConverter();
        val deletionInfo = buildDeletionInfo(INVENTORIES.ID);

        return jooq.create()
                .select(INVENTORIES.ID,
                        INVENTORIES.APPROVAL_STATUS,
                        INVENTORIES.NUMBER,
                        INVENTORIES.DATE,
                        ROUTE_NODES.NAME,
                        positionsInfo.field(POSITIONS_COUNT),
                        deletionInfo.field(DELETED).as(DELETED),
                        coalesce(currentRequestStatus.field(STATUS), defaultStatusValues.field(STATUS)).as(STATUS))
                .from(INVENTORIES)
                .join(ROUTE_NODES).on(INVENTORIES.TRANSSHIPMENT_POINT_ID.eq(ROUTE_NODES.ID))
                .outerApply(positionsInfo)
                .join(defaultStatusValues).on(
                        (defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                                .and(INVENTORIES.APPROVAL_STATUS.eq(ApprovalStatus.DRAFT.name())))
                                .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                        .and(INVENTORIES.APPROVAL_STATUS.notEqual(ApprovalStatus.DRAFT.name()))))
                .outerApply(currentRequestStatus)
                .crossApply(deletionInfo)
                .where(buildCondition(searchCriteria,
                        defaultStatusValues.field(STATUS),
                        currentRequestStatus.field(STATUS),
                        deletionInfo.field(DELETED)))
                .fetch(r -> InventoryReportDto.builder()
                        .id(r.get(INVENTORIES.ID))
                        .approvalStatus(r.get(INVENTORIES.APPROVAL_STATUS, approvalStatusConverter))
                        .transferStatus(r.get(STATUS, transferStatusConverter))
                        .number(r.get(INVENTORIES.NUMBER))
                        .date(r.get(INVENTORIES.DATE))
                        .transshipmentPointName(r.get(ROUTE_NODES.NAME))
                        .numberOfPositions(r.get(positionsInfo.field(POSITIONS_COUNT)))
                        .deleted(r.get(DELETED))
                        .build());
    }

    private Select<? extends Record> buildPositionsInfo() {
        return select(count(INVENTORY_POSITIONS.ID).as(POSITIONS_COUNT))
                .from(INVENTORY_POSITIONS)
                .where(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                    .and(INVENTORY_POSITIONS.DELETED.isFalse());
    }

    private static Select<? extends Record> buildDeletionInfo(@NotNull Field<UUID> inventoryId) {
        return select(boolAnd(INVENTORY_POSITIONS.DELETED).as(DELETED))
                .from(INVENTORY_POSITIONS)
                .where(INVENTORY_POSITIONS.INVENTORY_ID.eq(inventoryId));
    }

    private Condition buildCondition(@NonNull InventorySearchCriteria searchCriteria,
                                     Field<String> defaultStatus,
                                     Field<String> currentRequestStatus,
                                     Field<Boolean> deleted) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNumberTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getNumberTemplate().strip());
            condition = condition.and(INVENTORIES.NUMBER.likeIgnoreCase(pattern));
        }

        if (searchCriteria.getSinceDate() != null) {
            condition = condition.and(INVENTORIES.DATE.ge(searchCriteria.getSinceDate()));
        }

        if (searchCriteria.getTillDate() != null) {
            condition = condition.and(INVENTORIES.DATE.le(searchCriteria.getTillDate()));
        }

        if (searchCriteria.getTransshipmentPoint() != null) {
            condition = condition.and(
                    INVENTORIES.TRANSSHIPMENT_POINT_ID.eq(searchCriteria.getTransshipmentPoint().getId()));
        }

        if (searchCriteria.getMtrNode() != null || searchCriteria.getSalesContract() != null) {
            condition = condition.and(buildPositionCondition(searchCriteria));
        }

        List<TransferStatus> transferStatusesCriteria = searchCriteria.getTransferStatuses();
        if (!CollectionUtils.isEmpty(transferStatusesCriteria)) {
            List<String> transferStatuses = transferStatusesCriteria.stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(coalesce(currentRequestStatus, defaultStatus).in(transferStatuses));
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(deleted.eq(false));
        }

        return condition;
    }

    private Condition buildPositionCondition(@NonNull InventorySearchCriteria searchCriteria) {
        Condition condition = INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID);

        if (searchCriteria.getMtrNode() != null) {
            condition = condition.and(INVENTORY_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMtrNode().getId()));
        }

        if (searchCriteria.getSalesContract() != null) {
            condition = condition.and(
                    INVENTORY_POSITIONS.SALES_CONTRACT_ID.eq(searchCriteria.getSalesContract().getId()));
        }

        return exists(selectOne()
                .from(INVENTORY_POSITIONS)
                .where(condition));
    }
}
