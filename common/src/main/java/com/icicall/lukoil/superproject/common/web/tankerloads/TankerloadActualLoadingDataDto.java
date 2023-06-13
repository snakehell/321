package com.icicall.lukoil.superproject.common.web.tankerloads;

import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Value
@Builder
public class TankerloadActualLoadingDataDto implements Serializable {
    LocalDate actualLoadingDate;
    LoadingStatus loadingStatus;
    BigDecimal shippedVolume;
}
