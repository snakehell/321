package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceContent;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractContent;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.CompareStatus;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.PlanBatchVolumeUtils.buildGostLeftVolume;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlanBatchReportDto implements Serializable, Identifiable<Integer>, PipeTransportation {
    @EqualsAndHashCode.Include
    Integer id;
    TransferStatus transferStatus;
    TransferStatus paymentAssignmentTransferStatus;
    TransferStatus routeTelegramTransferStatus;
    TransferStatus freightCostsTransferStatus;
    PlanBatchType planBatchType;
    String producerName;
    String resourceOwner;
    String supplyDirectionName;
    String destinationPointName;
    String salesPlaceName;
    String enlargedDirectionName;
    YearMonth shippingPeriod;
    String cargoName;
    CargoType cargoType;
    BigDecimal volume;
    VolumeInfo shippedVolume;
    VolumeInfo acceptedVolume;
    BigDecimal quantityIn;
    BigDecimal quantityOut;
    ContractDto purchaseContract;
    ContractDto salesContract;
    String shipmentConditionName;
    ContractDto transportationContract;
    String customCargoDeclaration;
    String temporaryCustomCargoDeclaration;
    TransportationOrderDto lastUnloadedOrder;
    ShippingDocumentDto shippingDocument;
    String transportationOrderHyperLinkLabel;
    BusinessOperationDto businessOperation;
    Integer numberOfAcceptanceToCommissionActs;
    BigDecimal reconciliationRouteTelegramMass;
    BigDecimal reconciliationActualMass;
    CompareStatus reconciliationRouteTelegramStatus;
    CompareStatus reconciliationActualStatus;
    ReadinessStatus readinessStatus;
    boolean deleted;
    String departurePointName;
    String consigneeName;
    String subConsigneeName;
    TankerloadDto initialTankerload;

    boolean transportable;
    boolean selected;
    boolean hasLinkedDocuments;
    boolean possibleToSendPlanBatchLinks;
    boolean modified;
    Boolean freightCostsManualExportAvailable;
    boolean hasFreightCostsExternalLinkedDocuments;
    boolean freightCostsExist;

    public boolean isCompleteDocument() {
        return readinessStatus == ReadinessStatus.COMPLETE;
    }

    @Builder.Default
    List<SubsoilTractVolumeWithLicenceInfo> subsoilTractsVolumesWithLicence = new ArrayList<>();

    public boolean canBeDeleted() {
        return !deleted && !hasLinkedDocuments;
    }

    public boolean isExportable() {
        return TransferStatus.getExportableTransferStatuses().contains(transferStatus);
    }

    public BigDecimal getShippedNetVolume() {
        return shippedVolume == null
                ? null
                : shippedVolume.getNetVolume();
    }

    public BigDecimal getShippedNetLeftVolume() {
        return shippedVolume == null
                ? null
                : shippedVolume.getNetLeftVolume();
    }

    public BigDecimal getShippedGostVolume() {
        return shippedVolume == null
                ? null
                : shippedVolume.getGostVolume();
    }

    public BigDecimal getShippedGrossVolume() {
        return shippedVolume == null
                ? null
                : shippedVolume.getGrossVolume();
    }

    public BigDecimal getShippedBarrelVolume() {
        return shippedVolume == null
                ? null
                : shippedVolume.getBarrelVolume();
    }

    public BigDecimal getShippedGostLeftVolume() {
        return shippedVolume == null
                ? null
                : shippedVolume.getGostLeftVolume();
    }

    public BigDecimal getAcceptedNetVolume() {
        return acceptedVolume == null
                ? null
                : acceptedVolume.getNetVolume();
    }

    public BigDecimal getAcceptedNetLeftVolume() {
        return acceptedVolume == null
                ? null
                : acceptedVolume.getNetLeftVolume();
    }

    public BigDecimal getAcceptedGostVolume() {
        return acceptedVolume == null
                ? null
                : acceptedVolume.getGostVolume();
    }

    public BigDecimal getAcceptedGrossVolume() {
        return acceptedVolume == null
                ? null
                : acceptedVolume.getGrossVolume();
    }

    public BigDecimal getAcceptedBarrelVolume() {
        return acceptedVolume == null
                ? null
                : acceptedVolume.getBarrelVolume();
    }

    public String getExecutiveNameWithInitials() {
        return extractField(lastUnloadedOrder, TransportationOrderDto::getExecutiveNameWithInitials, "");
    }

    public boolean isTransportationOrderTransferAvailable() {
        return isDeleted()
                && lastUnloadedOrder != null
                && lastUnloadedOrder.getTransportationOrderType() == TransportationOrderType.SINGLE;
    }

    @FieldNameConstants
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class SubsoilTractVolumeWithLicenceInfo implements SubsoilLicenceContent, SubsoilTractContent {
        String subsoilTractName;
        @Getter
        BigDecimal subsoilTractVolume;
        String subsoilTractLicenceNumber;
        String subsoilTractLicenceSeries;
        String subsoilTractLicenceType;

        public String getName() {
            return subsoilTractName;
        }

        public String getNumber() {
            return subsoilTractLicenceNumber;
        }

        public String getSeries() {
            return subsoilTractLicenceSeries;
        }

        public String getKind() {
            return subsoilTractLicenceType;
        }
    }

    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Getter
    public static class VolumeInfo {
        BigDecimal netVolume;
        BigDecimal gostVolume;
        BigDecimal grossVolume;
        BigDecimal barrelVolume;
        BigDecimal netLeftVolume;
        BigDecimal gostLeftVolume;

        public VolumeInfo(BigDecimal planBatchVolume,
                          BigDecimal netVolume,
                          BigDecimal gostVolume,
                          BigDecimal grossVolume,
                          BigDecimal barrelVolume,
                          BigDecimal quantityOut,
                          boolean transportable) {

            this.netVolume = netVolume;
            this.gostVolume = gostVolume;
            this.grossVolume = grossVolume;
            this.barrelVolume = barrelVolume;
            this.netLeftVolume = buildNetLeftVolume(planBatchVolume, netVolume);
            this.gostLeftVolume = buildGostLeftVolume(planBatchVolume, quantityOut, gostVolume, transportable);
        }

        private BigDecimal buildNetLeftVolume(BigDecimal planBatchVolume, BigDecimal netVolume) {
            if (netVolume == null) {
                return planBatchVolume;
            }

            BigDecimal netLeftVolume = planBatchVolume.subtract(netVolume);

            return netLeftVolume.signum() < 0
                    ? BigDecimal.ZERO
                    : netLeftVolume;
        }
    }

    public String getSalesPlaceNameWithoutPortPrefix() {
        String shortPortNameRegex = "^[пП]\\.(\\s)*";

        if (!StringUtils.isBlank(salesPlaceName)) {
            return salesPlaceName.replaceFirst(shortPortNameRegex, "");
        }

        return salesPlaceName;
    }
}
