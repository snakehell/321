package com.icicall.lukoil.superproject.domain.main.converters;

import com.fasterxml.jackson.core.type.TypeReference;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentUpload;
import lombok.SneakyThrows;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;
import java.util.ArrayList;
import java.util.List;

@Converter
public class DataTypeProcessingListConverter extends BaseJsonConverter
        implements AttributeConverter<List<ShippingDocumentUpload.DataTypeProcessing>, String> {

    @SneakyThrows
    @Override
    public String convertToDatabaseColumn(List<ShippingDocumentUpload.DataTypeProcessing> attribute) {
        if (CollectionUtils.isEmpty(attribute)) {
            return null;
        }
        return getMapper().writeValueAsString(attribute);
    }

    @SneakyThrows
    @Override
    public List<ShippingDocumentUpload.DataTypeProcessing> convertToEntityAttribute(String dbData) {
        if (StringUtils.hasText(dbData)) {
            return getMapper().readValue(dbData, new TypeReference<>() {});
        }
        return new ArrayList<>();
    }
}
