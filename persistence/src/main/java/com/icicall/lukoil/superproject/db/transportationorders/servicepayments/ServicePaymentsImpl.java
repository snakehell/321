package com.icicall.lukoil.superproject.db.transportationorders.servicepayments;

import com.icicall.lukoil.superproject.application.transportationorders.servicepayments.ServicePayments;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServicePaymentsImpl implements ServicePayments {
    EntityManager entityManager;

    @Override
    public ServicePayment get(UUID id) {
        return entityManager.find(ServicePayment.class, id);
    }

    @Override
    public ServicePayment add(ServicePayment servicePayment) {
        return entityManager.merge(servicePayment);
    }

    @Override
    public void remove(ServicePayment servicePayment) {
        entityManager.remove(servicePayment);
    }
}
