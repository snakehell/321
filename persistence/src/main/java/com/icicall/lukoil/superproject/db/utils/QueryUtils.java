package com.icicall.lukoil.superproject.db.utils;

import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.jooq.DatePart;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Table;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.jsonbObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.localDateAdd;
import static org.jooq.impl.DSL.localDateSub;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class QueryUtils {

    public static String getPatternToLikeCondition(@NonNull String value) {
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

    public static NameHolder buildNameHolder(Record row, Field<String> name, Field<String> englishName) {
        return Optional.ofNullable(row.get(name))
                .map(n -> new NameHolder(n, row.get(englishName)))
                .orElse(null);
    }

    public static Field<JSONB> getIdentifiedName(Field<UUID> id, Field<String> name, Field<String> englishName) {
        return jsonbObject(
                key(IdentifiedName.Fields.id).value(id),
                key(IdentifiedName.Fields.name).value(name),
                key(IdentifiedName.Fields.englishName).value(englishName)
        );
    }
}
