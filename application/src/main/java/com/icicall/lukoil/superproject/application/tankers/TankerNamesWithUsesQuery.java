package com.icicall.lukoil.superproject.application.tankers;

import java.util.List;
import java.util.UUID;

public interface TankerNamesWithUsesQuery {
    List<UUID> perform(Integer tankerId);
}
