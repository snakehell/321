package com.icicall.lukoil.superproject.application.transportationorders.servicetypes;

import com.icicall.lukoil.superproject.domain.main.transportationorders.ServiceType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServiceTypeService {
    ServiceTypes serviceTypes;

    public Optional<ServiceType> findByCode(String code) {
        return serviceTypes.findByCode(code);
    }
}
