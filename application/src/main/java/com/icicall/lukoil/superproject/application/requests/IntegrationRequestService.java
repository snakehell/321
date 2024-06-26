package com.icicall.lukoil.superproject.application.requests;

import com.icicall.ideal.jobs.api.JobFactory;
import com.icicall.lukoil.superproject.common.integration.JobTypes;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestEntity;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;
import com.icicall.lukoil.superproject.utils.UsernameThreadCache;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IntegrationRequestService {
    IntegrationRequests integrationRequests;
    DataFlowMapper dataFlowMapper;
    JobFactory jobFactory;
    ApplicationContext applicationContext;

    public IntegrationRequest get(UUID id) {
        return integrationRequests.get(id);
    }

    @Transactional
    public void post(DataFlow dataFlow,
                     Collection<? extends ExportEntity> entities,
                     Supplier<IntegrationRequestStatus> integrationRequestStatusSupplier,
                     Duration delay) {
        IntegrationRequest integrationRequest = save(buildRequest(dataFlow, entities));
        post(integrationRequest, delay);

        entities.forEach(e -> {
            IntegrationRequestStatus integrationRequestStatus = integrationRequestStatusSupplier.get();
            integrationRequestStatus.setIntegrationRequestId(integrationRequest.getId());
            integrationRequestStatus.setStatus(IntegrationRequestStatus.Status.POSTED);
            integrationRequestStatus.setEntityId(e.getEntityId());

            save(integrationRequestStatus);
        });
    }

    @Transactional
    public void post(DataFlow dataFlow,
                     Collection<? extends ExportEntity> entities,
                     Supplier<IntegrationRequestStatus> integrationRequestStatusSupplier) {
        post(dataFlow, entities, integrationRequestStatusSupplier, null);
    }

    @Transactional
    public void post(DataFlow dataFlow,
                     ExportEntity entity,
                     Supplier<IntegrationRequestStatus> integrationRequestStatusSupplier) {
        post(dataFlow, List.of(entity), integrationRequestStatusSupplier, null);
    }

    @Transactional
    public void post(DataFlow dataFlow,
                     ExportEntity entity,
                     Supplier<IntegrationRequestStatus> integrationRequestStatusSupplier,
                     Duration delay) {
        post(dataFlow, List.of(entity), integrationRequestStatusSupplier, delay);
    }

    //TODO: refactor
    private void post(IntegrationRequest integrationRequest, Duration delay) {
        if (delay == null) {
            jobFactory.createJob(JobTypes.INTEGRATION_REQUEST, integrationRequest.getId());
        } else {
            jobFactory.createJob(JobTypes.INTEGRATION_REQUEST, integrationRequest.getId(), delay);
        }
    }

    private IntegrationRequest buildRequest(DataFlow dataFlow, Collection<? extends ExportEntity> entities) {
        IntegrationRequest integrationRequest = IntegrationRequest.outcome(dataFlowMapper.getEnum(dataFlow));

        UsernameThreadCache usernameHolder = applicationContext.getBean(UsernameThreadCache.class);
        integrationRequest.setUsername(usernameHolder.getUsername());

        Collection<IntegrationRequestEntity> integrationRequestEntities = entities.stream()
                .map(e -> new IntegrationRequestEntity(e.getEntityId(), e.getEntityIntegrationVersion()))
                .collect(Collectors.toList());
        integrationRequest.setEntities(integrationRequestEntities);

        return integrationRequest;
    }

    @Transactional
    public IntegrationRequest save(IntegrationRequest integrationRequest) {
        return integrationRequests.add(integrationRequest);
    }

    @Transactional
    public IntegrationRequestBody save(IntegrationRequestBody integrationRequestBody) {
        return integrationRequests.add(integrationRequestBody);
    }

    @Transactional
    public IntegrationRequestStatus save(IntegrationRequestStatus integrationRequestStatus) {
        return integrationRequests.add(integrationRequestStatus);
    }

    @Transactional
    public IntegrationRequestResponse save(IntegrationRequestResponse response) {
        return integrationRequests.add(response);
    }
}
