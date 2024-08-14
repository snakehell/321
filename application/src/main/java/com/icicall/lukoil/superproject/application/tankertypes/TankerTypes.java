package com.icicall.lukoil.superproject.application.tankertypes;

import com.icicall.lukoil.superproject.domain.main.tankers.TankerSubSubType;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerSubType;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerType;
import org.springframework.lang.NonNull;

import java.util.Collection;
import java.util.UUID;

public interface TankerTypes {
    Collection<TankerType> getAll();

    TankerType getType(@NonNull UUID id);

    TankerSubType getSubType(@NonNull UUID id);

    TankerSubSubType getSubSubType(@NonNull UUID id);
}
