package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadActualLoadingDataDto;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface TankerloadActualLoadingDataQuery {

    Optional<TankerloadActualLoadingDataDto> getActualLoadingData(@NonNull UUID tankerloadId);
}
