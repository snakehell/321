package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import lombok.NonNull;

import java.util.UUID;

public interface TankerloadPositions {
    TankerloadPosition add(TankerloadPosition tankerload);

    void remove(@NonNull UUID id);
}
