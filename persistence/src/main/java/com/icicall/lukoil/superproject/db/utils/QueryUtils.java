package com.icicall.lukoil.superproject.db.utils;

import lombok.NonNull;
import lombok.experimental.UtilityClass;
import org.jooq.DatePart;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;

import java.time.LocalDate;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.localDateAdd;
import static org.jooq.impl.DSL.localDateSub;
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

    /**
     * Метод позволяет получить последний день месяца переданной даты в рамках запроса.
     * @param date Дата для которой нужно получить последний день месяца (Требуется передавать дату только от 1 числа,
     *             к примеру - '2024-01-01')
     * @return {@code Field<LocalDate>} , который в запросе будет являться последним днем месяца переданной даты
     */
    public static Field<LocalDate> getLastDayOfMonthForYearMonth(Field<LocalDate> date) {
        return localDateSub(localDateAdd(date, 1, DatePart.MONTH), 1, DatePart.DAY);
    }
}
