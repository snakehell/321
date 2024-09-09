package com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies;

import com.icicall.lukoil.superproject.common.web.enums.Market;
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

import java.time.YearMonth;
import java.util.UUID;

@Value
@Builder
public class PipeOilSuppliesSearchCriteria {
    @NonNull
    YearMonth monthSince;
    @NonNull
    YearMonth monthTill;
    UUID producerId;
    Market market;
    UUID salesPlaceId;
    String enlargedDirectionNameTemplate;
    String username;
}
