package com.icicall.lukoil.superproject.application.requests;

import java.util.Collection;
import java.util.UUID;

public interface RequestedEntitiesFindQuery<T> {
    Collection<T> perform(UUID integrationRequestId);
}
