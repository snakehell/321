package com.icicall.lukoil.superproject.application.requests;

import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;

public interface IntegrationResponseProcessableCheckQuery<T> {

    boolean perform(@NotNull IntegrationRequest integrationRequest,
                    @NotBlank String answeredEntityId,
                    @NotNull Instant messageTimestamp);
}
