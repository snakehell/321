package com.icicall.lukoil.superproject.db.shipments;

import com.icicall.lukoil.superproject.application.shipments.Shipments;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.ProducerRestrictionsConditionBuilder.permittedProducersCondition;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;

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

    @Override
    public Optional<Shipment> find(@NonNull ShipmentSearchCriteria searchCriteria) {
        Condition condition = noCondition();
        if (searchCriteria.getRefineryId() != null) {
            condition = condition.and(SHIPMENTS.REFINERY_ID.eq(searchCriteria.getRefineryId()));
        }
        if (StringUtils.hasText(searchCriteria.getVehicleNumber())) {
            condition = condition.and(
                    SHIPMENTS.VEHICLE_NUMBER.equalIgnoreCase(searchCriteria.getVehicleNumber().trim()));
        }
        if (StringUtils.hasText(searchCriteria.getShippingDocumentNumber())) {
            condition = condition.and(SHIPMENTS.WAYBILL_NUMBER.equalIgnoreCase(
                    searchCriteria.getShippingDocumentNumber().trim()));
        }
        if (searchCriteria.getShipmentCondition() != null) {
            condition = condition.and(
                    SHIPMENTS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentCondition().getId()));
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

        val numberOfFound = field("number_of_found", Integer.class);
        val filteredShipmentsByCondition = select(SHIPMENTS.ID.as(ID),
                    count().over().as(numberOfFound))
                .from(SHIPMENTS)
                .where(condition);

        val query = jooq.create()
                .select(SHIPMENTS.asterisk())
                .from(SHIPMENTS)
                .join(filteredShipmentsByCondition).on(filteredShipmentsByCondition.field(ID).eq(SHIPMENTS.ID))
                .where(filteredShipmentsByCondition.field(numberOfFound).eq(1));

        return jooq.fetchOptional(query, Shipment.class);
    }

    public Collection<Shipment> getAllByTicketCode(String ticketCode) {
        val query = jooq.create()
                .selectFrom(SHIPMENTS)
                .where(SHIPMENTS.TICKET_CODE.eq(ticketCode));

        return jooq.fetch(query, Shipment.class);
    }

    @Override
    @Transactional
    public Shipment add(Shipment shipment) {
        return entityManager.merge(shipment);
    }

    @Override
    @Transactional
    public void remove(Shipment shipment) {
        entityManager.remove(shipment);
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

    private Condition buildCondition(ShipmentSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getUsername())) {
            condition = condition.and(permittedProducersCondition(searchCriteria.getUsername(), SHIPMENTS.REFINERY_ID));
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

        if (searchCriteria.getShipmentCondition() != null) {
            condition = condition.and(SHIPMENT_CONDITIONS.ID.eq(searchCriteria.getShipmentCondition().getId()));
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

        if (StringUtils.hasText(searchCriteria.getShipmentRequest())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getShipmentRequest());
            condition = condition.and(SHIPMENTS.SHIPMENT_REQUEST.likeIgnoreCase(pattern));
        }

        if (searchCriteria.getIds() != null) {
            condition = condition.and(SHIPMENTS.ID.in(searchCriteria.getIds()));
        }

        return condition;
    }

    public Set<ShipmentDto> checkIfShipmentsWereReceived(Set<UUID> actIds) {
        val query = jooq.create()
                .select(SHIPMENTS.ID,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.VEHICLE_NUMBER)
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
                                    .and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_FROM_SHIPMENT.isTrue())))
                        .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse()));
    }
}
