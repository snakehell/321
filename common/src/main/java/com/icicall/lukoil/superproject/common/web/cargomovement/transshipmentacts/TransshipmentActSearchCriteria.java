package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class TransshipmentActSearchCriteria {
    String number;
    Operation operation;
    CargoType cargoType;
    Collection<UUID> ids;
    Integer planBatchId;
    UUID tankerloadId;
    UUID tankerloadPositionId;
    UUID loadingInstructionId;
    Integer billOfLadingPlanNumber;
    ActionType actionType;
    LocalDate dateSince;
    LocalDate dateTill;
    LocalDate dateAfter;
    LocalDate dateBefore;
    UUID producerId;
    UUID actTypeId;
    UUID shipmentConditionId;
    Collection<UUID> shipmentIds;
    Collection<UUID> positionIds;
    UUID excludedTransshipmentActId;
    LocalDate actDate;
    Collection<UUID> transshipmentPointIds;
    List<ActionType> actionTypes;
    /**
     * Фильтр по отгрузке.
     */
    ShipmentFilter shipmentFilter;
    Collection<UUID> destinationPointIds;
    UUID materialId;
    /**
     * Признак необходимости поиска актов отгрузки, созданных на основе отгрузки (то есть у которых ActionType=Dispatch,
     * technicalTransshipmentShift=true), который является дополнением к указываемым actionTypes.
     */
    Boolean technicalTransshipmentShift;
    String username;
    Collection<UUID> previousActIds;
    @Singular
    Collection<String> customsCargoDeclarations;
    String vehicleNumber;
    @Builder.Default
    boolean onlyActive = false;
    ApprovalStatus approvalStatus;
    Boolean emptyVehicleNumber;
    Boolean emptyDestinationPoint;
    Integer tankerId;
    Integer tankerImo;
    Boolean emptyTanker;
    boolean restricted;
    TransshipmentActCreator creator;
    BigDecimal actAmount;

    public static class TransshipmentActSearchCriteriaBuilder {

        public TransshipmentActSearchCriteriaBuilder transshipmentPointId(UUID transshipmentPointId) {
            if (transshipmentPointId != null) {
                if (this.transshipmentPointIds == null) {
                    this.transshipmentPointIds = new ArrayList<>();
                }
                this.transshipmentPointIds.add(transshipmentPointId);
            }
            return this;
        }

        public TransshipmentActSearchCriteriaBuilder transshipmentPointIds(Collection<UUID> transshipmentPointIds) {
            if (transshipmentPointIds != null && !transshipmentPointIds.isEmpty()) {
                if (this.transshipmentPointIds == null) {
                    this.transshipmentPointIds = new ArrayList<>();
                }
                this.transshipmentPointIds.addAll(transshipmentPointIds);
            }
            return this;
        }
    }
}
