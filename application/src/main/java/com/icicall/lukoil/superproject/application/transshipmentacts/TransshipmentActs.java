package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPositionCode;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentActPosition;
import lombok.NonNull;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TransshipmentActs {

    Collection<StTransshipmentAct> get(Collection<UUID> ids);

    TransshipmentAct get(UUID id);

    Collection<StTransshipmentActPosition> getPositions(Collection<UUID> ids);

    StTransshipmentActPosition getPosition(UUID id);

    StTransshipmentActPosition add(StTransshipmentActPosition position);

    TransshipmentAct add(TransshipmentAct transshipmentAct);

    TransshipmentActPosition add(TransshipmentActPosition transshipmentActPosition);

    TransshipmentActPositionCode add(TransshipmentActPositionCode transshipmentActPositionCode);

    Collection<TransshipmentAct> getActs(@NonNull TransshipmentActSearchCriteria searchCriteria);

    Collection<TransshipmentActPosition> getActPositions(@NonNull Collection<String> externalCodes,
                                                         @NonNull EntityCodeType entityCodeType);

    Optional<UUID> findTransshipmentActIdBy(@NonNull String positionCode, @NonNull EntityCodeType entityCodeType);

    List<TransshipmentAct> getActsByTankerloadPositionId(@NonNull UUID tankerloadPositionId);

    Optional<TransshipmentAct> find(@NonNull TransshipmentActSearchCriteria searchCriteria);

    boolean hasLinkedTransshipmentActPositions(@NonNull List<UUID> tankerloadPositionIds);

    void remove(@NonNull TransshipmentAct transshipmentAct);

    boolean hasEverBeenApproved(@NonNull UUID id);

    boolean isExists(TransshipmentActSearchCriteria searchCriteria);

    Collection<TransshipmentActPosition> getNextActsPositions(Set<UUID> actsIds);

    Collection<TransshipmentActPosition> getNextActsPositions(Collection<UUID> shipmentIds,
                                                              boolean transshipmentFromShipment);

    boolean oppositeActPositionsExist(Collection<UUID> shipmentIds, boolean transshipmentFromShipment);

    Collection<TransshipmentActPosition> getPositionsBy(UUID actTypeId,
                                                        UUID operationPointId,
                                                        List<Integer> planBatchesIds,
                                                        List<UUID> positionsIdsToExclude);

    BigDecimal getNextActsAmount(@NonNull UUID transshipmentActId);

    BigDecimal getNextActsAmount(@NonNull UUID transshipmentActId, UUID shipmentId);

    Collection<TransshipmentActDto> getTransshipmentActsWithNoShipmentAndSurplus(Collection<UUID> ids);

    void handleTransshipmentActPositionCode(@NonNull String positionId, String externalCode);
}
