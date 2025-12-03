package com.icicall.lukoil.superproject.db.arrivalinfo;

import com.icicall.lukoil.superproject.application.arrivalinfo.ArrivalInfoContent;
import com.icicall.lukoil.superproject.application.arrivalinfo.ArrivalInfoForUpdateQuery;
import com.icicall.lukoil.superproject.application.arrivalinfo.ShipmentArrivalInfoContentImpl;
import com.icicall.lukoil.superproject.application.arrivalinfo.TransshipmentActArrivalInfoContentImpl;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.RAILWAY;
import static com.icicall.lukoil.superproject.db.Constants.SYSTEM_SENDER_S4CORP;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.domain.main.enums.SalesMarket.EXPORT;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArrivalInfoForUpdateQueryImpl implements ArrivalInfoForUpdateQuery {
    Jooq jooq;

    public List<ArrivalInfoContent> perform(@NonNull LocalDate waybillDate,
                                            @NonNull String waybillNumber,
                                            @NonNull String vehicleNumber) {

        List<ArrivalInfoContent> arrivalInfoContents = new ArrayList<>();
        DSLContext context = jooq.create();

        val queryShipments = context
                .select()
                .from(SHIPMENTS)
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .where(SHIPMENTS.SHIPMENT_DATE.eq(waybillDate)
                        .and(SHIPMENTS.WAYBILL_NUMBER.eq(waybillNumber))
                        .and(SHIPMENTS.VEHICLE_NUMBER.eq(vehicleNumber))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(RAILWAY))
                        .and(SHIPMENTS.SYSTEM_SENDER.eq(SYSTEM_SENDER_S4CORP)
                                .or(SHIPMENTS.SALES_MARKET.eq(EXPORT.name()))));

        val queryTransshipmentActs = context
                .select()
                .from(TRANSSHIPMENT_ACTS)
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .where(TRANSSHIPMENT_ACTS.DATE.eq(waybillDate)
                        .and(TRANSSHIPMENT_ACTS.NUMBER.eq(waybillNumber))
                        .and(TRANSSHIPMENT_ACTS.VEHICLE_NUMBER.eq(vehicleNumber))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(RAILWAY))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())));

        arrivalInfoContents.addAll(jooq.fetch(queryShipments, Shipment.class)
                .stream()
                .map(ShipmentArrivalInfoContentImpl::new)
                .toList());

        arrivalInfoContents.addAll(jooq.fetch(queryTransshipmentActs, TransshipmentAct.class)
                .stream()
                .map(TransshipmentActArrivalInfoContentImpl::new)
                .toList());

        return arrivalInfoContents;
    }
}
