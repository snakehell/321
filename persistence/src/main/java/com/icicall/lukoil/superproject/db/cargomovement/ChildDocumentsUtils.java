package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.TableLike;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.views.JooqFields.CHILD_DOCUMENTS_DATA;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.jsonbObject;
import static org.jooq.impl.DSL.key;

//TODO: get rid static field

/**
 * Вспомогательный класс для получения данных дочерних актов в виде JSON.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
class ChildDocumentsUtils {

    static Field<JSONB[]> buildChildDocumentsDataField(TransshipmentActs childDocuments,
                                                       Select<? extends Record> tankerName) {

        return buildChildDocumentsDataField(childDocuments.ID,
                childDocuments.DATE,
                childDocuments.NUMBER,
                coalesce(tankerName.field(TANKER_NAME_ENGLISH), childDocuments.VEHICLE_NUMBER),
                inline((String) null),
                inline(ChildDocumentDto.ChildDocumentType.NEXT_ACT.name()));
    }

    /**
     * Метод строит поле, содержащее массив данных актов.
     *
     * @return Поле, содержащее массив данных актов
     */
    static Field<JSONB[]> buildChildDocumentsDataField(Field<UUID> idField,
                                                       Field<LocalDate> dateField,
                                                       Field<String> documentNumber,
                                                       Field<String> vehicleNumber,
                                                       Field<String> inventoryPositionNumber,
                                                       Field<String> type) {

        return arrayAggDistinct(jsonbObject(
                key(ChildDocumentsData.Fields.id).value(idField),
                key(ChildDocumentsData.Fields.date).value(dateField.cast(String.class)),
                key(ChildDocumentsData.Fields.number).value(documentNumber),
                key(ChildDocumentsData.Fields.vehicleNumber).value(vehicleNumber),
                key(ChildDocumentsData.Fields.inventoryPositionNumber).value(inventoryPositionNumber),
                key(ChildDocumentsData.Fields.type).value(type)))
                .as(CHILD_DOCUMENTS_DATA);
    }

    /**
     * Метод для извлечения дочерних актов из JSON объектов.
     *
     * @param row                     Строка запроса
     * @param childDocumentsQueryPart Подзапрос для данных дочерних актов
     * @return Скомпонованные данные дочерних актов
     */
    static ChildDocumentsReportDto extractChildDocuments(Record row,
                                                         TableLike<? extends Record> childDocumentsQueryPart) {
        ChildDocumentsData[] childDocumentsData =
                row.get(childDocumentsQueryPart.field(CHILD_DOCUMENTS_DATA), ChildDocumentsData[].class);

        if (childDocumentsData != null && childDocumentsData.length > 0) {
            List<ChildDocumentDto> childDocuments = Arrays.stream(childDocumentsData)
                    .map(cd -> ChildDocumentDto.builder()
                            .documentDate(cd.getDate())
                            .documentNumber(cd.getNumber())
                            .vehicleNumber(cd.getVehicleNumber())
                            .inventoryPositionNumber(cd.getInventoryPositionNumber())
                            .childDocumentType(ChildDocumentDto.ChildDocumentType.valueOf(cd.getType()))
                            .build())
                    .sorted(Comparator.comparing(ChildDocumentDto::getDocumentDate)
                            .thenComparing(ChildDocumentDto::getDocumentNumber))
                    .toList();

            return new ChildDocumentsReportDto(childDocuments);
        }

        return new ChildDocumentsReportDto(new ArrayList<>());
    }
}
