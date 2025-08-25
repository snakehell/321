package com.icicall.lukoil.superproject.application.salesplaces;

import com.icicall.lukoil.superproject.application.salesplacessupplydirections.SalesPlacesSupplyDirectionsHasMatchQuery;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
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
public class SalesPlaceService {
    SalesPlaces salesPlaces;
    SalesPlacesForAddingToPlanBatchQuery salesPlacesForAddingToPlanBatchQuery;
    SalesPlacesSupplyDirectionsHasMatchQuery salesPlacesSupplyDirectionsHasMatchQuery;
    SalesPlacesMapper mapper;

    public Optional<SalesPlace> findByCode(String code) {
        return salesPlaces.findByCode(code);
    }

    public Optional<SalesPlaceDto> findDtoByCode(String code) {
        return salesPlaces.findByCode(code)
                .map(mapper::mapToDto);
    }

    @Transactional
    public SalesPlace save(SalesPlace entity) {
        return salesPlaces.save(entity);
    }

    @Transactional
    public SalesPlace save(SalesPlaceDto entity) {
        return salesPlaces.save(mapper.mapToEntity(entity));
    }

    public SalesPlaceDto get(UUID id) {
        return mapper.mapToDto(salesPlaces.get(id));
    }

    public List<SalesPlaceDto> getAll(@NonNull SalesPlaceSearchCriteria searchCriteria) {
        return salesPlaces.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<SalesPlaceDto> getAllSalesPlacesForAddingToPlanBatch(
            @NonNull SalesPlaceSearchCriteria searchCriteria) {
        return salesPlacesForAddingToPlanBatchQuery.perform(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public boolean isPresentInSalesPlacesSupplyDirections(@NonNull UUID salesPlaceId) {
        return salesPlacesSupplyDirectionsHasMatchQuery.perform(salesPlaceId);
    }
}
