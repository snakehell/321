package com.icicall.lukoil.superproject.db.inspectorpermissions;

import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissions;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.inspectorpermissions.InspectorPermission;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.INSPECTOR_PERMISSIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.CONTRACT_REGISTRY_NUMBER;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.PORT_ID;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.PRODUCER_ID;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.PRODUCT_ID;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.VALIDITY_PERIOD_SINCE;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.VALIDITY_PERIOD_TILL;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.buildInspectorPermissionTable;
import static java.util.stream.Collectors.groupingBy;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectFrom;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InspectorPermissionsImpl implements InspectorPermissions {

    Jooq jooq;
    EntityManager entityManager;

    @Override
    public List<InspectorPermission> getAll(@NonNull InspectorPermissionsSearchCriteria searchCriteria) {
        var query = jooq.create()
                .selectFrom(INSPECTOR_PERMISSIONS)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, InspectorPermission.class);
    }

    private Condition buildCondition(@NonNull InspectorPermissionsSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getValidityPeriodSince() != null) {
            condition = condition.and(INSPECTOR_PERMISSIONS.VALIDITY_PERIOD_TILL.isNull()
                    .or(INSPECTOR_PERMISSIONS.VALIDITY_PERIOD_TILL.ge(searchCriteria.getValidityPeriodSince())));
        }

        if (searchCriteria.getValidityPeriodTill() != null) {
            condition = condition
                    .and(INSPECTOR_PERMISSIONS.VALIDITY_PERIOD_SINCE.le(searchCriteria.getValidityPeriodTill()));
        }

        if (searchCriteria.getInspectorId() != null) {
            condition = condition.and(INSPECTOR_PERMISSIONS.INSPECTOR_ID.eq(searchCriteria.getInspectorId()));
        }

        if (searchCriteria.getProducerId() != null) {
            condition = condition.and(INSPECTOR_PERMISSIONS.PRODUCER_ID.eq(searchCriteria.getProducerId()));
        }

        if (searchCriteria.getPortId() != null) {
            condition = condition.and(INSPECTOR_PERMISSIONS.PORT_ID.eq(searchCriteria.getPortId()));
        }

        if (searchCriteria.getContractId() != null) {
            condition = condition.and(INSPECTOR_PERMISSIONS.CONTRACT_ID.eq(searchCriteria.getContractId()));
        }

        return condition;
    }

    @Override
    public InspectorPermission get(@NonNull UUID id) {
        return entityManager.find(InspectorPermission.class, id);
    }

    @Override
    public boolean isExistsSimilarPermissions(
            @NonNull InspectorPermissionsSearchCriteria searchCriteria) {
        val query = selectFrom(INSPECTOR_PERMISSIONS)
                .where(buildFindSamePermissionsCondition(searchCriteria));

        return jooq.create().fetchExists(query);
    }

    private Condition buildFindSamePermissionsCondition(@NonNull InspectorPermissionsSearchCriteria searchCriteria) {
        Condition condition = INSPECTOR_PERMISSIONS.INSPECTOR_ID.eq(searchCriteria.getInspectorId())
                .and(INSPECTOR_PERMISSIONS.PRODUCER_ID.eq(searchCriteria.getProducerId()))
                .and(INSPECTOR_PERMISSIONS.CONTRACT_ID.eq(searchCriteria.getContractId()))
                .and(INSPECTOR_PERMISSIONS.PORT_ID.eq(searchCriteria.getPortId()))
                .and(buildSamePeriodCondition(searchCriteria));

        if (searchCriteria.getPermissionsIdExclude() != null) {
            condition = condition.and(INSPECTOR_PERMISSIONS.ID.ne(searchCriteria.getPermissionsIdExclude()));
        }

        if (searchCriteria.getProductId() != null) {
            condition = condition.and(INSPECTOR_PERMISSIONS.PRODUCT_ID.eq(searchCriteria.getProductId()));
        } else {
            condition = condition.and(INSPECTOR_PERMISSIONS.PRODUCT_ID.isNull());
        }

        return condition;
    }

    private Condition buildSamePeriodCondition(@NonNull InspectorPermissionsSearchCriteria searchCriteria) {
        Condition condition = INSPECTOR_PERMISSIONS.VALIDITY_PERIOD_SINCE.lt(searchCriteria.getValidityPeriodSince())
                .and(INSPECTOR_PERMISSIONS.VALIDITY_PERIOD_TILL.isNull()
                        .or(INSPECTOR_PERMISSIONS.VALIDITY_PERIOD_TILL.ge(searchCriteria.getValidityPeriodSince())));

        condition = condition.or(searchCriteria.getValidityPeriodTill() == null
                ? INSPECTOR_PERMISSIONS.VALIDITY_PERIOD_SINCE.ge(searchCriteria.getValidityPeriodSince())
                : INSPECTOR_PERMISSIONS.VALIDITY_PERIOD_SINCE
                    .between(searchCriteria.getValidityPeriodSince(), searchCriteria.getValidityPeriodTill()));

        return condition;
    }

    /**
     * Метод проверяет возможно ли создать акт с учетом разрешений инспектора,
     * для этого пытаемся найти разрешения инспектора с помощью полей переданного акта.
     */
    @Override
    public boolean isActMatchForPermissions(@NonNull TransshipmentAct act,
                                            @NonNull String userCompanyId,
                                            @NonNull CargoType cargoType) {
        Field<Boolean> matchAct = field("match_act", Boolean.class);

        val inspectorTable = buildInspectorPermissionTable(userCompanyId, cargoType);

        return jooq.create().select(field(notExists(selectOne()
                            .from(INSPECTOR_PERMISSIONS)
                            .join(COUNTERPARTIES)
                                .on(INSPECTOR_PERMISSIONS.INSPECTOR_ID.eq(COUNTERPARTIES.ID))
                            .where(COUNTERPARTIES.CODE.eq(userCompanyId)))
                        .or(exists(selectOne()
                                .from(inspectorTable)
                                .where(buildActPermissionCondition(act, inspectorTable))))).as(matchAct))
                .fetchOne(matchAct);
    }

    private Condition buildActPermissionCondition(@NonNull TransshipmentAct act,
                                                  Select<? extends Record> inspectorTable) {
        List<UUID> producersId = new ArrayList<>();
        List<UUID> shipments = new ArrayList<>();

        fillProducersAndContractNumbers(act, producersId, shipments);

        Condition condition = inspectorTable.field(PORT_ID)
                    .eq(extractField(act.getDestinationPoint(), RouteNode::getId))
                .and(inspectorTable.field(PRODUCER_ID).in(producersId))
                .and(inspectorTable.field(VALIDITY_PERIOD_SINCE).le(act.getDate())
                        .and(inspectorTable.field(VALIDITY_PERIOD_TILL).isNull()
                                .or(inspectorTable.field(VALIDITY_PERIOD_TILL).ge(act.getDate()))));

        if (act.getCargoType() == com.icicall.lukoil.superproject.domain.main.enums.CargoType.OIL_PRODUCT) {
            condition = condition.and(inspectorTable.field(PRODUCT_ID).eq(act.getMaterial().getId())
                            .or(inspectorTable.field(PRODUCT_ID).isNull()))
                    .and(exists(selectOne()
                            .from(SHIPMENTS)
                            .where(SHIPMENTS.ID.in(shipments)
                                    .and(SHIPMENTS.CONTRACT_NUMBER
                                            .eq(inspectorTable.field(CONTRACT_REGISTRY_NUMBER))))));
        }

        return condition;
    }

    /**
     * Метод заполняет списки id производителя и отгрузок из позиций переданного акта
     * для последующего поиска разрешения инспекторов с производителем и контрактом из заполненных списков.
     */
    private void fillProducersAndContractNumbers(TransshipmentAct act, List<UUID> producersId, List<UUID> shipments) {
        act.getPositions()
                .stream()
                .collect(groupingBy(pos -> new GroupForProducer(pos.getShipment(),
                        pos.getPlanBatch(),
                        pos.getInventoryPositionSurplus())))
                .forEach((k, v) -> {
                    if (k.getShipment() != null) {
                        shipments.add(k.getShipment().getId());
                        producersId.add(k.getShipment().getRefinery().getId());
                        return;
                    }

                    if (k.getPlanBatch() != null && k.getPlanBatch().getProducer() != null) {
                        producersId.add(k.getPlanBatch().getProducer().getId());
                        return;
                    }

                    if (k.getInventoryPosition() != null) {
                        producersId.add(k.getInventoryPosition().getRefinery().getId());
                    }
                });
    }

    @Override
    @Transactional
    public void add(InspectorPermission inspectorPermission) {
        entityManager.merge(inspectorPermission);
    }

    @Override
    @Transactional
    public void remove(InspectorPermission inspectorPermission) {
        entityManager.remove(inspectorPermission);
    }

    @Value
    private static class GroupForProducer {
        Shipment shipment;
        PlanBatch planBatch;
        InventoryPosition inventoryPosition;
    }
}
