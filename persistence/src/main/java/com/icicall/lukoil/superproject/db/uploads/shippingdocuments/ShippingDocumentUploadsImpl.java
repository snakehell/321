package com.icicall.lukoil.superproject.db.uploads.shippingdocuments;

import com.icicall.lukoil.superproject.application.uploads.shippingdocuments.ShippingDocumentUploads;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentUpload;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_UPLOADS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentUploadsImpl implements ShippingDocumentUploads {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<ShippingDocumentUpload> find(@NonNull String paymentAssignmentNumber) {
        val query = jooq.create()
                .selectFrom(SHIPPING_DOCUMENT_UPLOADS)
                .where(SHIPPING_DOCUMENT_UPLOADS.PAYMENT_ASSIGNMENT_NUMBER.equalIgnoreCase(paymentAssignmentNumber));
        return jooq.fetchOptional(query, ShippingDocumentUpload.class);
    }

    @Override
    @Transactional
    public ShippingDocumentUpload add(@NonNull ShippingDocumentUpload shippingDocumentUpload) {
        return entityManager.merge(shippingDocumentUpload);
    }
}
