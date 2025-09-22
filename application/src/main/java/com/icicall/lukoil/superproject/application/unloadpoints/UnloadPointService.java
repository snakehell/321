package com.icicall.lukoil.superproject.application.unloadpoints;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointReportDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.unloadpoints.UnloadPoint;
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
public class UnloadPointService {
    UnloadPoints unloadPoints;
    UnloadPointReportsQuery unloadPointReportsQuery;
    UnloadPointMapper mapper;

    public List<UnloadPointDto> getAll(UnloadPointSearchCriteria searchCriteria) {
        return unloadPoints.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public UnloadPointDto get(@NonNull UUID id) {
        return mapper.mapToDto(unloadPoints.get(id));
    }

    @Transactional
    public UnloadPoint add(UnloadPointDto unloadPoint) {
        return unloadPoints.add(mapper.mapToEntity(unloadPoint));
    }

    public Optional<UnloadPointDto> findByDestination(String destination) {
        return unloadPoints.findByDestination(destination)
                .map(mapper::mapToDto);
    }

    @Transactional
    public UnloadPointDto ensure(UnloadPointDto unloadPoint) {
        return findByDestination(unloadPoint.getDestination())
                .orElseGet(() -> mapper.mapToDto(add(unloadPoint)));
    }

    public List<UnloadPointReportDto> getReports(@NonNull UnloadPointSearchCriteria searchCriteria) {
        return unloadPointReportsQuery.perform(searchCriteria);
    }

    @Transactional
    public RequestResult<UnloadPointDto> save(@NonNull UnloadPointDto unloadPoint) {
        if (unloadPoints.isDestinationExists(unloadPoint.getId(), unloadPoint.getDestination())) {
            return RequestResult.buildFailureRequestResult(unloadPoint, "enteredDestinationAlreadyExists");
        }

        add(unloadPoint);

        return RequestResult.buildSuccessRequestResult(unloadPoint);
    }

    @Transactional
    public RequestResult<UnloadPointDto> remove(@NonNull UUID id) {
        if (unloadPoints.hasLinkedDocuments(id)) {
            return RequestResult.buildFailureRequestResult("unableToDeleteRecordThereAreRelatedDocuments");
        }
        unloadPoints.remove(id);

        return RequestResult.buildSuccessRequestResult();
    }
}
