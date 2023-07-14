package com.icicall.lukoil.superproject.application.salesplaces;

import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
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
public class SalesPlaceService {
    SalesPlaces salesPlaces;

    public Optional<SalesPlace> findByCode(String code) {
        return salesPlaces.findByCode(code);
    }

    @Transactional
    public SalesPlace save(SalesPlace entity) {
        return salesPlaces.save(entity);
    }
}
