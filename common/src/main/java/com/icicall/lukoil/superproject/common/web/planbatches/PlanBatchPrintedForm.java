package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.web.enums.CompareStatus;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.enums.PaymentOrderStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.utils.FullNameFormatUtils;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Date;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToNominativeCase;

@Value
@Builder
public class PlanBatchPrintedForm {

    Integer id;
    Date creationDate;
    TransferStatus status;
    String user;
    String paymentAssignmentNumber;
    Date paymentAssignmentDate;
    TransferStatus paymentAssignmentStatus;
    String routeTelegramNumber;
    Date routeTelegramDate;
    TransferStatus routeTelegramStatus;
    boolean deleted;
    String number;
    PlanBatchType planBatchType;
    Integer planBatch;
    String businessOperationCode;
    Market market;
    String cargoType;
    String cargoName;
    String salesPlaceName;
    String producerName;
    BigDecimal volumeTon;
    String customerName;
    String customerCountryName;
    String sellerName;
    String purchaseContractFullNumber;
    String purchaseContractCode;
    String salesContractFullNumber;
    String salesContractCode;
    String transportationContractFullName;
    String destinationPointName;
    String enlargedDirectionName;
    String supplyConditionsName;
    String supplyDirectionsName;
    BigDecimal quantityIn;
    BigDecimal quantityOut;
    BigDecimal lossCoefficient;
    BigDecimal sumTail;
    String departurePointName;
    TankerloadDto tankerload;
    String tankerName;
    String shipmentConditionName;
    String unloadPointName;
    String subConsigneeName;
    String consigneeName;
    String route;
    String transportationOrderNumber;
    Date transportationOrderCreationDate;
    String resourceOwnerName;
    String executive;
    PaymentOrderStatus paymentOrderStatus;
    TransferStatus freightCostsStatus;
    String temporaryCustomCargoDeclarationNumber;
    Date temporaryCustomCargoDeclarationDate;
    String customCargoDeclarationNumber;
    Date customCargoDeclarationDate;
    String licenseAreaNames;
    String note;
    String actsNumbers;
    LoadingStatus loadingStatus;
    Date actualLoadingDate;
    Integer numberOfAcceptanceToCommissionActs;
    BigDecimal acceptedNetVolume;
    BigDecimal acceptedNetLeftVolume;
    BigDecimal acceptedGostVolume;
    BigDecimal acceptedGrossVolume;
    BigDecimal acceptedBarrelVolume;
    BigDecimal shippedNetVolume;
    BigDecimal shippedNetLeftVolume;
    BigDecimal shippedGostLeftVolume;
    BigDecimal shippedGostVolume;
    BigDecimal shippedGrossVolume;
    BigDecimal shippedBarrelVolume;
    CompareStatus reconciliationRouteTelegramStatus;
    CompareStatus reconciliationActualStatus;
    BigDecimal reconciliationRouteTelegramMass;
    BigDecimal reconciliationActualMass;
    BigDecimal sumBruto;
    BigDecimal sumNetGost;
    BigDecimal astm;
    BigDecimal valueBar;
    boolean transportable;
    YearMonth shippingPeriod;

    @SuppressWarnings("unused")
    public CompareStatus getReconciliationRouteTelegramStatus() {
        return transportable && reconciliationRouteTelegramMass != null
                ? reconciliationRouteTelegramStatus
                : null;
    }

    @SuppressWarnings("unused")
    public CompareStatus getReconciliationActualStatus() {
        return transportable && reconciliationActualMass != null
                ? reconciliationActualStatus
                : null;
    }

    @SuppressWarnings("unused")
    public String getNameWithInitial(String fullName) {
        return FullNameFormatUtils.formatEndingWithInitials(fullName);
    }

    @SuppressWarnings("unused")
    public String getFormattedShippingPeriod() {
        return StringUtils.capitalize(convertToNominativeCase(shippingPeriod));
    }
}
