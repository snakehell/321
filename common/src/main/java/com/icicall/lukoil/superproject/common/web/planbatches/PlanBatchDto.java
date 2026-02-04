package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.enums.CompoundType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.subsoiltractvolumes.SubsoilTractVolumeDto;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchDto implements Serializable, Identifiable<Integer>, ExportEntity {
    @EqualsAndHashCode.Include
    Integer id;
    String number;
    LocalDate creationDate;
    Instant createdTimestamp;
    BusinessOperationDto businessOperation;
    Market market;
    CargoType cargoType;
    OilTypeDto oilType;
    MaterialTechnicalResourceNodeDto material;
    AmountDto amount;
    boolean headLossCalculated;
    YearMonth shippingPeriod;
    ContractDto salesContract;
    ContractPositionDto salesContractPosition;
    ContractDto salesOrder;
    ContractPositionDto salesOrderPosition;
    ContractDto purchaseContract;
    ContractPositionDto purchaseContractPosition;
    SupplyConditionDto supplyCondition;
    SupplyDirectionDto supplyDirection;
    RouteNodeDto departurePoint;
    RouteNodeDto destinationPoint;
    SalesPlaceDto salesPlace;
    CounterpartyDto consignor;
    CounterpartyDto producer;
    CounterpartyDto consignee;
    CounterpartyDto subConsignee;
    CounterpartyDto customer;
    CounterpartyDto contractServiceRecipient;
    ShipmentConditionDto shipmentCondition;
    CountryDto destinationCountry;
    CounterpartyDto exporter;
    ContractDto transportationContract;
    CounterpartyDto transportationTariffPayer;
    PlanBatchType planBatchType;
    TransportationOrderDto transportationOrder;
    ShippingDocumentDto shippingDocument;
    String materialSupplyPlan;
    String oilProductSupplyPlan;
    String exportChart;
    String route;
    CustomCargoDeclarationDto customCargoDeclaration;
    CustomCargoDeclarationDto temporaryCustomCargoDeclaration;
    LocalDate customCargoDeclarationRegistrationTerm;
    String portPositionNumber;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    String note;
    AuthorityDocumentDto transportationOrderAuthorityDocument;
    AuthorityDocumentDto refineryConfirmationAuthorityDocument;
    CompoundType compoundType;
    CounterpartyDto resourceOwner;
    RouteNodeDto departurePort;
    CargoFlowDto cargoFlow;
    CounterpartyDto scheduleOwner;
    String missCustomCargoDeclarationNote;
    @Builder.Default
    List<SubsoilTractVolumeDto> subsoilTractVolumes = new ArrayList<>();
    @Builder.Default
    List<RelatedPlanBatchDto> childPlanBatches = new ArrayList<>();
    @Builder.Default
    List<PlanBatchDto> parentPlanBatches = new ArrayList<>();
    @Builder.Default
    List<TankerloadPositionDto> copiedTankerloadPositions = new ArrayList<>();

    boolean deleted;
    boolean copy;

    @Builder.Default
    ReadinessStatus readinessStatus = ReadinessStatus.DRAFT;
    Instant integrationVersion;
    CounterpartyDto seller;
    LocalDate exportScheduleChangeDate;
    String exportScheduleChangeNumber;
    BigDecimal shippedGostVolume;

    @Override
    public String getEntityId() {
        return id == null
                ? null
                : String.valueOf(id);
    }

    @Override
    public Instant getEntityIntegrationVersion() {
        return integrationVersion;
    }

    public boolean isCommissionOilPlanBatch() {
        return planBatchType == PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION
                || planBatchType == PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION;
    }
}
