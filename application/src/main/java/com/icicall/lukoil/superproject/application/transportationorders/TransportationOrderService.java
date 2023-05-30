package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderService {
    RequestedEntitiesFindQuery<TransportationOrder> requestedEntitiesFindQuery;

    public Collection<TransportationOrder> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }
}
