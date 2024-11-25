package com.icicall.lukoil.superproject.application.tankers;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerNameByDateMatcher;
import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import com.icicall.lukoil.superproject.common.tankers.TankerReportDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerName;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TANKER_UPDATED;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerService {
    Tankers tankers;
    TankersReportQuery tankersReportQuery;
    TankerNamesWithUsesQuery tankerNamesWithUsesQuery;
    TankerMapper mapper;
    IntegrationRequestService integrationRequestService;
    RequestedEntitiesFindQuery<Tanker> requestedEntitiesFindQuery;
    IntegrationResponseProcessableCheckQuery<Tanker> integrationResponseProcessableCheckQuery;
    ApplicationEventPublisher eventPublisher;

    @Transactional
    public RequestResult<TankerDto> save(TankerDto tanker, String userFullName) {
        if (tanker.getId() != null) {
            List<UUID> usedTankerNamesIds = getUsedTankerNames(tanker.getId());
            List<UUID> tankerNamesIdsBeforeSaving = tanker.getTankerNames().stream()
                    .map(TankerNameDto::getId)
                    .collect(Collectors.toList());
            if (!tankerNamesIdsBeforeSaving.containsAll(usedTankerNamesIds)) {
                return RequestResult.buildFailureRequestResult(tanker, "attemptToDeleteUsedTankerName");
            }
        }

        tanker.setIntegrationVersion(Instant.now());
        Tanker saved = tankers.add(mapper.mapToEntity(tanker));
        eventPublisher.publishEvent(buildTankerUpdatedEvent(saved, userFullName));

        export(List.of(TankerDto.builder()
                .id(saved.getId())
                .integrationVersion(saved.getIntegrationVersion())
                .build()));

        return RequestResult.buildSuccessRequestResult(tanker);
    }

    private TankerUpdatedEvent buildTankerUpdatedEvent(Tanker tanker, String userFullName) {
        LocalDateTime now = LocalDateTime.now();

        var actualName = TankerNameByDateMatcher.findByDate(
                tanker.getTankerNames(), TankerName::getSinceDate, TankerName::getTillDate, now.toLocalDate())
                .map(TankerName::getEnglishName)
                .orElseThrow(() -> new NoSuchElementException("Tanker name not found by date: " + now.toLocalDate()));

        return TankerUpdatedEvent.builder()
                .notifyType(TANKER_UPDATED)
                .updateDateTime(DateUtils.getDateTimeFormatter().format(now))
                .userFullName(userFullName)
                .tankerName(actualName)
                .tankerId(String.valueOf(tanker.getId()))
                .imo(extractField(tanker.getImo(), String::valueOf))
                .mmsi(extractField(tanker.getMmsi(), String::valueOf))
                .build();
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

    public List<UUID> getUsedTankerNames(Integer tankerId) {
        return tankerNamesWithUsesQuery.perform(tankerId);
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

    //TODO: refactor
    public Optional<TankerDto> findDto(TankerSearchCriteria searchCriteria) {
        return tankers.find(searchCriteria)
                .map(mapper::mapToDto);
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }
}
