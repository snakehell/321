package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.NonNull;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TankerloadPositions {
    TankerloadPosition add(TankerloadPosition tankerload);

    void remove(@NonNull UUID id);

    List<TankerloadPosition> getAll(@NonNull TankerloadPositionsSearchCriteria searchCriteria);

    Optional<TankerloadPosition> getSuitableTankerloadPosition(
            @NonNull TankerloadPositionsSearchCriteria searchCriteria);

    Optional<TankerloadPosition> findTankerloadPosition(@NonNull TransshipmentAct transshipmentAct);

    Set<TankerloadPosition> getPositionsByTransshipmentAct(@NonNull UUID actId);
}
