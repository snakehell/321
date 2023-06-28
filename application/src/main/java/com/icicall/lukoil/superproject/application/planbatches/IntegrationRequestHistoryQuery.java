package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;

public interface IntegrationRequestHistoryQuery {

    default List<RequestHistory> perform(@NotBlank String requestEntityId) {
        return perform(requestEntityId, List.of(requestEntityId));
    }

    List<RequestHistory> perform(@NotBlank String requestEntityId,
                                 @NotNull Collection<String> responseEntityIds);
}
