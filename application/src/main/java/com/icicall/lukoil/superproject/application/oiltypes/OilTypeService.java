package com.icicall.lukoil.superproject.application.oiltypes;

import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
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
public class OilTypeService {
    OilTypes oilTypes;

    public Optional<OilType> findByCode(String code) {
        return oilTypes.findByCode(code);
    }

    @Transactional
    public OilType save(OilType oilType) {
        return oilTypes.add(oilType);
    }
}
