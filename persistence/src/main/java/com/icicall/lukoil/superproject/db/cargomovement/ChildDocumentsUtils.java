package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto.ChildDocumentsReportDtoBuilder;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.val;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.TableLike;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.views.JooqFields.CHILD_DOCUMENTS_DATA;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.jsonbObject;
import static org.jooq.impl.DSL.key;

//TODO: get rid static field

/**
 * Вспомогательный класс для получения данных дочерних актов в виде JSON.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
class ChildDocumentsUtils {

    /**
     * Метод строит поле, содержащее массив данных актов.
     *
     * @return Поле, содержащее массив данных актов
     */
    static Field<JSONB[]> buildChildDocumentsDataField(Field<UUID> idField,
                                                       Field<LocalDate> dateField,
                                                       Field<String> documentNumber,
                                                       Field<String> vehicleNumber,
                                                       Field<String> inventoryPositionNumber) {

        return arrayAggDistinct(jsonbObject(
                key(ChildDocumentsData.Fields.id).value(idField),
                key(ChildDocumentsData.Fields.date).value(dateField.cast(String.class)),
                key(ChildDocumentsData.Fields.number).value(documentNumber),
                key(ChildDocumentsData.Fields.vehicleNumber).value(vehicleNumber),
                key(ChildDocumentsData.Fields.inventoryPositionNumber).value(inventoryPositionNumber)))
                .as(CHILD_DOCUMENTS_DATA);
    }

    /**
     * Метод для извлечения данных дочерних актов из JSON объектов.
     *
     * @param row                     Строка запроса
     * @param childDocumentsQueryPart Подзапрос для данных дочерних актов
     * @return Скомпонованные данные дочерних актов
     */
    static ChildDocumentsReportDto extractChildDocuments(Record row,
                                                         TableLike<? extends Record> childDocumentsQueryPart) {
        ChildDocumentsData[] childDocumentsData =
                row.get(childDocumentsQueryPart.field(CHILD_DOCUMENTS_DATA), ChildDocumentsData[].class);

        ChildDocumentsReportDtoBuilder childDocumentsBuilder = ChildDocumentsReportDto.builder();

        if (childDocumentsData != null && childDocumentsData.length > 0) {
            val childDocuments = new ArrayList<>(List.of(childDocumentsData));
            childDocuments.sort(Comparator.comparing(ChildDocumentsData::getDate)
                    .thenComparing(ChildDocumentsData::getNumber));

            val documentsInfo = childDocuments.stream()
                    .map(data -> String.format("%s от %s%s",
                            data.getNumber(),
                            DateUtils.getDateFormatter().format(data.getDate()),
                            formatWithParentheses(Arrays.asList(data.getVehicleNumber(),
                                    data.getInventoryPositionNumber()))))
                    .collect(Collectors.joining("; "));

            childDocumentsBuilder.documentsInfo(documentsInfo)
                    .minDocumentDate(childDocuments.get(0).getDate())
                    .maxDocumentDate(childDocuments.get(childDocuments.size() - 1).getDate());
        }

        return childDocumentsBuilder.build();
    }

    private static String formatWithParentheses(List<String> additionalInfo) {
        return additionalInfo.stream()
                .filter(value -> !StringUtils.isBlank(value))
                .findFirst()
                .map(value -> String.format(" (%s)", value))
                .orElse("");
    }
}
