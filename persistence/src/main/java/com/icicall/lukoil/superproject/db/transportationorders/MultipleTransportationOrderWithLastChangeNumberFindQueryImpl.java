package com.icicall.lukoil.superproject.db.transportationorders;

import com.icicall.lukoil.superproject.application.transportationorders.MultipleTransportationOrderWithLastChangeNumberFindQuery;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.TransportationOrderTypeConverter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderType.MULTIPLE;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MultipleTransportationOrderWithLastChangeNumberFindQueryImpl
        implements MultipleTransportationOrderWithLastChangeNumberFindQuery {

    Jooq jooq;

    @Override
    public Optional<TransportationOrderDto> perform(@NonNull Integer outgoingNumber,
                                                    @NonNull UUID transportationContractId) {
        val transportationOrderTypeConverter = new TransportationOrderTypeConverter();

        var query = jooq.create()
                .select(TRANSPORTATION_ORDERS.CHANGE_NUMBER,
                        TRANSPORTATION_ORDERS.OUTGOING_NUMBER,
                        TRANSPORTATION_ORDERS.OUTGOING_NUMBER_DATE,
                        TRANSPORTATION_ORDERS.SHIPPING_PERIOD,
                        TRANSPORTATION_ORDERS.TRANSPORTATION_ORDER_TYPE)
                .from(TRANSPORTATION_ORDERS)
                .where(TRANSPORTATION_ORDERS.TRANSPORTATION_ORDER_TYPE.eq(MULTIPLE.name())
                        .and(TRANSPORTATION_ORDERS.TRANSPORTATION_CONTRACT_ID.eq(transportationContractId))
                        .and(TRANSPORTATION_ORDERS.OUTGOING_NUMBER.eq(outgoingNumber)))
                .orderBy(TRANSPORTATION_ORDERS.CHANGE_NUMBER.desc())
                .limit(1);

        return query.fetchOptional(r -> TransportationOrderDto.builder()
                .changeNumber(r.get(TRANSPORTATION_ORDERS.CHANGE_NUMBER))
                .outgoingNumber(r.get(TRANSPORTATION_ORDERS.OUTGOING_NUMBER))
                .outgoingNumberDate(r.get(TRANSPORTATION_ORDERS.OUTGOING_NUMBER_DATE))
                .shippingPeriod(YearMonth.from(r.get(TRANSPORTATION_ORDERS.SHIPPING_PERIOD)))
                .transportationOrderType(
                        r.get(TRANSPORTATION_ORDERS.TRANSPORTATION_ORDER_TYPE, transportationOrderTypeConverter))
                .build());
    }
}
