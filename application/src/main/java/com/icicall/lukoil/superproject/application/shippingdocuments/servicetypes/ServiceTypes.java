package com.icicall.lukoil.superproject.application.shippingdocuments.servicetypes;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServiceType;

import java.util.Optional;

public interface ServiceTypes {

    Optional<ServiceType> findByCode(String code);
}
