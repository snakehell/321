package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;

import java.util.UUID;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.CONTRACT_REGISTRY_NUMBER;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.PORT_ID;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.PRODUCER_ID;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.PRODUCT_ID;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.VALIDITY_PERIOD_SINCE;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.VALIDITY_PERIOD_TILL;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

public class InspectorPermissionCondition {

    /**
     * Используется для проверки разрешений инспектора с актами,
     * метод разделен с первичными отгрузками, т.к различные подходы к формированию ограничения по дате.
     */
    public static Condition buildExistsTransshipmentInspectorPermissionCondition(
            Table<? extends Record> inspectorPermissions,
            CargoType cargoType,
            Field<UUID> destinationPoint,
            Field<UUID> mtr,
            Function<Field<UUID>, Condition> producerConditionBuilder,
            Function<Field<String>, Condition> contractConditionBuilder) {

        return buildExistsInspectorPermission(inspectorPermissions,
                buildInspectorPermissionCondition(
                        inspectorPermissions,
                        cargoType,
                        destinationPoint,
                        mtr,
                        producerConditionBuilder,
                        contractConditionBuilder,
                        buildTransshipmentActDateCondition(inspectorPermissions)));
    }

    /**
     * Используется для проверки разрешений инспектора с первичными отгрузками,
     * метод разделен с актами, т.к различные подходы к формированию ограничения по дате.
     */
    public static Condition buildExistsShipmentInspectorPermissionCondition(
            Table<? extends Record> inspectorPermissions,
            CargoType cargoType,
            Field<UUID> shipmentId,
            Field<UUID> destinationPoint,
            Field<UUID> mtr,
            Function<Field<UUID>, Condition> producerConditionBuilder,
            Function<Field<String>, Condition> contractConditionBuilder) {

        return buildExistsInspectorPermission(inspectorPermissions,
                buildInspectorPermissionCondition(
                        inspectorPermissions,
                        cargoType,
                        destinationPoint,
                        mtr,
                        producerConditionBuilder,
                        contractConditionBuilder,
                        buildPositionWithShipmentDateCondition(shipmentId, inspectorPermissions)));
    }

    private static Condition buildExistsInspectorPermission(Table<? extends Record> inspectorPermissions,
                                                            Condition condition) {
        return exists(buildInspectorTableExists(inspectorPermissions, condition))
                .or(notExists(buildInspectorTableExists(inspectorPermissions, noCondition())));
    }

    private static Select<? extends Record> buildInspectorTableExists(Table<? extends Record> inspectorPermissions,
                                                                      Condition condition) {
        return selectOne()
                .from(inspectorPermissions)
                .where(condition);
    }

    /**
     * В условии выбираются первичные отгрузки, у которых еще нет актов приема,
     * или дата акта приема попадает в интервал [Действительно с; Действительно по].
     */
    private static Condition buildPositionWithShipmentDateCondition(Field<UUID> shipmentId,
                                                                    Table<? extends Record> inspectorPermissions) {
        return exists(buildExistsPositionsWithShipments(shipmentId,
                    buildTransshipmentActDateCondition(inspectorPermissions)))
                .or(notExists(buildExistsPositionsWithShipments(shipmentId, noCondition())));
    }

    private static Select<? extends Record> buildExistsPositionsWithShipments(Field<UUID> shipmentId,
                                                                              Condition dateCondition) {
        return selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                        .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(shipmentId))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                        .and(dateCondition));
    }

    private static Condition buildTransshipmentActDateCondition(Table<? extends Record> inspectorPermissions) {
        return (inspectorPermissions.field(VALIDITY_PERIOD_TILL).isNotNull()
                .and(TRANSSHIPMENT_ACTS.DATE.between(inspectorPermissions.field(VALIDITY_PERIOD_SINCE),
                        inspectorPermissions.field(VALIDITY_PERIOD_TILL))))
                .or(inspectorPermissions.field(VALIDITY_PERIOD_TILL).isNull()
                        .and(TRANSSHIPMENT_ACTS.DATE.ge(inspectorPermissions.field(VALIDITY_PERIOD_SINCE))));
    }

    private static Condition buildInspectorPermissionCondition(
            Table<? extends Record> inspectorPermissions,
            CargoType cargoType,
            Field<UUID> destinationPoint,
            Field<UUID> mtr,
            Function<Field<UUID>, Condition> producerConditionBuilder,
            Function<Field<String>, Condition> contractConditionBuilder,
            Condition dateCondition) {

        Condition condition = inspectorPermissions.field(PORT_ID).eq(destinationPoint)
                .and(producerConditionBuilder.apply(inspectorPermissions.field(PRODUCER_ID)))
                .and(dateCondition);

        if (cargoType == CargoType.OIL_PRODUCT) {
            condition = condition.and((inspectorPermissions.field(PRODUCT_ID).isNotNull()
                    .and(mtr.eq(inspectorPermissions.field(PRODUCT_ID))))
                    .or(inspectorPermissions.field(PRODUCT_ID).isNull()))
                    .and(contractConditionBuilder.apply(inspectorPermissions.field(CONTRACT_REGISTRY_NUMBER)));
        }

        return condition;
    }
}
