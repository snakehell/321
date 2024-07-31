package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto.ChildDocumentsReportDtoBuilder;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import lombok.val;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.TableLike;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.views.JooqFields.CHILD_DOCUMENTS_DATA;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.jsonbObject;
import static org.jooq.impl.DSL.key;

//TODO: get rid static field

/**
 * Вспомогательный класс для получения данных дочерних актов в виде JSON.
 */
class ChildDocumentsUtils {

    /**
     * Метод строит поле, содержащее массив данных актов.
     *
     * @param childDocuments Таблица актов перевалки
     * @param tankerName Таблица исторических наименований танкеров
     * @return Поле, содержащее массив данных актов
     */
    static Field<JSONB[]> buildChildDocumentsDataField(TransshipmentActs childDocuments,
                                                       Select<? extends Record> tankerName) {

        return arrayAggDistinct(
                jsonbObject(key(ChildDocumentsData.Fields.id).value(childDocuments.ID),
                        key(ChildDocumentsData.Fields.date).value(childDocuments.DATE.cast(String.class)),
                        key(ChildDocumentsData.Fields.number).value(childDocuments.NUMBER),
                        key(ChildDocumentsData.Fields.vehicleNumber)
                            .value(coalesce(tankerName.field(TANKER_NAME_ENGLISH), childDocuments.VEHICLE_NUMBER))))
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
                            formatVehicleNumber(data.getVehicleNumber())))
                    .collect(Collectors.joining("; "));

            childDocumentsBuilder.documentsInfo(documentsInfo)
                    .minDocumentDate(childDocuments.get(0).getDate())
                    .maxDocumentDate(childDocuments.get(childDocuments.size() - 1).getDate());
        }

        return childDocumentsBuilder.build();
    }

    private static String formatVehicleNumber(String vehicleNumber) {
        return StringUtils.isBlank(vehicleNumber)
                ? ""
                : String.format(" (%s)", vehicleNumber);
    }
}
