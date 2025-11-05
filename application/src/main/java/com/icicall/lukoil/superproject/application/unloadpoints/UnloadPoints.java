package com.icicall.lukoil.superproject.application.unloadpoints;

import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.unloadpoints.UnloadPoint;
import lombok.NonNull;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface UnloadPoints {
    List<UnloadPoint> getAll(UnloadPointSearchCriteria searchCriteria);

    UnloadPoint add(UnloadPoint unloadPoint);

    Optional<UnloadPoint> findByDestination(@NonNull String destination);

    UnloadPoint get(@NonNull UUID id);

    void remove(@NonNull UUID id);

    boolean isDestinationExists(@NonNull UUID excludedId, @NotBlank String destination);

    boolean hasLinkedDocuments(@NonNull UUID id);

    boolean isAnyUnloadPointInactive(@NonNull Set<UUID> ids);
}
