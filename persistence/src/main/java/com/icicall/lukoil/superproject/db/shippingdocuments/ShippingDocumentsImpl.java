package com.icicall.lukoil.superproject.db.shippingdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocuments;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.ORDER_SERVICES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SERVICE_PAYMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentsImpl implements ShippingDocuments {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<ShippingDocument> find(ShippingDocumentSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select(SHIPPING_DOCUMENTS.asterisk())
                .from(SHIPPING_DOCUMENTS)
                .join(PLAN_BATCHES).on(SHIPPING_DOCUMENTS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .where(buildCondition(searchCriteria));

        return jooq.fetchOptional(query, ShippingDocument.class);
    }

    @Override
    public ShippingDocument get(UUID id) {
        return entityManager.find(ShippingDocument.class, id);
    }

    @Override
    @Transactional
    public ShippingDocument add(ShippingDocument shippingDocument) {
        return entityManager.merge(shippingDocument);
    }

    private Condition buildCondition(ShippingDocumentSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(SHIPPING_DOCUMENTS.EXTERNAL_CODE.equalIgnoreCase(searchCriteria.getCode()));
        }

        if (StringUtils.hasText(searchCriteria.getTransportationOrderNumber())) {
            condition = condition.and(
                    SHIPPING_DOCUMENTS.ORDER_NUMBER.equalIgnoreCase(searchCriteria.getTransportationOrderNumber()));
        }

        if (StringUtils.hasText(searchCriteria.getRouteTelegramNumber())) {
            condition = condition.and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER
                    .equalIgnoreCase(searchCriteria.getRouteTelegramNumber()));
        }

        if (searchCriteria.getRouteTelegramDate() != null) {
            condition = condition.and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE.eq(searchCriteria.getRouteTelegramDate()));
        }

        if (searchCriteria.getRouteTelegramPeriod() != null) {
            condition = condition.and(SHIPPING_DOCUMENTS.SHIPPING_PERIOD
                    .ge(searchCriteria.getRouteTelegramPeriod().atDay(1))
                    .and(SHIPPING_DOCUMENTS.SHIPPING_PERIOD.lt(
                            searchCriteria.getRouteTelegramPeriod().plusYears(1).atDay(1))));
        }

        if (searchCriteria.getPlanBatchId() != null) {
            condition = condition.and(SHIPPING_DOCUMENTS.PLAN_BATCH_ID.eq(searchCriteria.getPlanBatchId()));
        }

        if (StringUtils.hasText(searchCriteria.getPaymentAssignmentNumber())) {
            condition = condition.and(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER
                    .equalIgnoreCase(searchCriteria.getPaymentAssignmentNumber()));
        }

        if (searchCriteria.getDeleted() != null) {
            condition = condition.and(SHIPPING_DOCUMENTS.DELETED.eq(searchCriteria.getDeleted())
                    .and(PLAN_BATCHES.DELETED.eq(searchCriteria.getDeleted())));
        }

        return condition;
    }

    @Override
    @Transactional
    public void remove(ShippingDocument shippingDocument) {
        entityManager.remove(shippingDocument);
    }

    @Override
    public Optional<ShippingDocument> findShippingDocumentBy(@NonNull String servicePaymentId) {
        val query = jooq.create()
                .select(SHIPPING_DOCUMENTS.asterisk())
                .from(SHIPPING_DOCUMENTS)
                .join(ORDER_SERVICES).on(SHIPPING_DOCUMENTS.ID.eq(ORDER_SERVICES.SHIPPING_DOCUMENT_ID))
                .join(SERVICE_PAYMENTS).on(ORDER_SERVICES.ID.eq(SERVICE_PAYMENTS.ORDER_SERVICE_ID))
                .where(SERVICE_PAYMENTS.ID.cast(String.class).eq(servicePaymentId));
        return jooq.fetchOptional(query, ShippingDocument.class);
    }
}
