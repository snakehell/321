package com.icicall.lukoil.superproject.application.transshipmentacts.deviations;

import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDto;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType;
import lombok.NonNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface TransshipmentActDeviationsQuery {
    Map<TransshipmentActDeviationType, List<TransshipmentActDeviationDto>> perform(
            @NonNull LocalDateTime searchStartDate);
}
