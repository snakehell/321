package com.icicall.lukoil.superproject.application.cargotypes;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoTypeService {
    UserCargoTypeRestrictionsQuery userCargoTypeRestrictionsQuery;

    public List<CargoType> getAvailableCargoTypes(@NotBlank String username) {
        return userCargoTypeRestrictionsQuery.perform(username);
    }
}
