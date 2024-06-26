package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.EntityCodeTypeConverter;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActTypes;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPositionCode;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentActPosition;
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
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.ST_TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.ST_TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS_AUD;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_CODES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.tables.InventoryPositions.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.NextTransshipmentActsInfoView.buildNextActsInfo;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DELETED;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.POSITION_ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static org.jooq.impl.DSL.boolAnd;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectDistinct;
import static org.jooq.impl.DSL.selectFrom;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsImpl implements TransshipmentActs {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Collection<StTransshipmentAct> get(@NotEmpty Collection<UUID> ids) {
        val query = jooq.create()
                .select()
                .from(ST_TRANSSHIPMENT_ACTS)
                .where(ST_TRANSSHIPMENT_ACTS.ID.in(ids));
        return jooq.fetch(query, StTransshipmentAct.class);
    }

    @Override
    public TransshipmentAct get(UUID id) {
        return entityManager.find(TransshipmentAct.class, id);
    }

    @Override
    public Collection<StTransshipmentActPosition> getPositions(Collection<UUID> ids) {
        val query = jooq.create()
                .select()
                .from(ST_TRANSSHIPMENT_ACT_POSITIONS)
                .where(ST_TRANSSHIPMENT_ACT_POSITIONS.EXTERNAL_CODE.in(
                        selectDistinct(ST_TRANSSHIPMENT_ACT_POSITIONS.EXTERNAL_CODE)
                                .from(ST_TRANSSHIPMENT_ACT_POSITIONS)
                                .where(ST_TRANSSHIPMENT_ACT_POSITIONS.ID.in(ids))
                ));
        return jooq.fetch(query, StTransshipmentActPosition.class);
    }

    @Override
    public StTransshipmentActPosition getPosition(UUID id) {
        return entityManager.find(StTransshipmentActPosition.class, id);
    }

    @Override
    @Transactional
    public StTransshipmentActPosition add(StTransshipmentActPosition position) {
        return entityManager.merge(position);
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
        val deletionInfo = buildDeletionInfo(TRANSSHIPMENT_ACTS.ID);

        Condition condition = buildCondition(searchCriteria);

        if (Boolean.TRUE.equals(searchCriteria.getOnlyActive())) {
            condition = condition.and(deletionInfo.field(DELETED).isFalse());
        }

        val query = jooq.create()
                .select()
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .crossApply(deletionInfo)
                .where(condition);
        return jooq.fetch(query, TransshipmentAct.class);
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

            if (searchCriteria.getTransshipmentFromShipment() != null
                    && searchCriteria.getTransshipmentFromShipment()) {
                condition = condition.and(actionTypeCondition
                        .or(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())
                                .and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_FROM_SHIPMENT.isTrue())));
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

        if (searchCriteria.getTransshipmentPointId() != null) {
            condition = condition.and(
                    TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(searchCriteria.getTransshipmentPointId()));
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
            condition = condition.and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS
                    .eq(searchCriteria.getApprovalStatus().name()));
        }

        return condition;
    }

    private boolean needToAddPositionCondition(TransshipmentActSearchCriteria searchCriteria) {
        return searchCriteria.getPlanBatchId() != null
                || searchCriteria.getTankerloadPositionId() != null
                || searchCriteria.getTankerloadId() != null
                || searchCriteria.getLoadingInstructionId() != null
                || searchCriteria.getBillOfLadingPlanNumber() != null
                || !CollectionUtils.isEmpty(searchCriteria.getShipmentIds())
                || StringUtils.hasText(searchCriteria.getShipmentCode())
                || !CollectionUtils.isEmpty(searchCriteria.getCustomsCargoDeclarations())
                || searchCriteria.getProducerId() != null;
    }

    private Condition buildActPositionsCondition(TransshipmentActSearchCriteria searchCriteria) {
        Condition condition = TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID);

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
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.in(searchCriteria.getShipmentIds())
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(false)));
        }

        if (StringUtils.hasText(searchCriteria.getShipmentCode())) {
            val shipmentCondition = TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(false)
                    .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                    .and(SHIPMENTS.CODE.equalIgnoreCase(searchCriteria.getShipmentCode()));

            if (Boolean.TRUE.equals(searchCriteria.getOnlyFirstTransportLeg())) {
                shipmentCondition.and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull());
            }

            condition = condition.and(shipmentCondition);
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getCustomsCargoDeclarations())) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION.in(
                        searchCriteria.getCustomsCargoDeclarations())
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(false)));
        }

        if (searchCriteria.getProducerId() != null) {
            condition = condition.and(
                    coalesce(SHIPMENTS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID, INVENTORY_POSITIONS.REFINERY_ID)
                            .eq(searchCriteria.getProducerId()));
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

    //TODO: move to common
    private Select<? extends Record> buildDeletionInfo(@NotNull Field<UUID> actId) {
        return select(boolAnd(TRANSSHIPMENT_ACT_POSITIONS.DELETED).as(DELETED))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(actId));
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
    public boolean hasLinkedTransshipmentActPositions(@NonNull List<UUID> tankerloadPositionIds) {
        var query = selectFrom(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.in(tankerloadPositionIds));
        return jooq.create().fetchExists(query);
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
                                                                     boolean transshipmentFromShipment) {
        Condition condition;

        if (transshipmentFromShipment) {
            condition = buildTransshipmentFromShipmentCondition();
        } else {
            condition = TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name());
        }

        val query = buildNextActPositionsRequest(shipmentIds, condition);
        return jooq.fetch(query, TransshipmentActPosition.class);
    }

    @Override
    public Collection<TransshipmentActPosition> getNextActsPositions(Set<UUID> actsIds) {
        com.icicall.lukoil.superproject.db.tables.TransshipmentActs previousActs = TRANSSHIPMENT_ACTS
                .as("previous_acts");
        com.icicall.lukoil.superproject.db.tables.TransshipmentActs currentActs = TRANSSHIPMENT_ACTS
                .as("current_acts");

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
                .where(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.in(actsIds)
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
     * То есть, если необходимо создать акт отгрузки на основе отгрузки (transshipmentFromShipment), необходимо
     * проверить наличие актов, где ActionType = RECEIPT.
     */
    @Override
    public boolean oppositeActPositionsExist(Collection<UUID> shipmentIds, boolean transshipmentFromShipment) {
        Condition condition;

        if (transshipmentFromShipment) {
            condition = TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name());
        } else {
            condition = buildTransshipmentFromShipmentCondition();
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

    private Condition buildTransshipmentFromShipmentCondition() {
        return TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())
                .and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_FROM_SHIPMENT.isTrue())
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse());
    }

    @Override
    public BigDecimal getNextActsAmount(@NonNull UUID transshipmentActId) {
        return getNextActsAmount(transshipmentActId, null);
    }

    @Override
    public BigDecimal getNextActsAmount(@NonNull UUID transshipmentActId, UUID shipmentId) {
        val nextActs = shipmentId == null
                ? buildNextActsInfo()
                : buildNextActsInfo(inline(shipmentId));
        val nextActsAmount = coalesce(nextActs.field(VALUE), BigDecimal.ZERO);

        return jooq.create()
                .select(nextActsAmount)
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .crossApply(nextActs)
                .where(TRANSSHIPMENT_ACTS.ID.eq(transshipmentActId))
                .fetchOptional(nextActsAmount)
                .orElse(BigDecimal.ZERO);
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
}
