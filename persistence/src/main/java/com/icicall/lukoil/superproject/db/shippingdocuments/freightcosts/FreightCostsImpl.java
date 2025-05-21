package com.icicall.lukoil.superproject.db.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts.FreightCosts;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.FreightCost;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.FREIGHT_COSTS;
import static org.jooq.impl.DSL.inline;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FreightCostsImpl implements FreightCosts {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Collection<FreightCost> findBy(@NonNull UUID shippingDocumentId) {
        val query = jooq.create()
                .selectFrom(FREIGHT_COSTS)
                .where(FREIGHT_COSTS.SHIPPING_DOCUMENT_ID.eq(shippingDocumentId));
        return jooq.fetch(query, FreightCost.class);
    }

    @Override
    public Optional<FreightCost> findByServicePaymentId(@NonNull UUID servicePaymentId) {
        val query = jooq.create()
                .selectFrom(FREIGHT_COSTS)
                .where(FREIGHT_COSTS.SERVICE_PAYMENT_ID.eq(servicePaymentId));
        return jooq.fetchOptional(query, FreightCost.class);
    }

    @Override
    @Transactional
    public FreightCost add(FreightCost freightCost) {
        return entityManager.merge(freightCost);
    }

    @Override
    @Transactional
    public void remove(FreightCost freightCost) {
        entityManager.remove(freightCost);
    }

    @Override
    public boolean checkFreightCostsExternalLinkedDocumentsExist(UUID shippingDocumentId, boolean onlyHeaders) {
        val query = FreightCostsInfoView.checkFreightCostsExternalLinkedDocumentsExist(
                inline(shippingDocumentId), onlyHeaders);
        return jooq.create().fetchExists(query);
    }

    @Override
    public boolean isFreightCostsExists(@NonNull UUID shippingDocumentId) {
        val query = jooq.create()
                .selectFrom(FREIGHT_COSTS)
                .where(FREIGHT_COSTS.SHIPPING_DOCUMENT_ID.eq(shippingDocumentId));
        return jooq.create().fetchExists(query);
    }
}
