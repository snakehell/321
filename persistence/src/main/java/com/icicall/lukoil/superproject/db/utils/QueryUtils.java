package com.icicall.lukoil.superproject.db.utils;

import lombok.NonNull;
import lombok.experimental.UtilityClass;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@UtilityClass
public final class QueryUtils {

    public String getPatternToLikeCondition(@NonNull String value) {
        return "%".concat(value).concat("%");
    }

    public static Table<Record> getTable(String tableName) {
        return table(name(tableName));
    }

    public static <T> Field<T> getField(String tableName, Field<T> field) {
        return field(name(tableName, field.getName()), field.getType());
    }
}
