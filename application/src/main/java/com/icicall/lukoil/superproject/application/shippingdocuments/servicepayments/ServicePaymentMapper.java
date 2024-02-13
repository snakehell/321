package com.icicall.lukoil.superproject.application.shippingdocuments.servicepayments;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.currencies.CurrencyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ServicePaymentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

import static com.icicall.lukoil.superproject.application.shippingdocuments.servicepayments.ServicePaymentMapper.MethodNames.EXTRACT_RELATED_SERVICE_PAYMENT;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        CurrencyMapper.class
})
public abstract class ServicePaymentMapper implements DtoMapper<ServicePayment, ServicePaymentDto> {

    @Override
    @Mapping(target = "relatedServicePaymentId",
            source = "relatedServicePayment",
            qualifiedByName = EXTRACT_RELATED_SERVICE_PAYMENT)
    public abstract ServicePaymentDto mapToDto(ServicePayment entity);

    @Named(EXTRACT_RELATED_SERVICE_PAYMENT)
    UUID extractRelatedServicePayment(ServicePayment relatedServicePayment) {
        if (relatedServicePayment != null) {
            return relatedServicePayment.getId();
        }

        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String EXTRACT_RELATED_SERVICE_PAYMENT = "extractRelatedServicePayment";
    }
}
