package com.icicall.lukoil.superproject.db.shippingdocuments.transportationordercodes;

import com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentcodes.ShippingDocumentCodes;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentCode;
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
public class ShippingDocumentCodesImpl implements ShippingDocumentCodes {

    EntityManager entityManager;

    @Override
    public ShippingDocumentCode add(ShippingDocumentCode shippingDocumentCode) {
        return entityManager.merge(shippingDocumentCode);
    }
}
