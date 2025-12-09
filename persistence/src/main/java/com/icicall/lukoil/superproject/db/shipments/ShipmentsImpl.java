package com.icicall.lukoil.superproject.db.shipments;

import com.icicall.lukoil.superproject.application.shipments.Shipments;
import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.DocumentInfoImpl;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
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
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.countDistinct;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentsImpl implements Shipments {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<Shipment> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(SHIPMENTS)
                .where(SHIPMENTS.CODE.eq(code));

        return jooq.fetchOptional(query, Shipment.class);
    }

    /**
     * Метод поиска отгрузок для создания/изменения актов перевалки в Загрузчике.
     * По умолчанию выбираются неудаленные и подтвержденные в случае разделенной отгрузки.
     */
    @Override
    public List<Shipment> find(@NonNull ShipmentSearchCriteria searchCriteria) {
        final Field<BigDecimal> loadingVolume = field("loading_volume", BigDecimal.class);

        Condition condition = noCondition();

        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(SHIPMENTS.DELETED.isFalse());
        }
        if (searchCriteria.getRefineryId() != null) {
            condition = condition.and(SHIPMENTS.REFINERY_ID.eq(searchCriteria.getRefineryId()));
        }
        if (StringUtils.hasText(searchCriteria.getVehicleNumber())) {
            condition = condition.and(
                    SHIPMENTS.VEHICLE_NUMBER.equalIgnoreCase(searchCriteria.getVehicleNumber().trim()));
        }
        if (searchCriteria.getTankerImo() != null) {
            condition = condition.and(SHIPMENTS.TANKER_ID.in(
                    select(TANKERS.ID)
                            .from(TANKERS)
                            .where(TANKERS.IMO.eq(searchCriteria.getTankerImo()))));
        }
        if (StringUtils.hasText(searchCriteria.getShippingDocumentNumber())) {
            condition = condition.and(SHIPMENTS.WAYBILL_NUMBER.equalIgnoreCase(
                    searchCriteria.getShippingDocumentNumber().trim()));
        }
        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentConditionId()));
        }
        if (searchCriteria.getShipmentDate() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.eq(searchCriteria.getShipmentDate()));
        }
        if (searchCriteria.getShipmentDateSince() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.ge(searchCriteria.getShipmentDateSince()));
        }
        if (searchCriteria.getShipmentDateTill() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.le(searchCriteria.getShipmentDateTill()));
        }
        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(SHIPMENTS.CODE.equalIgnoreCase(searchCriteria.getCode().trim()));
        }
        if (searchCriteria.getDestinationStationId() != null) {
            condition = condition.and(SHIPMENTS.DESTINATION_STATION_ID.eq(searchCriteria.getDestinationStationId()));
        }
        if (Boolean.TRUE.equals(searchCriteria.getDrainVolumeExist()) && searchCriteria.getDrainDateTill() != null) {
            val transshipmentInfo = buildTransshipmentInfo(loadingVolume, searchCriteria.getDrainDateTill());
            val convertedPositionAmount =
                    when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                            .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

            Condition noReceiptActsExists = notExists(selectOne()
                    .from(TRANSSHIPMENT_ACT_POSITIONS)
                    .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                    .join(TRANSSHIPMENT_ACT_TYPES)
                        .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                    .where(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID)
                            .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                            .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull())
                            .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                            .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                            .and(TRANSSHIPMENT_ACTS.DATE.le(searchCriteria.getDrainDateTill()))));

            Condition freeDrainVolumeExists = exists(selectOne()
                    .from(TRANSSHIPMENT_ACT_POSITIONS)
                    .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                    .join(TRANSSHIPMENT_ACT_TYPES)
                        .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                    .join(UOMS).on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                    .outerApply(transshipmentInfo)
                    .where(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID)
                            .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                            .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull())
                            .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                            .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                            .and(transshipmentInfo.field(loadingVolume).isNull()
                                    .or(convertedPositionAmount.gt(transshipmentInfo.field(loadingVolume))))
                            .and(TRANSSHIPMENT_ACTS.DATE.le(searchCriteria.getDrainDateTill()))));

            condition = condition.and(noReceiptActsExists.or(freeDrainVolumeExists));
        }
        if (StringUtils.hasText(searchCriteria.getCustomsCargoDeclaration())) {
            condition = condition.and(
                    SHIPMENTS.CCD.equalIgnoreCase(searchCriteria.getCustomsCargoDeclaration().trim()));
        }

        val shipmentDate = field("shipment_date", LocalDate.class);
        val waybillNumber = field("waybill_number", String.class);
        val vehicleNumber = field("vehicle_number", String.class);
        val materialId = field("material_id", UUID.class);
        val deleted = field("deleted", Boolean.class);
        val numberOfFound = field("number_of_found", Integer.class);
        val filteredShipmentsByCondition = select(
                    SHIPMENTS.SHIPMENT_DATE.as(shipmentDate),
                    SHIPMENTS.WAYBILL_NUMBER.as(waybillNumber),
                    SHIPMENTS.VEHICLE_NUMBER.as(vehicleNumber),
                    SHIPMENTS.MATERIAL_ID.as(materialId),
                    SHIPMENTS.DELETED.as(deleted),
                    countDistinct(SHIPMENTS.ID).as(numberOfFound))
                .from(SHIPMENTS)
                .where(condition)
                .groupBy(SHIPMENTS.SHIPMENT_DATE,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.VEHICLE_NUMBER,
                        SHIPMENTS.MATERIAL_ID,
                        SHIPMENTS.DELETED);

        val query = jooq.create()
                .select(SHIPMENTS.asterisk())
                .from(SHIPMENTS)
                .join(filteredShipmentsByCondition)
                    .on(filteredShipmentsByCondition.field(shipmentDate).isNotDistinctFrom(SHIPMENTS.SHIPMENT_DATE)
                            .and(filteredShipmentsByCondition.field(waybillNumber)
                                    .isNotDistinctFrom(SHIPMENTS.WAYBILL_NUMBER))
                            .and(filteredShipmentsByCondition.field(vehicleNumber)
                                    .isNotDistinctFrom(SHIPMENTS.VEHICLE_NUMBER))
                            .and(filteredShipmentsByCondition.field(materialId)
                                    .isNotDistinctFrom(SHIPMENTS.MATERIAL_ID))
                            .and(filteredShipmentsByCondition.field(deleted).eq(SHIPMENTS.DELETED)))
                .where((filteredShipmentsByCondition.field(numberOfFound).eq(1)
                            .or(SHIPMENTS.CONFIRMED.isTrue())));

        return jooq.fetch(query, Shipment.class);
    }

    private Select<? extends Record> buildTransshipmentInfo(Field<BigDecimal> loadingVolume, LocalDate tillDate) {
        val nextActs = TRANSSHIPMENT_ACTS.as("next_act");
        val nextActPositions = TRANSSHIPMENT_ACT_POSITIONS.as("next_act_positions");
        val nextActTypes = TRANSSHIPMENT_ACT_TYPES.as("next_act_types");
        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), nextActPositions.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(nextActPositions.VALUE);

        return select(sum(convertedPositionAmount).as(loadingVolume))
                .from(nextActPositions)
                .join(nextActs).on(nextActPositions.ACT_ID.eq(nextActs.ID))
                .join(nextActTypes).on(nextActs.TRANSSHIPMENT_ACT_TYPE_ID.eq(nextActTypes.ID))
                .join(UOMS).on(nextActPositions.UOM_ID.eq(UOMS.ID))
                .where(nextActPositions.PREVIOUS_ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                    .and(nextActPositions.SHIPMENT_ID.eq(SHIPMENTS.ID))
                    .and(nextActPositions.DELETED.isFalse())
                    .and(nextActPositions.INVENTORY_POSITION_ID.isNull())
                    .and(nextActTypes.ACTION_TYPE.notEqual(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE))
                    .and(nextActs.DATE.le(tillDate))
                    .and(nextActTypes.OUTSIDE.isFalse());
    }

    public Collection<Shipment> getAllByTicketCode(String ticketCode) {
        val query = jooq.create()
                .selectFrom(SHIPMENTS)
                .where(SHIPMENTS.TICKET_CODE.eq(ticketCode));

        return jooq.fetch(query, Shipment.class);
    }

    @Override
    public Shipment get(@NonNull UUID id) {
        return entityManager.find(Shipment.class, id);
    }

    @Override
    public boolean hasLinkedTransshipmentActPositions(@NonNull UUID shipmentId) {
        return jooq.create()
                .fetchExists(selectOne()
                        .from(TRANSSHIPMENT_ACT_POSITIONS)
                        .where(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(shipmentId))
                            .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED));
    }

    @Override
    @Transactional
    public Shipment add(Shipment shipment) {
        return entityManager.merge(shipment);
    }

    @Override
    public Collection<Shipment> getAll(@NonNull ShipmentSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(SHIPMENTS)
                .join(COUNTERPARTIES)
                    .on(SHIPMENTS.REFINERY_ID.eq(COUNTERPARTIES.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(SHIPMENTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(ROUTE_NODES)
                    .on(SHIPMENTS.DESTINATION_STATION_ID.eq(ROUTE_NODES.ID))
                .leftJoin(SHIPMENT_CONDITIONS)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, Shipment.class);
    }

    @Override
    public List<DocumentInfo> getDocumentInfo(@NonNull ShipmentSearchCriteria searchCriteria) {
        return jooq.create()
                .select(SHIPMENTS.ID, SHIPMENTS.WAYBILL_NUMBER, SHIPMENTS.SHIPMENT_DATE)
                .from(SHIPMENTS)
                .where(buildCondition(searchCriteria))
                .fetch(r -> new DocumentInfoImpl(r.get(SHIPMENTS.WAYBILL_NUMBER), r.get(SHIPMENTS.SHIPMENT_DATE)));
    }

    private Condition buildCondition(ShipmentSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.isRestricted()) {
            val producerRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    SHIPMENTS.REFINERY_ID,
                    UUID.class,
                    UserRestrictionType.PRODUCER);

            condition = condition.and(producerRestriction);
        }

        if (searchCriteria.getDestinationStationId() != null) {
            condition = condition.and(SHIPMENTS.DESTINATION_STATION_ID.eq(searchCriteria.getDestinationStationId()));
        }

        if (StringUtils.hasText(searchCriteria.getDestinationStationName())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getDestinationStationName());
            condition = condition.and(ROUTE_NODES.NAME.likeIgnoreCase(pattern));
        }

        if (searchCriteria.getRefineryId() != null) {
            condition = condition.and(SHIPMENTS.REFINERY_ID.eq(searchCriteria.getRefineryId()));
        }

        if (StringUtils.hasText(searchCriteria.getRefineryName())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getRefineryName());
            condition = condition.and(COUNTERPARTIES.NAME.likeIgnoreCase(pattern)
                    .or(COUNTERPARTIES.SHORT_NAME.likeIgnoreCase(pattern))
                    .or(COUNTERPARTIES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(COUNTERPARTIES.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getMaterialTechnicalResourceId() != null) {
            condition = condition.and(MATERIAL_TECHNICAL_RESOURCES.ID
                    .eq(searchCriteria.getMaterialTechnicalResourceId()));
        }

        if (StringUtils.hasText(searchCriteria.getMaterialTechnicalResourceName())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getMaterialTechnicalResourceName());
            condition = condition.and(MATERIAL_TECHNICAL_RESOURCES.NAME.likeIgnoreCase(pattern)
                    .or(MATERIAL_TECHNICAL_RESOURCES.FULL_NAME.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(SHIPMENT_CONDITIONS.ID.eq(searchCriteria.getShipmentConditionId()));
        }

        if (StringUtils.hasText(searchCriteria.getVehicleNumber())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getVehicleNumber());
            condition = condition.and(SHIPMENTS.VEHICLE_NUMBER.likeIgnoreCase(pattern));
        }

        if (StringUtils.hasText(searchCriteria.getShippingDocumentNumber())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getShippingDocumentNumber());
            condition = condition.and(SHIPMENTS.WAYBILL_NUMBER.likeIgnoreCase(pattern)
                    .or(SHIPMENTS.ROUTE_TELEGRAM_NUMBER.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getShipmentDateSince() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.ge(searchCriteria.getShipmentDateSince()));
        }

        if (searchCriteria.getShipmentDateTill() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.le(searchCriteria.getShipmentDateTill()));
        }

        if (searchCriteria.getShipmentDateAfter() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.gt(searchCriteria.getShipmentDateAfter()));
        }

        if (StringUtils.hasText(searchCriteria.getShipmentRequest())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getShipmentRequest());
            condition = condition.and(SHIPMENTS.SHIPMENT_REQUEST.likeIgnoreCase(pattern));
        }

        if (searchCriteria.getIds() != null) {
            condition = condition.and(SHIPMENTS.ID.in(searchCriteria.getIds()));
        }

        if (searchCriteria.getActId() != null) {
            Condition actCondition = TRANSSHIPMENT_ACTS.ID.eq(searchCriteria.getActId());

            condition = condition.and(exists(checkLinkedTransshipmentActsExists(actCondition)));
        }

        if (searchCriteria.getActNumber() != null) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getActNumber());
            Condition actCondition = TRANSSHIPMENT_ACTS.NUMBER.likeIgnoreCase(pattern);

            condition = condition.and(exists(checkLinkedTransshipmentActsExists(actCondition)));
        }

        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(SHIPMENTS.DELETED.isFalse());
        }

        if (searchCriteria.isFilledTransshipmentStations()) {
            condition = condition.and(SHIPMENTS.DEPARTURE_STATION_ID.isNotNull()
                    .and(SHIPMENTS.DESTINATION_STATION_ID.isNotNull()));
        }

        return condition;
    }

    private Select<? extends Record> checkLinkedTransshipmentActsExists(Condition condition) {
        return selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(condition));
    }

    public Set<ShipmentDto> checkIfShipmentsWereReceived(Set<UUID> actIds) {
        val query = jooq.create()
                .select(SHIPMENTS.ID,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.VEHICLE_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE)
                .from(SHIPMENTS)
                .join(SHIPMENT_CONDITIONS)
                .on(SHIPMENT_CONDITIONS.ID.eq(SHIPMENTS.SHIPMENT_CONDITION_ID))
                .where(SHIPMENTS.ID.in(actIds)
                        .andNot(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.PIPE))
                        .and(exists(shipmentReceived())));

        List<ShipmentDto> shipmentReceiptResults = query.fetch(
                r -> ShipmentDto.builder()
                        .id(r.get(SHIPMENTS.ID))
                        .waybillNumber(r.get(SHIPMENTS.WAYBILL_NUMBER))
                        .vehicleNumber(r.get(SHIPMENTS.VEHICLE_NUMBER))
                        .shipmentDate(r.get(SHIPMENTS.SHIPMENT_DATE))
                        .build());
        return Set.copyOf(shipmentReceiptResults);
    }

    private Select<? extends Record> shipmentReceived() {
        return selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .leftJoin(TRANSSHIPMENT_ACT_TYPES).on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID
                        .eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(Boolean.FALSE))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name())
                            .or(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())
                                    .and(TRANSSHIPMENT_ACTS.TECHNICAL_TRANSSHIPMENT_SHIFT.isTrue())
                                    .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse()))));
    }

    @Override
    public Collection<ShipmentDto> getDeletedShipments(@NonNull Collection<UUID> ids) {
        var query = jooq.create()
                .select(SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.VEHICLE_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE)
                .from(SHIPMENTS)
                .where(SHIPMENTS.ID.in(ids)
                        .and(SHIPMENTS.DELETED.isTrue()));

        return query.fetch(r -> ShipmentDto.builder()
                .waybillNumber(r.get(SHIPMENTS.WAYBILL_NUMBER))
                .vehicleNumber(r.get(SHIPMENTS.VEHICLE_NUMBER))
                .shipmentDate(r.get(SHIPMENTS.SHIPMENT_DATE))
                .build());
    }

    /**
     * Метод отфильтровывает отгрузки, которые хотят отправить в S/4HANA по потоку "Даты транспортных событий",
     * чтобы были заполнены поля "Пункт прибытия" и "Дата прибытия".
     * Также проверяется условная обязательность полей "Пункт пересечения границы РФ"
     * и "Пункт окончания экспедирования".
     * @param ids - Список id отгрузок.
     * @return Список отгрузок, которые нельзя отправить из-за ограничений.
     */
    @Override
    public Collection<ShipmentDto> getInvalidTransportEventDates(@NonNull Collection<UUID> ids) {
        var query = jooq.create()
                .select(SHIPMENTS.ID,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE)
                .from(SHIPMENTS)
                .where(SHIPMENTS.ID.in(ids)
                        .and(SHIPMENTS.ARRIVAL_POINT_ID.isNull()
                                .or(SHIPMENTS.ARRIVAL_DATE.isNull())
                                .or(SHIPMENTS.BORDER_CROSSING_POINT_ID.isNull()
                                        .and(SHIPMENTS.BORDER_CROSSING_DATE.isNotNull()))
                                .or(SHIPMENTS.FORWARDING_TERMINATION_POINT_ID.isNull()
                                        .and(SHIPMENTS.FORWARDING_TERMINATION_DATE.isNotNull()))));

        return query.fetch(r -> ShipmentDto.builder()
                .id(r.get(SHIPMENTS.ID))
                .waybillNumber(r.get(SHIPMENTS.WAYBILL_NUMBER))
                .shipmentDate(r.get(SHIPMENTS.SHIPMENT_DATE))
                .build());
    }

    @Override
    public boolean isTankerChanged(@NonNull UUID shipmentId, Integer tankerId) {
        return jooq.create()
                .fetchExists(selectOne()
                        .from(SHIPMENTS)
                        .where(SHIPMENTS.ID.eq(shipmentId)
                                .and(SHIPMENTS.TANKER_ID.isDistinctFrom(tankerId))));
    }
}
