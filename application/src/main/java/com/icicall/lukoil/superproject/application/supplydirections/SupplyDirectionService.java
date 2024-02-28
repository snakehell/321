package com.icicall.lukoil.superproject.application.supplydirections;

import com.icicall.lukoil.superproject.application.salesplacessupplydirections.SalesPlacesSupplyDirectionsHasMatchQuery;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyDirectionService {
    SupplyDirections supplyDirections;
    SalesPlacesSupplyDirectionsHasMatchQuery salesPlacesSupplyDirectionsHasMatchQuery;
    SupplyDirectionMapper mapper;

    public Optional<SupplyDirection> findByCode(String code) {
        return supplyDirections.findByCode(code);
    }

    @Transactional
    public SupplyDirection save(SupplyDirection supplyDirection) {
        return supplyDirections.add(supplyDirection);
    }

    public List<SupplyDirectionDto> getAll(@NonNull SupplyDirectionSearchCriteria searchCriteria) {
        return supplyDirections.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public SupplyDirectionDto get(UUID id) {
        return mapper.mapToDto(supplyDirections.get(id));
    }

    public boolean isPresentInSalesPlacesSupplyDirections(@NonNull UUID supplyDirectionId) {
        return salesPlacesSupplyDirectionsHasMatchQuery.perform(supplyDirectionId);
    }
}
