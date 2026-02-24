package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.enums.PaymentOrderStatus;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class PlanBatchSearchCriteria {
    List<Integer> ids;
    String username;
    String template;
    CargoType cargoType;
    List<CargoType> cargoTypes;
    String cargoNameTemplate;
    List<PlanBatchType> planBatchTypes;
    MaterialTechnicalResourceNodeDto mtrNode;
    OilTypeDto oilType;
    Collection<UUID> producerIds;
    Collection<UUID> buyerIds;
    String producerNameTemplate;
    SupplyDirectionDto supplyDirection;
    String supplyDirectionNameTemplate;
    ShippingPeriodType shippingPeriodType;
    YearMonth shippingPeriod;
    YearMonth shippingMonthSince;
    YearMonth shippingMonthTill;
    ContractDto purchaseContract;
    ContractDto salesContract;
    ShipmentConditionDto shipmentCondition;
    Collection<UUID> salesPlacesIds;
    String enlargedDirectionNameTemplate;
    String salesPlaceNameTemplate;
    List<TransferStatus> transferStatuses;
    List<BusinessOperationDto> businessOperations;
    List<UUID> resourceOwnerIds;
    CounterpartyDto resourceOwner;
    Collection<UUID> departurePointIds;
    Boolean headLossCalculated;
    boolean parentless;
    SubsoilTractDto subsoilTract;
    Boolean subsoilTractsIncluded;
    Market market;
    PaymentOrderStatus paymentOrderStatus;
    boolean showDeleted;
    String executive;
    String nominationPosition;
    List<TransferStatus> paymentAssignmentTransferStatuses;
    List<TransferStatus> routeTelegramTransferStatuses;
    ReadinessStatus readinessStatus;
    boolean emptyTransportationOrder;
    boolean restricted;
    Collection<Integer> tankerIds;

    public static class PlanBatchSearchCriteriaBuilder {

        public PlanBatchSearchCriteriaBuilder salesPlacesId(UUID salesPlaceId) {
            if (salesPlaceId != null) {
                if (this.salesPlacesIds == null) {
                    this.salesPlacesIds = new ArrayList<>();
                }
                this.salesPlacesIds.add(salesPlaceId);
            }
            return this;
        }

        public PlanBatchSearchCriteriaBuilder salesPlacesIds(Collection<UUID> salesPlacesIds) {
            if (salesPlacesIds != null && !salesPlacesIds.isEmpty()) {
                if (this.salesPlacesIds == null) {
                    this.salesPlacesIds = new ArrayList<>();
                }
                this.salesPlacesIds.addAll(salesPlacesIds);
            }
            return this;
        }
    }
}
