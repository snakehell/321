package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;

import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.joining;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchPrintedForm {

    Integer id;
    LocalDate creationDate;
    String user;
    TransferStatus status;
    String number;
    boolean deleted;
    String planBatchType;
    Integer planBatch;
    String businessOperationCode;
    String market;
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
    String loadingOrderPosition;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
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
    String loadingStatus;
    LocalDate actualLoadingDate;
    BigDecimal sumBruto;
    BigDecimal sumNetGost;
    BigDecimal astm;
    BigDecimal valueBar;

    @SuppressWarnings("unused")
    public String getNominationPositionName() {
        if (shippingDateSince == null || shippingDateTill == null) {
            return "";
        }

        String dateInterval = DateUtils
                .getDateInterval(shippingDateSince, shippingDateTill);

        if (StringUtils.isBlank(loadingOrderPosition)) {
            return dateInterval;
        } else {
            return String.format("%s, %s", loadingOrderPosition, dateInterval);
        }
    }

    @SuppressWarnings("unused")
    public String dateFormat(LocalDate date) {
        if (date != null) {
            return DateUtils.getDateFormatter().format(date);
        }

        return null;
    }

    @SuppressWarnings("unused")
    public String getNameWithInitial(String fullName) {
        if (Objects.isNull(fullName) || fullName.isEmpty()) {
            return "";
        }

        List<String> name = Arrays.asList(fullName.split(" "));

        String initials = name.stream()
                .skip(1)
                .filter(Objects::nonNull)
                .map(u -> u.charAt(0))
                .map(Objects::toString)
                .collect(joining(".", " ", "."));

        return String.format("%s%s", name.get(0), initials);
    }
}
