package com.icicall.lukoil.superproject.db.utils;

import lombok.NonNull;
import lombok.experimental.UtilityClass;

@UtilityClass
public final class QueryUtils {

    public String getPatternToLikeCondition(@NonNull String value) {
        return "%".concat(value).concat("%");
    }
}
