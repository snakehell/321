package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActIntegrationReportQuery;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.db.Jooq;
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
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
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
                .where(MESSAGE_ENTITIES.ENTITY_ID.eq(cast(TRANSSHIPMENT_ACT_POSITIONS.ID, String.class)))
                .orderBy(OUTBOUND_MESSAGES.TIMESTAMP.desc())
                .limit(1)
                .asTable("lastMessageTable");

        OperationConverter operationConverter = new OperationConverter();

        return jooq.create()
                .select(TRANSSHIPMENT_ACTS.ID,
                    TRANSSHIPMENT_ACTS.NUMBER,
                    TRANSSHIPMENT_ACTS.DATE,
                    TRANSSHIPMENT_ACTS.OPERATION,
                    transshipmentPoint.NAME,
                    transshipmentPoint.CODE,
                    destinationPoint.NAME,
                    destinationPoint.CODE,
                    SHIPMENT_CONDITIONS.NAME,
                    TRANSSHIPMENT_ACT_POSITIONS.ID,
                    TRANSSHIPMENT_ACT_POSITIONS.EXTERNAL_CODE,
                    TRANSSHIPMENT_ACT_POSITIONS.ORDER_NUMBER,
                    MATERIAL_TECHNICAL_RESOURCES.NAME,
                    MATERIAL_TECHNICAL_RESOURCES.CODE,
                    TRANSSHIPMENT_ACT_POSITIONS.DELETED,
                    TRANSSHIPMENT_ACT_POSITIONS.VEHICLE_NUMBER,
                    TRANSSHIPMENT_ACT_POSITIONS.QUANTITY_NET,
                    UOMS.NAME,
                    TRANSSHIPMENT_ACT_POSITIONS.ROUTE_TELEGRAM_NUMBER,
                    TRANSSHIPMENT_ACT_POSITIONS.ROUTE_TELEGRAM_DATE,
                    TRANSSHIPMENT_ACT_POSITIONS.ACT_NUMBER_PREVIOUS,
                    TRANSSHIPMENT_ACT_POSITIONS.ACT_DATE_PREVIOUS,
                    TRANSSHIPMENT_ACT_POSITIONS.VEHICLE_NUMBER_PREVIOUS,
                    lastMessageJoin.field(MESSAGE_ID))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .leftJoin(transshipmentPoint).on(transshipmentPoint.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID))
                .leftJoin(destinationPoint).on(destinationPoint.ID.eq(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID))
                .leftJoin(SHIPMENT_CONDITIONS).on(SHIPMENT_CONDITIONS.ID.eq(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID))
                .leftJoin(MATERIAL_TECHNICAL_RESOURCES)
                    .on(MATERIAL_TECHNICAL_RESOURCES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.MATERIAL_ID))
                .leftJoin(UOMS).on(UOMS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID))
                .outerApply(lastMessageJoin)
                .where(buildCondition(searchCriteria, transshipmentPoint))
                .fetch(r -> {
                    TransshipmentActDto actDto = TransshipmentActDto.builder()
                            .id(r.get(TRANSSHIPMENT_ACTS.ID))
                            .number(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                            .date(r.get(TRANSSHIPMENT_ACTS.DATE))
                            .operation(r.get(TRANSSHIPMENT_ACTS.OPERATION, operationConverter))
                            .transshipmentPointName(buildName(r.get(transshipmentPoint.NAME),
                                    r.get(transshipmentPoint.CODE)))
                            .destinationPointName(buildName(r.get(destinationPoint.NAME), r.get(destinationPoint.CODE)))
                            .shipmentConditionName(r.get(SHIPMENT_CONDITIONS.NAME))
                            .build();
                    return TransshipmentActPositionDto.builder()
                            .act(actDto)
                            .id(r.get(TRANSSHIPMENT_ACT_POSITIONS.ID))
                            .externalCode(r.get(TRANSSHIPMENT_ACT_POSITIONS.EXTERNAL_CODE))
                            .order(r.get(TRANSSHIPMENT_ACT_POSITIONS.ORDER_NUMBER))
                            .materialName(buildName(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME),
                                    r.get(MATERIAL_TECHNICAL_RESOURCES.CODE)))
                            .deleted(r.get(TRANSSHIPMENT_ACT_POSITIONS.DELETED))
                            .vehicleNumber(r.get(TRANSSHIPMENT_ACT_POSITIONS.VEHICLE_NUMBER))
                            .quantityNet(r.get(TRANSSHIPMENT_ACT_POSITIONS.QUANTITY_NET))
                            .uomCode(r.get(UOMS.NAME))
                            .routeTelegramNumber(r.get(TRANSSHIPMENT_ACT_POSITIONS.ROUTE_TELEGRAM_NUMBER))
                            .routeTelegramDate(r.get(TRANSSHIPMENT_ACT_POSITIONS.ROUTE_TELEGRAM_DATE))
                            .actNumberPrevious(r.get(TRANSSHIPMENT_ACT_POSITIONS.ACT_NUMBER_PREVIOUS))
                            .actDatePrevious(r.get(TRANSSHIPMENT_ACT_POSITIONS.ACT_DATE_PREVIOUS))
                            .vehicleNumberPrevious(r.get(TRANSSHIPMENT_ACT_POSITIONS.VEHICLE_NUMBER_PREVIOUS))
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
            condition = condition.and(TRANSSHIPMENT_ACTS.NUMBER.likeIgnoreCase(template)
                    .or(TRANSSHIPMENT_ACT_POSITIONS.EXTERNAL_CODE.likeIgnoreCase(template))
                    .or(TRANSSHIPMENT_ACT_POSITIONS.ORDER_NUMBER.likeIgnoreCase(template))
                    .or(TRANSSHIPMENT_ACT_POSITIONS.VEHICLE_NUMBER.likeIgnoreCase(template))
                    .or(routeNodes.NAME.likeIgnoreCase(template)));
        }
        if (searchCriteria.getOperation() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.OPERATION.eq(searchCriteria.getOperation().name()));
        }

        return condition;
    }
}
