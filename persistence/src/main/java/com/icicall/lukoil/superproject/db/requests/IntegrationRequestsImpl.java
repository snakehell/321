package com.icicall.lukoil.superproject.db.requests;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequests;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IntegrationRequestsImpl implements IntegrationRequests {
    EntityManager entityManager;

    @Override
    public IntegrationRequest get(UUID id) {
        return entityManager.find(IntegrationRequest.class, id);
    }

    @Override
    @Transactional
    public IntegrationRequest add(IntegrationRequest integrationRequest) {
        return entityManager.merge(integrationRequest);
    }

    @Override
    @Transactional
    public IntegrationRequestBody add(IntegrationRequestBody integrationRequestBody) {
        return entityManager.merge(integrationRequestBody);
    }

    @Override
    @Transactional
    public IntegrationRequestStatus add(IntegrationRequestStatus integrationRequestStatus) {
        return entityManager.merge(integrationRequestStatus);
    }

    @Override
    @Transactional
    public IntegrationRequestResponse add(IntegrationRequestResponse response) {
        return entityManager.merge(response);
    }
}
