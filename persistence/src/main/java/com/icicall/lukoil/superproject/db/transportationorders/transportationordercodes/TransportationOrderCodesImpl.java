package com.icicall.lukoil.superproject.db.transportationorders.transportationordercodes;

import com.icicall.lukoil.superproject.application.transportationorders.transportationordercodes.TransportationOrderCodes;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderCodesImpl implements TransportationOrderCodes {

    EntityManager entityManager;

    @Override
    public TransportationOrderCode add(TransportationOrderCode transportationOrderCode) {
        return entityManager.merge(transportationOrderCode);
    }
}
