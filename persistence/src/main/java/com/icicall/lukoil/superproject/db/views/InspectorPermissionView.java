package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.db.tables.TransportHubUnits;
import org.jooq.CommonTableExpression;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.INSPECTOR_PERMISSIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORT_HUB_UNITS;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.select;

public class InspectorPermissionView {
    public static final Field<UUID> PORT_ID = field("port", UUID.class);
    public static final Field<UUID> PRODUCER_ID = field("producer_id", UUID.class);
    public static final Field<UUID> PRODUCT_ID = field("product_id", UUID.class);
    public static final Field<String> CONTRACT_REGISTRY_NUMBER = field("contract_number", String.class);
    public static final Field<LocalDate> VALIDITY_PERIOD_SINCE = field("validity_period_since", LocalDate.class);
    public static final Field<LocalDate> VALIDITY_PERIOD_TILL = field("validity_period_till", LocalDate.class);

    public static CommonTableExpression<? extends Record> buildInspectorPermissionCte(String userCompanyId,
                                                                                      CargoType cargoType) {
        final String inspectorPermissionName = "inspector_permissions_for_user";

        return name(inspectorPermissionName)
                .as(buildInspectorPermissionTable(userCompanyId, cargoType));
    }

    public static Select<? extends Record> buildInspectorPermissionTable(String userCompanyId,
                                                                         CargoType cargoType) {
        TransportHubUnits hubUnitsForPort = TRANSPORT_HUB_UNITS.as("hub_units_for_port");
        TransportHubUnits allHubUnitsWithCurrentHub = TRANSPORT_HUB_UNITS.as("all_hub_units_with_current_hub");

        return select(CONTRACTS.REGISTRY_NUMBER.as(CONTRACT_REGISTRY_NUMBER),
                INSPECTOR_PERMISSIONS.PRODUCER_ID.as(PRODUCER_ID),
                INSPECTOR_PERMISSIONS.PRODUCT_ID.as(PRODUCT_ID),
                INSPECTOR_PERMISSIONS.VALIDITY_PERIOD_SINCE.as(VALIDITY_PERIOD_SINCE),
                INSPECTOR_PERMISSIONS.VALIDITY_PERIOD_TILL.as(VALIDITY_PERIOD_TILL),
                coalesce(allHubUnitsWithCurrentHub.ROUTE_NODE_ID, INSPECTOR_PERMISSIONS.PORT_ID).as(PORT_ID))
                .from(INSPECTOR_PERMISSIONS)
                .join(COUNTERPARTIES)
                    .on(INSPECTOR_PERMISSIONS.INSPECTOR_ID.eq(COUNTERPARTIES.ID))
                .join(CONTRACTS)
                    .on(INSPECTOR_PERMISSIONS.CONTRACT_ID.eq(CONTRACTS.ID))
                .leftJoin(hubUnitsForPort)
                    .on(INSPECTOR_PERMISSIONS.PORT_ID.eq(hubUnitsForPort.ROUTE_NODE_ID))
                .leftJoin(allHubUnitsWithCurrentHub)
                    .on(hubUnitsForPort.TRANSPORT_HUB_ID.eq(allHubUnitsWithCurrentHub.TRANSPORT_HUB_ID)
                            .and(allHubUnitsWithCurrentHub.CARGO_TYPE.isNull()
                                    .or(allHubUnitsWithCurrentHub.CARGO_TYPE.eq(cargoType.name()))))
                .where(COUNTERPARTIES.CODE.eq(userCompanyId));
    }
}
