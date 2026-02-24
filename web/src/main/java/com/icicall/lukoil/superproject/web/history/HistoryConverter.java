package com.icicall.lukoil.superproject.web.history;

import com.icicall.ideal.portal.spring.web.history.ClassDto;
import com.icicall.ideal.portal.spring.web.history.HistoryDto;
import com.icicall.ideal.portal.spring.web.history.HistorySearchCriteria;
import com.icicall.ideal.portal.spring.web.history.ObjectFieldDiffDto;
import com.icicall.ideal.portal.spring.web.history.ObjectFieldValueDto;
import com.icicall.ideal.portal.spring.web.history.ObjectProperty;
import com.icicall.lukoil.superproject.application.history.AudClassDto;
import com.icicall.lukoil.superproject.application.history.AudDto;
import com.icicall.lukoil.superproject.application.history.AudSearchCriteria;
import com.icicall.lukoil.superproject.application.history.FieldDiffDto;
import com.icicall.lukoil.superproject.application.history.FieldValueDto;
import com.icicall.lukoil.superproject.application.history.ObjectPropertyDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class HistoryConverter {

    public static ClassDto convert(AudClassDto classDto) {
        return ClassDto.builder()
                .simpleName(classDto.getSimpleName())
                .canonicalName(classDto.getCanonicalName())
                .idType(ClassDto.IdType.valueOf(classDto.getIdType().name()))
                .build();
    }

    public static AudClassDto convert(ClassDto classDto) {
        return AudClassDto.builder()
                .simpleName(classDto.getSimpleName())
                .canonicalName(classDto.getCanonicalName())
                .idType(AudClassDto.IdType.valueOf(classDto.getIdType().name()))
                .build();
    }

    public static ObjectPropertyDto convert(ObjectProperty objectProperty) {
        return ObjectPropertyDto.builder()
                .id(objectProperty.getId())
                .className(objectProperty.getClassName())
                .build();
    }

    public static AudSearchCriteria convert(HistorySearchCriteria searchCriteria) {
        return AudSearchCriteria.builder()
                .dateFrom(searchCriteria.getDateTimeFrom().toLocalDate())
                .dateTo(searchCriteria.getDateTimeTo().toLocalDate())
                .username(searchCriteria.getUsername())
                .ids(searchCriteria.getIds())
                .revisionType(searchCriteria.getRevisionType())
                .objectsWithIds(searchCriteria.getObjectsWithIds()
                                              .stream()
                                              .map(HistoryConverter::convert)
                                              .toList())
                .value(searchCriteria.getValue())
                .build();
    }

    public static HistoryDto convert(AudDto audDto) {
        return HistoryDto.builder()
                .date(audDto.getDate())
                .user(audDto.getUser())
                .auditedClass(convert(audDto.getAuditedClass()))
                .objectId(audDto.getObjectId())
                .revision(audDto.getRevision())
                .revType(audDto.getRevType())
                .build();
    }

    public static ObjectFieldValueDto convert(FieldValueDto fieldValue) {
        ObjectFieldValueDto objectFieldValue = new ObjectFieldValueDto();
        objectFieldValue.setField(fieldValue.getField());
        objectFieldValue.setCurrentValue(fieldValue.getCurrentValue());
        return objectFieldValue;
    }

    public static ObjectFieldDiffDto convert(FieldDiffDto fieldDiff) {
        ObjectFieldDiffDto objectFieldDiff = new ObjectFieldDiffDto();
        objectFieldDiff.setField(fieldDiff.getField());
        objectFieldDiff.setCurrentValue(fieldDiff.getCurrentValue());
        objectFieldDiff.setPreviousValue(fieldDiff.getPreviousValue());
        return objectFieldDiff;
    }
}
