package com.icicall.lukoil.superproject.web.downloadreports.refineryconfirmations;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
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

    @SuppressWarnings("unused")
    public String dateFormat(LocalDate date) {
        if (date != null) {
            return DateUtils.getDateFormatter().format(date);
        }

        return null;
    }
}
