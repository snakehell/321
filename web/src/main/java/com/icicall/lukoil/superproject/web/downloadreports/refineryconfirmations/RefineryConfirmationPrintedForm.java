package com.icicall.lukoil.superproject.web.downloadreports.refineryconfirmations;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.utils.FullNameFormatUtils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Value
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RefineryConfirmationPrintedForm {

    String confirmationNumber;
    LocalDate creationDate;
    String consignee;
    String subConsignee;
    String producer;
    String shippingMonth;
    String netVolume;
    String executive;
    String executivePhoneNumber;
    String signatoryName;
    String signatoryMiddleName;
    String signatoryLastName;
    String authorityDocumentNumber;
    LocalDate authorityDocumentDate;

    @SuppressWarnings("unused")
    public String dateFormat(LocalDate date) {
        if (date != null) {
            return DateUtils.getDateFormatter().format(date);
        }

        return null;
    }

    @SuppressWarnings("unused")
    public String getRefineryConfirmationSignatoryFormattedName() {
        return FullNameFormatUtils.formatStartingWithInitials(
                signatoryName, signatoryMiddleName, signatoryLastName);
    }
}
