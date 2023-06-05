package com.icicall.lukoil.superproject.application.transportationorders.servicetypes;

import com.icicall.lukoil.superproject.domain.main.transportationorders.ServiceType;

import java.util.Optional;

public interface ServiceTypes {

    Optional<ServiceType> findByCode(String code);
}
