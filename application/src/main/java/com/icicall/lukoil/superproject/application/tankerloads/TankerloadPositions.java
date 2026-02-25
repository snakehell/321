package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import lombok.NonNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TankerloadPositions {
    TankerloadPosition add(TankerloadPosition tankerload);

    List<TankerloadPosition> getAll(@NonNull TankerloadPositionsSearchCriteria searchCriteria);

    Optional<TankerloadPosition> getSuitableTankerloadPosition(
            @NonNull TankerloadPositionsSearchCriteria searchCriteria);

    Optional<TankerloadPosition> findTankerloadPosition(@NonNull TransshipmentActDto transshipmentAct);

    Set<TankerloadPosition> getPositionsByTransshipmentAct(@NonNull UUID actId);

    boolean hasLinkedTransshipmentActPositions(@NonNull List<UUID> tankerloadPositionIds);

    Set<UUID> getTankerloadPositionIdsWithLinkedTransshipmentActPositions(@NonNull List<UUID> tankerloadPositionIds);

    /**
     * Находит подходящие ID позиций номинаций для автоматического привязывания новых позиций номинаций
     * к плановой партии из редактора ПП.
     *
     * @param searchCriteria критерии поиска подходящих позиций
     * @return Мапа, где ключ - ID номинации, значение - список DTO подходящих позиций
     */
    Map<UUID, List<TankerloadPositionDto>> findSuitableTankerloadPositionIdsForAutoBinding(
            @NonNull TankerloadPositionsSearchCriteria searchCriteria);
}
