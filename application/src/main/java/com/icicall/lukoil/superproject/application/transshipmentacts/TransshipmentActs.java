package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActNextStageAmount;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPositionCode;
import lombok.NonNull;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TransshipmentActs {

    TransshipmentAct get(UUID id);

    TransshipmentAct add(TransshipmentAct transshipmentAct);

    TransshipmentActPosition add(TransshipmentActPosition transshipmentActPosition);

    TransshipmentActPositionCode add(TransshipmentActPositionCode transshipmentActPositionCode);

    Collection<TransshipmentAct> getActs(@NonNull TransshipmentActSearchCriteria searchCriteria);

    List<DocumentInfo> getDocumentInfo(@NonNull TransshipmentActSearchCriteria searchCriteria);

    Collection<TransshipmentActPosition> getActPositions(@NonNull Collection<String> externalCodes,
                                                         @NonNull EntityCodeType entityCodeType);

    Collection<TransshipmentActPosition> getActPositions(@NonNull Collection<UUID> positionIds);

    Optional<UUID> findTransshipmentActIdBy(@NonNull String positionCode, @NonNull EntityCodeType entityCodeType);

    List<TransshipmentAct> getActsByTankerloadPositionId(@NonNull UUID tankerloadPositionId);

    Optional<TransshipmentAct> find(@NonNull TransshipmentActSearchCriteria searchCriteria);

    void remove(@NonNull TransshipmentAct transshipmentAct);

    boolean hasEverBeenApproved(@NonNull UUID id);

    boolean hasEverBeenIntegrated(@NonNull UUID id);

    boolean isExists(TransshipmentActSearchCriteria searchCriteria);

    Collection<TransshipmentActPosition> getNextActsPositions(Set<UUID> previousActsIds);

    Collection<TransshipmentActPosition> getNextActsPositions(Collection<UUID> shipmentIds,
                                                              boolean technicalTransshipmentShift);

    boolean oppositeActPositionsExist(Collection<UUID> shipmentIds, boolean technicalTransshipmentShift);

    Collection<TransshipmentActPosition> getPositionsBy(UUID actTypeId,
                                                        UUID operationPointId,
                                                        List<Integer> planBatchesIds,
                                                        List<UUID> positionsIdsToExclude);

    TransshipmentActNextStageAmount getNextStageAmounts(@NonNull UUID transshipmentActId, UUID shipmentId);

    TransshipmentActNextStageAmount getNextStageAmounts(@NonNull UUID transshipmentActId,
                                                        UUID excludedNextTransshipmentActId,
                                                        UUID shipmentId);

    Collection<TransshipmentActDto> getTransshipmentActsWithNoShipmentAndSurplus(Collection<UUID> ids);

    Collection<TransshipmentActDto> getActsWithDeletedShipments(@NonNull Collection<UUID> ids);

    void handleTransshipmentActPositionCode(@NonNull String positionId, String externalCode);

    boolean checkIfActFromRemoteTerminal(@NonNull UUID transshipmentActId);

    Collection<TransshipmentActDto> getInvalidTransportEventDates(@NonNull Collection<UUID> ids);

    Collection<UUID> getEverBeenIntegrated(@NonNull Collection<UUID> ids);
}
