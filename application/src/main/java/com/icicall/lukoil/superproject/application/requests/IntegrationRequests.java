package com.icicall.lukoil.superproject.application.requests;

import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;

import java.util.UUID;

public interface IntegrationRequests {
    IntegrationRequest get(UUID id);

    IntegrationRequest add(IntegrationRequest integrationRequest);

    IntegrationRequestBody add(IntegrationRequestBody integrationRequestBody);

    IntegrationRequestStatus add(IntegrationRequestStatus integrationRequestStatus);

    IntegrationRequestResponse add(IntegrationRequestResponse response);
}
