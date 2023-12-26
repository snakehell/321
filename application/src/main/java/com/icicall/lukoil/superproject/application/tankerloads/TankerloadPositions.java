package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import lombok.NonNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TankerloadPositions {
    TankerloadPosition add(TankerloadPosition tankerload);

    void remove(@NonNull UUID id);

    List<TankerloadPosition> getAll(@NonNull TankerloadPositionsSearchCriteria searchCriteria);

    Optional<TankerloadPosition> getSuitableTankerloadPosition(
            @NonNull TankerloadPositionsSearchCriteria searchCriteria);
}
