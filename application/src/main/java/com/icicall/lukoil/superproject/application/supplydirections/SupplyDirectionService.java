package com.icicall.lukoil.superproject.application.supplydirections;

import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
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
public class SupplyDirectionService {
    SupplyDirections supplyDirections;

    public Optional<SupplyDirection> findByCode(String code) {
        return supplyDirections.findByCode(code);
    }

    @Transactional
    public SupplyDirection save(SupplyDirection supplyDirection) {
        return supplyDirections.add(supplyDirection);
    }
}
