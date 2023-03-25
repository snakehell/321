package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActIntegrationReportQuery;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.OperationConverter;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.MESSAGE_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.OUTBOUND_MESSAGES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.ST_TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.ST_TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActIntegrationReportQueryImpl implements TransshipmentActIntegrationReportQuery {
    private static final Field<UUID> MESSAGE_ID = field("MESSAGE_ID", UUID.class);

    Jooq jooq;

    @Override
    public List<TransshipmentActPositionDto> perform(@NotNull SearchCriteria searchCriteria) {
        val transshipmentPoint = ROUTE_NODES.as("transshipmentPoint");
        val destinationPoint = ROUTE_NODES.as("destinationPoint");
        val lastMessageJoin = select(MESSAGE_ENTITIES.MESSAGE_ID.as(MESSAGE_ID))
                .from(MESSAGE_ENTITIES)
                .join(OUTBOUND_MESSAGES).on(OUTBOUND_MESSAGES.ID.eq(MESSAGE_ENTITIES.MESSAGE_ID))
                .where(MESSAGE_ENTITIES.ENTITY_ID.eq(cast(ST_TRANSSHIPMENT_ACT_POSITIONS.ID, String.class)))
                .orderBy(OUTBOUND_MESSAGES.TIMESTAMP.desc())
                .limit(1)
                .asTable("lastMessageTable");

        OperationConverter operationConverter = new OperationConverter();

        return jooq.create()
                .select(ST_TRANSSHIPMENT_ACTS.ID,
                    ST_TRANSSHIPMENT_ACTS.NUMBER,
                    ST_TRANSSHIPMENT_ACTS.DATE,
                    ST_TRANSSHIPMENT_ACTS.OPERATION,
                    transshipmentPoint.NAME,
                    transshipmentPoint.CODE,
                    destinationPoint.NAME,
                    destinationPoint.CODE,
                    SHIPMENT_CONDITIONS.NAME,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.ID,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.EXTERNAL_CODE,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.ORDER_NUMBER,
                    MATERIAL_TECHNICAL_RESOURCES.NAME,
                    MATERIAL_TECHNICAL_RESOURCES.CODE,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.DELETED,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.VEHICLE_NUMBER,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.QUANTITY_NET,
                    UOMS.NAME,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.ROUTE_TELEGRAM_NUMBER,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.ROUTE_TELEGRAM_DATE,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.ACT_NUMBER_PREVIOUS,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.ACT_DATE_PREVIOUS,
                    ST_TRANSSHIPMENT_ACT_POSITIONS.VEHICLE_NUMBER_PREVIOUS,
                    lastMessageJoin.field(MESSAGE_ID))
                .from(ST_TRANSSHIPMENT_ACT_POSITIONS)
                .join(ST_TRANSSHIPMENT_ACTS).on(ST_TRANSSHIPMENT_ACTS.ID.eq(ST_TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .leftJoin(transshipmentPoint).on(transshipmentPoint.ID.eq(ST_TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID))
                .leftJoin(destinationPoint).on(destinationPoint.ID.eq(ST_TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID))
                .leftJoin(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(ST_TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID))
                .leftJoin(MATERIAL_TECHNICAL_RESOURCES)
                    .on(MATERIAL_TECHNICAL_RESOURCES.ID.eq(ST_TRANSSHIPMENT_ACT_POSITIONS.MATERIAL_ID))
                .leftJoin(UOMS).on(UOMS.ID.eq(ST_TRANSSHIPMENT_ACT_POSITIONS.UOM_ID))
                .outerApply(lastMessageJoin)
                .where(buildCondition(searchCriteria, transshipmentPoint))
                .fetch(r -> {
                    TransshipmentActDto actDto = TransshipmentActDto.builder()
                            .id(r.get(ST_TRANSSHIPMENT_ACTS.ID))
                            .number(r.get(ST_TRANSSHIPMENT_ACTS.NUMBER))
                            .date(r.get(ST_TRANSSHIPMENT_ACTS.DATE))
                            .operation(r.get(ST_TRANSSHIPMENT_ACTS.OPERATION, operationConverter))
                            .transshipmentPointName(buildName(r.get(transshipmentPoint.NAME),
                                    r.get(transshipmentPoint.CODE)))
                            .destinationPointName(buildName(r.get(destinationPoint.NAME), r.get(destinationPoint.CODE)))
                            .shipmentConditionName(r.get(SHIPMENT_CONDITIONS.NAME))
                            .build();
                    return TransshipmentActPositionDto.builder()
                            .act(actDto)
                            .id(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.ID))
                            .externalCode(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.EXTERNAL_CODE))
                            .order(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.ORDER_NUMBER))
                            .materialName(buildName(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME),
                                    r.get(MATERIAL_TECHNICAL_RESOURCES.CODE)))
                            .deleted(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.DELETED))
                            .vehicleNumber(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.VEHICLE_NUMBER))
                            .quantityNet(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.QUANTITY_NET))
                            .uomCode(r.get(UOMS.NAME))
                            .routeTelegramNumber(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.ROUTE_TELEGRAM_NUMBER))
                            .routeTelegramDate(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.ROUTE_TELEGRAM_DATE))
                            .actNumberPrevious(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.ACT_NUMBER_PREVIOUS))
                            .actDatePrevious(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.ACT_DATE_PREVIOUS))
                            .vehicleNumberPrevious(r.get(ST_TRANSSHIPMENT_ACT_POSITIONS.VEHICLE_NUMBER_PREVIOUS))
                            .messageId(r.get(lastMessageJoin.field(MESSAGE_ID)))
                            .build();
                });
    }

    private String buildName(String name, String code) {
        return StringUtils.hasText(name)
                ? String.format("%s (%s)", name, code)
                : null;
    }

    private Condition buildCondition(SearchCriteria searchCriteria, RouteNodes routeNodes) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate());
            condition = condition.and(ST_TRANSSHIPMENT_ACTS.NUMBER.likeIgnoreCase(template)
                    .or(ST_TRANSSHIPMENT_ACT_POSITIONS.EXTERNAL_CODE.likeIgnoreCase(template))
                    .or(ST_TRANSSHIPMENT_ACT_POSITIONS.ORDER_NUMBER.likeIgnoreCase(template))
                    .or(ST_TRANSSHIPMENT_ACT_POSITIONS.VEHICLE_NUMBER.likeIgnoreCase(template))
                    .or(routeNodes.NAME.likeIgnoreCase(template)));
        }
        if (searchCriteria.getOperation() != null) {
            condition = condition.and(ST_TRANSSHIPMENT_ACTS.OPERATION.eq(searchCriteria.getOperation().name()));
        }

        return condition;
    }
}
