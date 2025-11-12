package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.InventoryPositionsFindQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ROUTE_NODE_ID;
import static com.icicall.lukoil.superproject.db.views.RouteNodesViews.getRouteNodesAvailableInTransportHub;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.withRecursive;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryPositionsFindQueryImpl implements InventoryPositionsFindQuery {

    Jooq jooq;

    @Override
    public List<InventoryPositionDataDto> perform(@NonNull InventorySearchCriteria searchCriteria) {
        var query = jooq.create()
                .select(INVENTORIES.ID,
                        INVENTORIES.NUMBER,
                        INVENTORIES.DATE,
                        INVENTORY_POSITIONS.ID,
                        INVENTORY_POSITIONS.NUMBER,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME,
                        CONTRACTS.FULL_NUMBER,
                        INVENTORY_POSITIONS.QUANTITY)
                .from(INVENTORIES)
                .join(INVENTORY_POSITIONS).on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                .join(ROUTE_NODES).on(ROUTE_NODES.ID.eq(INVENTORIES.TRANSSHIPMENT_POINT_ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                .on(MATERIAL_TECHNICAL_RESOURCES.ID.eq(INVENTORY_POSITIONS.MATERIAL_ID))
                .join(CONTRACTS).on(CONTRACTS.ID.eq(INVENTORY_POSITIONS.SALES_CONTRACT_ID))
                .where(buildCondition(searchCriteria));

        return query.fetch(row -> InventoryPositionDataDto.builder()
                .inventoryId(row.get(INVENTORIES.ID))
                .inventoryNumber(row.get(INVENTORIES.NUMBER))
                .inventoryDate(row.get(INVENTORIES.DATE))
                .inventoryPositionId(row.get(INVENTORY_POSITIONS.ID))
                .positionNumber(row.get(INVENTORY_POSITIONS.NUMBER))
                .material(new NameHolder(
                        row.get(MATERIAL_TECHNICAL_RESOURCES.NAME),
                        row.get(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME)))
                .salesContractFullNumber(row.get(CONTRACTS.FULL_NUMBER))
                .amount(row.get(INVENTORY_POSITIONS.QUANTITY))
                .build());
    }

    private Condition buildCondition(InventorySearchCriteria searchCriteria) {
        Condition condition = INVENTORY_POSITIONS.DELETED.isFalse();

        if (searchCriteria.isRestricted()) {
            val mtrRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    MATERIAL_TECHNICAL_RESOURCES.ID,
                    UUID.class,
                    UserRestrictionType.PRODUCT);

            val producerRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    INVENTORY_POSITIONS.REFINERY_ID,
                    UUID.class,
                    UserRestrictionType.PRODUCER);

            condition = condition.and(mtrRestriction).and(producerRestriction);
        }

        if (!StringUtils.isBlank(searchCriteria.getNumberTemplate())) {
            val numberPattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getNumberTemplate().strip());

            condition = condition.and(INVENTORIES.NUMBER.likeIgnoreCase(numberPattern));
        }

        if (searchCriteria.getTransshipmentPointId() != null) {
            val availableRouteNodes = getRouteNodesAvailableInTransportHub(
                    searchCriteria.getTransshipmentPointId(), CargoType.OIL_PRODUCT);
            val inventory = INVENTORIES.as("inventory");

            condition = condition.and(exists(
                    withRecursive(availableRouteNodes)
                            .selectOne()
                            .from(inventory)
                            .join(availableRouteNodes)
                                .on(availableRouteNodes.field(ROUTE_NODE_ID).eq(inventory.TRANSSHIPMENT_POINT_ID))
                            .where(inventory.ID.eq(INVENTORIES.ID))));
        }

        if (!StringUtils.isBlank(searchCriteria.getTransshipmentPointTemplate())) {
            val transshipmentPointPattern =
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getTransshipmentPointTemplate().strip());

            condition = condition.and(ROUTE_NODES.NAME.likeIgnoreCase(transshipmentPointPattern)
                    .or(ROUTE_NODES.KNOTE.likeIgnoreCase(transshipmentPointPattern))
                    .or(ROUTE_NODES.ENGLISH_NAME.likeIgnoreCase(transshipmentPointPattern)));
        }

        if (searchCriteria.getMaterialTechnicalResourceId() != null) {
            condition = condition.and(MATERIAL_TECHNICAL_RESOURCES.ID
                    .eq(searchCriteria.getMaterialTechnicalResourceId()));
        }

        if (!StringUtils.isBlank(searchCriteria.getMaterialTechnicalResourceTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(
                    searchCriteria.getMaterialTechnicalResourceTemplate().strip());

            condition = condition.and(MATERIAL_TECHNICAL_RESOURCES.NAME.likeIgnoreCase(pattern)
                    .or(MATERIAL_TECHNICAL_RESOURCES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getSinceDate() != null) {
            condition = condition.and(INVENTORIES.DATE.ge(searchCriteria.getSinceDate()));
        }

        if (searchCriteria.getTillDate() != null) {
            condition = condition.and(INVENTORIES.DATE.le(searchCriteria.getTillDate()));
        }

        if (searchCriteria.getShortageIndicator() != null) {
            condition = Boolean.TRUE.equals(searchCriteria.getShortageIndicator())
                    ? condition.and(INVENTORY_POSITIONS.SHORTAGE_INDICATOR.isTrue())
                    : condition.and(INVENTORY_POSITIONS.SHORTAGE_INDICATOR.isFalse());
        }

        return condition;
    }
}
