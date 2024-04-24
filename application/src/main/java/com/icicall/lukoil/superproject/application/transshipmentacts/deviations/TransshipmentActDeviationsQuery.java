package com.icicall.lukoil.superproject.application.transshipmentacts.deviations;

import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviation;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType;
import lombok.NonNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface TransshipmentActDeviationsQuery {
    Map<TransshipmentActDeviationType, List<TransshipmentActDeviation>> perform(@NonNull LocalDateTime searchStartDate);
}
