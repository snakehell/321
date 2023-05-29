package com.icicall.lukoil.superproject.db.transportationorders;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrders;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tables.TransportationOrders.TRANSPORTATION_ORDERS;
import static org.jooq.impl.DSL.max;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrdersImpl implements TransportationOrders {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    @Transactional
    public TransportationOrder add(TransportationOrder transportationOrder) {
        return entityManager.merge(transportationOrder);
    }

    @Override
    public int getNextSerialNumber(@NonNull UUID transportationContractId) {
        var maxSerialNumberField = max(TRANSPORTATION_ORDERS.SERIAL_NUMBER).as("max_serial_number");

        var query = jooq.create()
                .select(maxSerialNumberField)
                .from(TRANSPORTATION_ORDERS)
                .where(TRANSPORTATION_ORDERS.TRANSPORTATION_CONTRACT_ID.eq(transportationContractId));

        int defaultSerialNumber = 1;
        int maxSerialNumber = query.fetchOptional(r -> r.get(maxSerialNumberField))
                .map(maxSerialNumberr -> ++maxSerialNumberr)
                .orElse(defaultSerialNumber);

        return maxSerialNumber;
    }
}
