package com.icicall.lukoil.superproject.web.downloadreports.refineryconfirmations;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Value
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RefineryConfirmationPrintedForm {

    String orderNumber;
    LocalDate creationDate;
    String consignee;
    String subConsignee;
    String producer;
    String shippingMonth;
    String netVolume;
}
