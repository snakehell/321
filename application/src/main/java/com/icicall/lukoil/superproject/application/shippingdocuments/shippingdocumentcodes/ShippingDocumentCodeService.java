package com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentcodes;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentCodeService {

    ShippingDocumentCodes shippingDocumentCodes;

    @Transactional
    public ShippingDocumentCode save(ShippingDocumentCode transportationOrderCode) {
        return shippingDocumentCodes.add(transportationOrderCode);
    }
}
