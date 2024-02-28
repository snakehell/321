package com.icicall.lukoil.superproject.application.salesplacessupplydirections;

import lombok.NonNull;

import java.util.UUID;

public interface SalesPlacesSupplyDirectionsHasMatchQuery {
    boolean perform(@NonNull UUID matchingId);
}
