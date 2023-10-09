package com.icicall.lukoil.superproject.application.requests;

import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;

public interface IntegrationRequestHistoryQuery<T> {

    default List<RequestHistory> perform(@NotBlank String requestEntityId, @NotNull DataFlow dataFlow) {
        return perform(requestEntityId, List.of(requestEntityId), dataFlow);
    }

    List<RequestHistory> perform(@NotBlank String requestEntityId,
                                 @NotNull Collection<String> responseEntityIds,
                                 @NotNull DataFlow dataFlow);
}
