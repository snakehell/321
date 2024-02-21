package com.icicall.lukoil.superproject.application.tankers;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerReportDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerIntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerService {
    Tankers tankers;
    TankersReportQuery tankersReportQuery;
    TankerMapper mapper;
    IntegrationRequestService integrationRequestService;
    RequestedEntitiesFindQuery<Tanker> requestedEntitiesFindQuery;
    IntegrationResponseProcessableCheckQuery<Tanker> integrationResponseProcessableCheckQuery;

    @Transactional
    public Tanker save(TankerDto dto) {
        Tanker tanker = mapper.mapToEntity(dto);
        return tankers.add(tanker);
    }

    public List<TankerDto> getAll(@NonNull TankerSearchCriteria searchCriteria) {
        return tankers.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public List<TankerReportDto> getReport(@NonNull TankerSearchCriteria searchCriteria) {
        return tankersReportQuery.perform(searchCriteria);
    }

    public TankerDto get(Integer id) {
        return mapper.mapToDto(tankers.get(id));
    }

    @Transactional
    public void export(Collection<TankerDto> tankers) {
        integrationRequestService.post(DataFlow.TANKERS, tankers, TankerIntegrationRequestStatus::new);
    }

    public Collection<Tanker> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }

    public Optional<Tanker> find(TankerSearchCriteria searchCriteria) {
        return tankers.find(searchCriteria);
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }
}
