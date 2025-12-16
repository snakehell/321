package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.DocumentInfoImpl;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActNextStageAmount;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.EntityCodeTypeConverter;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActTypes;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPositionCode;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.SelectConditionStep;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.integration.requests.DataFlow.ACTS;
import static com.icicall.lukoil.superproject.common.web.requests.RequestStatus.POSTED;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHORTAGE_ALLOCATIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORT_HUBS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORT_HUB_UNITS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS_AUD;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_CODES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.tables.InventoryPositions.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.NextTransshipmentActsInfoView.buildNextActsInfo;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.POSITION_ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectFrom;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsImpl implements TransshipmentActs {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public TransshipmentAct get(UUID id) {
        return entityManager.find(TransshipmentAct.class, id);
    }

    @Override
    @Transactional
    public TransshipmentAct add(TransshipmentAct transshipmentAct) {
        return entityManager.merge(transshipmentAct);
    }

    @Override
    @Transactional
    public TransshipmentActPosition add(TransshipmentActPosition transshipmentActPosition) {
        return entityManager.merge(transshipmentActPosition);
    }

    @Override
    public TransshipmentActPositionCode add(TransshipmentActPositionCode transshipmentActPositionCode) {
        return entityManager.merge(transshipmentActPositionCode);
    }

    @Override
    public Collection<TransshipmentAct> getActs(@NonNull TransshipmentActSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .leftJoin(TANKERS).on(TRANSSHIPMENT_ACTS.TANKER_ID.eq(TANKERS.ID))
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, TransshipmentAct.class);
    }

    @Override
    public List<DocumentInfo> getDocumentInfo(@NonNull TransshipmentActSearchCriteria searchCriteria) {
        return jooq.create()
                .select(TRANSSHIPMENT_ACTS.ID, TRANSSHIPMENT_ACTS.NUMBER, TRANSSHIPMENT_ACTS.DATE)
                .from(TRANSSHIPMENT_ACTS)
                .where(buildCondition(searchCriteria))
                .fetch(r -> new DocumentInfoImpl(r.get(TRANSSHIPMENT_ACTS.NUMBER), r.get(TRANSSHIPMENT_ACTS.DATE)));
    }

    private Condition buildCondition(TransshipmentActSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNumber())) {
            condition = condition.and(TRANSSHIPMENT_ACTS.NUMBER.eq(searchCriteria.getNumber()));
        }

        if (searchCriteria.getOperation() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.OPERATION.eq(searchCriteria.getOperation().name()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getIds() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.ID.in(searchCriteria.getIds()));
        }

        if (searchCriteria.getActionType() != null) {
            Condition actionTypeCondition = TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(
                    searchCriteria.getActionType().name());

            if (searchCriteria.getTechnicalTransshipmentShift() != null
                    && searchCriteria.getTechnicalTransshipmentShift()) {
                condition = condition.and(actionTypeCondition
                        .or(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())
                                .and(TRANSSHIPMENT_ACTS.TECHNICAL_TRANSSHIPMENT_SHIFT.isTrue())
                                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())));
            } else {
                condition = condition.and(actionTypeCondition);
            }
        }

        if (searchCriteria.getDateSince() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getDateSince()));
        }

        if (searchCriteria.getDateTill() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.le(searchCriteria.getDateTill()));
        }

        if (searchCriteria.getActTypeId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(
                    searchCriteria.getActTypeId()));
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(
                    searchCriteria.getShipmentConditionId()));
        }

        if (searchCriteria.getExcludedTransshipmentActId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.ID.notEqual(searchCriteria.getExcludedTransshipmentActId()));
        }

        if (searchCriteria.getActDate() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.eq(searchCriteria.getActDate()));
        }

        if (searchCriteria.getDateAfter() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.gt(searchCriteria.getDateAfter()));
        }

        if (searchCriteria.getDateBefore() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.lt(searchCriteria.getDateBefore()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTransshipmentPointIds())) {
            condition = condition.and(
                    TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.in(searchCriteria.getTransshipmentPointIds()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getActionTypes())) {
            List<String> actionTypeNames = searchCriteria.getActionTypes()
                    .stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.in(actionTypeNames));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getDestinationPointIds())) {
            condition = condition.and(
                    TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID.in(searchCriteria.getDestinationPointIds()));
        }

        if (Boolean.TRUE.equals(searchCriteria.getEmptyDestinationPoint())) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID.isNull());
        }

        if (searchCriteria.getTankerId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TANKER_ID.eq(searchCriteria.getTankerId()));
        }

        if (searchCriteria.getTankerImo() != null) {
            condition = condition.and(TANKERS.IMO.eq(searchCriteria.getTankerImo()));
        }

        if (Boolean.TRUE.equals(searchCriteria.getEmptyTanker())) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TANKER_ID.isNull());
        }

        if (StringUtils.hasText(searchCriteria.getVehicleNumber())) {
            condition = condition.and(
                    TRANSSHIPMENT_ACTS.VEHICLE_NUMBER.equalIgnoreCase(searchCriteria.getVehicleNumber().strip()));
        }

        if (Boolean.TRUE.equals(searchCriteria.getEmptyVehicleNumber())) {
            condition = condition.and(TRANSSHIPMENT_ACTS.VEHICLE_NUMBER.isNull());
        }

        if (searchCriteria.getMaterialId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(searchCriteria.getMaterialId()));
        }

        if (needToAddPositionCondition(searchCriteria)) {
            condition = condition.and(buildActPositionsCondition(searchCriteria));
        }

        if (searchCriteria.getApprovalStatus() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(searchCriteria.getApprovalStatus().name()));
        }

        if (searchCriteria.getCreator() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.CREATOR.eq(searchCriteria.getCreator().name()));
        }

        if (searchCriteria.getActAmount() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.VALUE.eq(searchCriteria.getActAmount()));
        }

        return condition;
    }

    private boolean needToAddPositionCondition(TransshipmentActSearchCriteria searchCriteria) {
        return searchCriteria.isOnlyActive()
                || searchCriteria.getPlanBatchId() != null
                || searchCriteria.getTankerloadPositionId() != null
                || searchCriteria.getTankerloadId() != null
                || searchCriteria.getLoadingInstructionId() != null
                || searchCriteria.getBillOfLadingPlanNumber() != null
                || !CollectionUtils.isEmpty(searchCriteria.getShipmentIds())
                || !CollectionUtils.isEmpty(searchCriteria.getPositionIds())
                || searchCriteria.getShipmentFilter() != null
                || !CollectionUtils.isEmpty(searchCriteria.getCustomsCargoDeclarations())
                || searchCriteria.getProducerId() != null
                || !CollectionUtils.isEmpty(searchCriteria.getPreviousActIds());
    }

    private Condition buildActPositionsCondition(TransshipmentActSearchCriteria searchCriteria) {
        Condition condition = TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID);

        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse());
        }

        if (searchCriteria.getPlanBatchId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(searchCriteria.getPlanBatchId()));
        }

        if (searchCriteria.getTankerloadPositionId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID
                    .eq(searchCriteria.getTankerloadPositionId()));
        }

        if (searchCriteria.getTankerloadId() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(searchCriteria.getTankerloadId()));
        }

        if (searchCriteria.getLoadingInstructionId() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID
                    .eq(searchCriteria.getLoadingInstructionId()));
        }

        if (searchCriteria.getBillOfLadingPlanNumber() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.BILL_OF_LADING_PLAN_NUMBER
                    .eq(searchCriteria.getBillOfLadingPlanNumber()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getShipmentIds())) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.in(searchCriteria.getShipmentIds()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getPositionIds())) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.ID.in(searchCriteria.getPositionIds()));
        }

        if (searchCriteria.getShipmentFilter() != null) {
            val shipmentFilter = searchCriteria.getShipmentFilter();

            val shipmentCondition = TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull()
                    .and(SHIPMENTS.CODE.equalIgnoreCase(shipmentFilter.getShipmentCode()));

            if (Boolean.TRUE.equals(shipmentFilter.getOnlyFirstTransportLeg())) {
                shipmentCondition.and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull());
            }

            condition = condition.and(shipmentCondition);
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getCustomsCargoDeclarations())) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION.in(
                    searchCriteria.getCustomsCargoDeclarations()));
        }

        if (searchCriteria.getProducerId() != null) {
            condition = condition.and(
                    coalesce(SHIPMENTS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID, INVENTORY_POSITIONS.REFINERY_ID)
                            .eq(searchCriteria.getProducerId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getPreviousActIds())) {
            condition = condition.and(
                    TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.in(searchCriteria.getPreviousActIds()));
        }

        return exists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID))
                .leftJoin(SHIPMENTS)
                    .on(SHIPMENTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .where(condition));
    }

    @Override
    public Collection<TransshipmentActPosition> getActPositions(@NonNull Collection<String> codes,
                                                                @NonNull EntityCodeType entityCodeType) {
        if (codes.isEmpty()) {
            return Collections.emptyList();
        }

        val query = jooq.create()
                .select(TRANSSHIPMENT_ACT_POSITIONS.asterisk())
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITION_CODES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITION_CODES.POSITION_ID)
                            .and(TRANSSHIPMENT_ACT_POSITION_CODES.TYPE.eq(entityCodeType.name())))
                .where(TRANSSHIPMENT_ACT_POSITION_CODES.VALUE.in(codes));
        return jooq.fetch(query, TransshipmentActPosition.class);
    }

    @Override
    public Collection<TransshipmentActPosition> getActPositions(@NonNull Collection<UUID> positionIds) {
        val query = jooq.create()
                .selectFrom(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ID.in(positionIds));
        return jooq.fetch(query, TransshipmentActPosition.class);
    }

    @Override
    public Optional<UUID> findTransshipmentActIdBy(@NonNull String positionCode,
                                                   @NonNull EntityCodeType entityCodeType) {
        return jooq.create()
                .select(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITION_CODES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITION_CODES.POSITION_ID))
                .where(TRANSSHIPMENT_ACT_POSITION_CODES.TYPE.eq(entityCodeType.name())
                        .and(TRANSSHIPMENT_ACT_POSITION_CODES.VALUE.equalIgnoreCase(positionCode)))
                .orderBy(TRANSSHIPMENT_ACT_POSITIONS.DELETED)
                .limit(1)
                .fetchOptional(r -> r.get(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID));
    }

    @Override
    public List<TransshipmentAct> getActsByTankerloadPositionId(@NonNull UUID tankerloadPositionId) {
        val query = jooq.create()
                .selectDistinct(TRANSSHIPMENT_ACTS.asterisk())
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(Boolean.FALSE)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(tankerloadPositionId))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())))
                .orderBy(TRANSSHIPMENT_ACTS.DATE.desc(), TRANSSHIPMENT_ACTS.NUMBER.desc());
        return jooq.fetch(query, TransshipmentAct.class);
    }

    @Override
    public Optional<TransshipmentAct> find(@NonNull TransshipmentActSearchCriteria searchCriteria) {
        val numberOfFound = field("number_of_found", Integer.class);
        val filteredActsByCondition = jooq.create()
                .select(TRANSSHIPMENT_ACTS.ID.as(ID),
                        count().over().as(numberOfFound))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(buildCondition(searchCriteria));

        val query = jooq.create()
                .select(TRANSSHIPMENT_ACTS.asterisk())
                .from(TRANSSHIPMENT_ACTS)
                .join(filteredActsByCondition).on(filteredActsByCondition.field(ID).eq(TRANSSHIPMENT_ACTS.ID))
                .where(filteredActsByCondition.field(numberOfFound).eq(1));

        return jooq.fetchOptional(query, TransshipmentAct.class);
    }

    @Override
    @Transactional
    public void remove(@NonNull TransshipmentAct transshipmentAct) {
        entityManager.remove(transshipmentAct);
    }

    @Override
    public boolean hasEverBeenApproved(@NonNull UUID id) {
        var query = selectFrom(TRANSSHIPMENT_ACTS_AUD)
                .where(TRANSSHIPMENT_ACTS_AUD.ID.eq(id)
                        .and(TRANSSHIPMENT_ACTS_AUD.APPROVAL_STATUS.eq(ApprovalStatus.APPROVED.name())));
        return jooq.create().fetchExists(query);
    }

    @Override
    public boolean hasEverBeenIntegrated(@NonNull UUID id) {
        var query = select()
                .from(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES)
                .join(INTEGRATION_REQUESTS)
                    .on(INTEGRATION_REQUESTS.ID
                            .eq(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID))
                .where(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.ENTITY_ID.eq(String.valueOf(id))
                        .and(INTEGRATION_REQUESTS.DATA_FLOW.eq(ACTS.name()))
                        .and(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.STATUS.eq(POSTED.name())));
        return jooq.create().fetchExists(query);
    }

    @Override
    public boolean isExists(TransshipmentActSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(buildCondition(searchCriteria));
        return jooq.create().fetchExists(query);
    }

    @Override
    public Collection<TransshipmentActPosition> getNextActsPositions(Collection<UUID> shipmentIds,
                                                                     boolean technicalTransshipmentShift) {
        Condition condition;

        if (technicalTransshipmentShift) {
            condition = buildTechnicalTransshipmentShiftCondition();
        } else {
            condition = TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name());
        }

        val query = buildNextActPositionsRequest(shipmentIds, condition);
        return jooq.fetch(query, TransshipmentActPosition.class);
    }

    /**
     * Ищем позиции следующих актов отгрузки.
     * @param previousActsIds идентификаторы прошлых актов приема.
     * @return Позиции следующих актов отгрузки.
     */
    @Override
    public Collection<TransshipmentActPosition> getNextActsPositions(Set<UUID> previousActsIds) {
        val previousActs = TRANSSHIPMENT_ACTS.as("previous_acts");
        val currentActs = TRANSSHIPMENT_ACTS.as("current_acts");

        TransshipmentActTypes previousActsTypes = TRANSSHIPMENT_ACT_TYPES.as("previous_acts_types");
        TransshipmentActTypes currentActsTypes = TRANSSHIPMENT_ACT_TYPES.as("current_acts_types");

        val query = jooq.create()
                .select(TRANSSHIPMENT_ACT_POSITIONS.asterisk())
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(currentActs)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(currentActs.ID))
                .join(currentActsTypes)
                    .on(currentActs.TRANSSHIPMENT_ACT_TYPE_ID.eq(currentActsTypes.ID))
                .join(previousActs)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousActs.ID))
                .join(previousActsTypes)
                    .on(previousActs.TRANSSHIPMENT_ACT_TYPE_ID.eq(previousActsTypes.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.in(previousActsIds)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(Boolean.FALSE))
                        .and(currentActsTypes.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                        .and(currentActsTypes.OUTSIDE.isFalse())
                        .and(previousActsTypes.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                        .and(previousActsTypes.OUTSIDE.isFalse()));

        return jooq.fetch(query, TransshipmentActPosition.class);
    }

    @Override
    public Collection<TransshipmentActPosition> getPositionsBy(UUID actTypeId,
                                                               UUID operationPointId,
                                                               List<Integer> planBatchesIds,
                                                               List<UUID> positionsIdsToExclude) {
        val query = jooq.create()
                .select(TRANSSHIPMENT_ACT_POSITIONS.asterisk())
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                .where(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(operationPointId))
                    .and(TRANSSHIPMENT_ACT_TYPES.ID.eq(actTypeId))
                    .and(PLAN_BATCHES.ID.in(planBatchesIds))
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                    .and(TRANSSHIPMENT_ACT_POSITIONS.ID.notIn(positionsIdsToExclude));

        return jooq.fetch(query, TransshipmentActPosition.class);
    }

    /**
     * Данный метод используется в рамках создания актов первого плеча с целью валидации на наличие в первом плече актов
     * с типом действия(ActionType), отличным от типа действия акта, который планируется создать.
     * То есть, если необходимо создать акт отгрузки на основе отгрузки (technicalTransshipmentShift), необходимо
     * проверить наличие актов, где ActionType = RECEIPT.
     */
    @Override
    public boolean oppositeActPositionsExist(Collection<UUID> shipmentIds, boolean technicalTransshipmentShift) {
        Condition condition;

        if (technicalTransshipmentShift) {
            condition = TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name());
        } else {
            condition = buildTechnicalTransshipmentShiftCondition();
        }

        val query = buildNextActPositionsRequest(shipmentIds, condition);
        return jooq.create().fetchExists(query);
    }

    private SelectConditionStep<Record> buildNextActPositionsRequest(Collection<UUID> shipmentIds,
                                                                     Condition condition) {
        return jooq.create()
                .select(TRANSSHIPMENT_ACT_POSITIONS.asterisk())
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.in(shipmentIds))
                    .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull())
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                    .and(condition);
    }

    private Condition buildTechnicalTransshipmentShiftCondition() {
        return TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())
                .and(TRANSSHIPMENT_ACTS.TECHNICAL_TRANSSHIPMENT_SHIFT.isTrue())
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse());
    }

    @Override
    public TransshipmentActNextStageAmount getNextStageAmounts(@NonNull UUID transshipmentActId, UUID shipmentId) {
        return getNextStageAmounts(transshipmentActId, null, shipmentId);
    }

    /**
     * Метод позволяет получить объем последующих документов, относящихся к акту:
     * - объем последующих актов перевалки по отгрузке;
     * - объем списаний по инвентаризации к позициям акта.
     */
    @Override
    public TransshipmentActNextStageAmount getNextStageAmounts(@NonNull UUID transshipmentActId,
                                                               UUID excludedNextTransshipmentActId,
                                                               UUID shipmentId) {
        Field<UUID> shipmentIdField = shipmentId == null
                ? null
                : inline(shipmentId);
        Field<UUID> excludedNextTransshipmentActIdField = excludedNextTransshipmentActId == null
                ? null
                : inline(excludedNextTransshipmentActId);
        val nextActs = buildNextActsInfo(shipmentIdField, excludedNextTransshipmentActIdField);
        val nextActsAmount = coalesce(nextActs.field(VALUE), BigDecimal.ZERO);
        //TODO: refactor - rework as common view
        val nextShortageAllocations = buildShortageAllocationsInfo(TRANSSHIPMENT_ACTS.ID, shipmentIdField);
        val nextShortageAmount = coalesce(nextShortageAllocations.field(VALUE), BigDecimal.ZERO);

        return jooq.create()
                .select(nextActsAmount,
                        nextShortageAmount)
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .crossApply(nextActs)
                .crossApply(nextShortageAllocations)
                .where(TRANSSHIPMENT_ACTS.ID.eq(transshipmentActId))
                .fetchOptional(r -> new TransshipmentActNextStageAmount(
                        r.get(nextActsAmount),
                        r.get(nextShortageAmount)))
                .orElseGet(TransshipmentActNextStageAmount::empty);
    }

    private Select<? extends Record> buildShortageAllocationsInfo(Field<UUID> previousActId,
                                                                  Field<UUID> positionShipmentId) {
        Condition condition = TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(previousActId)
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(INVENTORY_POSITIONS.DELETED.isFalse());

        if (positionShipmentId != null) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(positionShipmentId));
        }

        return select(sum(SHORTAGE_ALLOCATIONS.VALUE).as(VALUE))
                .from(SHORTAGE_ALLOCATIONS)
                .join(INVENTORY_POSITIONS).on(SHORTAGE_ALLOCATIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(SHORTAGE_ALLOCATIONS.TRANSSHIPMENT_ACT_POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID))
                .where(condition);
    }

    @Override
    public Collection<TransshipmentActDto> getTransshipmentActsWithNoShipmentAndSurplus(Collection<UUID> ids) {
        var query = jooq.create()
                .selectDistinct(TRANSSHIPMENT_ACTS.NUMBER, TRANSSHIPMENT_ACTS.DATE)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.in(ids)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.isNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()));

        return query.fetch(r -> TransshipmentActDto.builder()
                .number(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                .date(r.get(TRANSSHIPMENT_ACTS.DATE))
                .build());
    }

    @Override
    public Collection<TransshipmentActDto> getActsWithDeletedShipments(@NonNull Collection<UUID> ids) {
        var query = jooq.create()
                .select(TRANSSHIPMENT_ACTS.NUMBER, TRANSSHIPMENT_ACTS.DATE)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .join(SHIPMENTS)
                    .on(SHIPMENTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.in(ids)
                        .and(SHIPMENTS.DELETED.isTrue())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()));

        return query.fetch(r -> TransshipmentActDto.builder()
                .number(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                .date(r.get(TRANSSHIPMENT_ACTS.DATE))
                .build());
    }

    @Override
    @Transactional
    public void handleTransshipmentActPositionCode(@NonNull String positionId, String externalCode) {
        val outboundCodes = TRANSSHIPMENT_ACT_POSITION_CODES.as("outboundCodes");
        val entityCodeTypeConverter = new EntityCodeTypeConverter();

        List<TransshipmentActPositionCode> externalCodes = jooq.create()
                .select(coalesce(TRANSSHIPMENT_ACT_POSITION_CODES.POSITION_ID, outboundCodes.POSITION_ID)
                                .as(POSITION_ID),
                        TRANSSHIPMENT_ACT_POSITION_CODES.TYPE,
                        TRANSSHIPMENT_ACT_POSITION_CODES.VALUE)
                .from(outboundCodes)
                .leftJoin(TRANSSHIPMENT_ACT_POSITION_CODES)
                    .on(TRANSSHIPMENT_ACT_POSITION_CODES.POSITION_ID.eq(outboundCodes.POSITION_ID)
                            .and(TRANSSHIPMENT_ACT_POSITION_CODES.TYPE.eq(EntityCodeType.EXTERNAL.name())))
                .where(outboundCodes.TYPE.eq(EntityCodeType.OUTBOUND.name())
                        .and(outboundCodes.VALUE.equalIgnoreCase(positionId)))
                .fetch(c -> {
                    UUID transshipmentActPositionId = c.get(POSITION_ID);
                    TransshipmentActPosition transshipmentActPosition = new TransshipmentActPosition();
                    transshipmentActPosition.setId(transshipmentActPositionId);

                    EntityCodeType type = c.get(TRANSSHIPMENT_ACT_POSITION_CODES.TYPE, entityCodeTypeConverter);
                    String value = c.get(TRANSSHIPMENT_ACT_POSITION_CODES.VALUE);
                    TransshipmentActPositionCode transshipmentActPositionCode = new TransshipmentActPositionCode();
                    transshipmentActPositionCode.setPosition(transshipmentActPosition);
                    transshipmentActPositionCode.setType(type);
                    transshipmentActPositionCode.setValue(value);

                    return transshipmentActPositionCode;
                });

        if (StringUtils.hasText(externalCode)) {
            externalCodes.forEach(c -> {
                c.setType(EntityCodeType.EXTERNAL);
                c.setValue(externalCode);
                entityManager.merge(c);
            });
        } else {
            externalCodes.stream()
                    .filter(c -> c.getType() != null)
                    .map(c -> entityManager.find(TransshipmentActPositionCode.class,
                            new TransshipmentActPositionCode.Id(c.getPosition(), c.getType())))
                    .forEach(entityManager::remove);
        }
    }

    @Override
    public boolean checkIfActFromRemoteTerminal(@NonNull UUID transshipmentActId) {

        var query = select()
                .from(TRANSSHIPMENT_ACTS)
                .leftJoin(TRANSPORT_HUB_UNITS)
                .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(TRANSPORT_HUB_UNITS.ROUTE_NODE_ID))
                .leftJoin(TRANSPORT_HUBS)
                .on(TRANSPORT_HUB_UNITS.TRANSPORT_HUB_ID.eq(TRANSPORT_HUBS.ID))
                .where(TRANSSHIPMENT_ACTS.ID.eq(transshipmentActId)
                        .and(TRANSPORT_HUB_UNITS.ID.isNull().or(not(TRANSPORT_HUBS.OWN_TERMINAL))));

        return jooq.create().fetchExists(query);
    }

    /**
     * Метод отфильтровывает акты, которые хотят отправить в S/4HANA по потоку "Даты транспортных событий",
     * чтобы были заполнены поля "Пункт прибытия" и "Дата прибытия".
     * Также проверяется условная обязательность полей "Пункт пересечения границы РФ"
     * и "Пункт окончания экспедирования".
     * @param ids - Список id актов.
     * @return Список актов, которые нельзя отправить из-за ограничений.
     */
    @Override
    public Collection<TransshipmentActDto> getInvalidTransportEventDates(@NonNull Collection<UUID> ids) {
        var query = jooq.create()
                .select(TRANSSHIPMENT_ACTS.ID,
                        TRANSSHIPMENT_ACTS.NUMBER,
                        TRANSSHIPMENT_ACTS.DATE)
                .from(TRANSSHIPMENT_ACTS)
                .where(TRANSSHIPMENT_ACTS.ID.in(ids)
                        .and(TRANSSHIPMENT_ACTS.ARRIVAL_POINT_ID.isNull()
                                .or(TRANSSHIPMENT_ACTS.ARRIVAL_DATE.isNull())
                                .or(TRANSSHIPMENT_ACTS.BORDER_CROSSING_POINT_ID.isNull()
                                        .and(TRANSSHIPMENT_ACTS.BORDER_CROSSING_DATE.isNotNull()))
                                .or(TRANSSHIPMENT_ACTS.FORWARDING_TERMINATION_POINT_ID.isNull()
                                        .and(TRANSSHIPMENT_ACTS.FORWARDING_TERMINATION_DATE.isNotNull()))));

        return query.fetch(r -> TransshipmentActDto.builder()
                .id(r.get(TRANSSHIPMENT_ACTS.ID))
                .number(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                .date(r.get(TRANSSHIPMENT_ACTS.DATE))
                .build());
    }

    @Override
    public Collection<UUID> getEverBeenIntegrated(@NonNull Collection<UUID> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }

        val entityIds = ids.stream()
                .map(String::valueOf)
                .toList();

        val query = jooq.create()
                .selectDistinct(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.ENTITY_ID)
                .from(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES)
                .join(INTEGRATION_REQUESTS)
                    .on(INTEGRATION_REQUESTS.ID
                            .eq(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID))
                .where(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.ENTITY_ID.in(entityIds)
                        .and(INTEGRATION_REQUESTS.DATA_FLOW.eq(ACTS.name()))
                        .and(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.STATUS.eq(POSTED.name())));

        return jooq.<String>fetch(query)
                .stream()
                .map(UUID::fromString)
                .collect(Collectors.toSet());
    }
}
