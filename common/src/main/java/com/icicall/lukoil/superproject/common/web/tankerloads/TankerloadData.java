package com.icicall.lukoil.superproject.common.web.tankerloads;

import lombok.AllArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Value
@AllArgsConstructor
@FieldNameConstants
public class TankerloadData implements Serializable {
    UUID id;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    String loadingOrderPosition;
    String tankerName;

    public TankerloadData(UUID id,
                          LocalDate shippingDateSince,
                          LocalDate shippingDateTill,
                          String loadingOrderPosition) {
        this(id, shippingDateSince, shippingDateTill, loadingOrderPosition, null);
    }
}
