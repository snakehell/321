package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.utils.FullNameFormatUtils;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

@Value
@Builder
public class PlanBatchPrintedForm {

    Integer id;
    LocalDate creationDate;
    String user;
    TransferStatus status;
    String number;
    boolean deleted;
    PlanBatchType planBatchType;
    Integer planBatch;
    String businessOperationCode;
    Market market;
    String cargoType;
    String cargoName;
    String producerName;
    String customerName;
    String customerCountryName;
    String sellerName;
    String purchaseContractFullNumber;
    String purchaseContractCode;
    String salesContractFullNumber;
    String salesContractCode;
    String transportationContractFullName;
    String salesPlaceName;
    String supplyConditionsName;
    String supplyDirectionsName;
    BigDecimal quantityIn;
    BigDecimal quantityOut;
    BigDecimal volumeTon;
    BigDecimal sumTail;
    String departurePointName;
    TankerloadDto tankerload;
    String tankerName;
    String unloadPointName;
    String route;
    String transportationOrderNumber;
    LocalDate transportationOrderCreationDate;
    String executive;
    String paymentAssignmentNumber;
    TransferStatus paymentAssignmentStatus;
    String routeTelegramNumber;
    TransferStatus routeTelegramStatus;
    String temporaryCustomCargoDeclarationNumber;
    LocalDate temporaryCustomCargoDeclarationDate;
    BigDecimal temporaryCustomCargoDeclarationBrut;
    BigDecimal temporaryCustomCargoDeclarationNet;
    String customCargoDeclarationNumber;
    LocalDate customCargoDeclarationDate;
    BigDecimal customCargoDeclarationBrut;
    BigDecimal customCargoDeclarationNet;
    String licenseAreaNames;
    String note;
    String actsNumbers;
    LoadingStatus loadingStatus;
    LocalDate actualLoadingDate;
    BigDecimal sumBruto;
    BigDecimal sumNetGost;
    BigDecimal astm;
    BigDecimal valueBar;
    TransferStatus freightCostsStatus;

    @SuppressWarnings("unused")
    public String dateFormat(LocalDate date) {
        if (date != null) {
            return DateUtils.getDateFormatter().format(date);
        }

        return null;
    }

    @SuppressWarnings("unused")
    public String getNameWithInitial(String fullName) {
        return FullNameFormatUtils.formatEndingWithInitials(fullName);
    }
}
