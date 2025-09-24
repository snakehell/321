package com.icicall.lukoil.superproject.domain.main.converters;

import com.fasterxml.jackson.core.type.TypeReference;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentUpload;
import lombok.SneakyThrows;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;
import java.util.List;

@Converter
public class DataTypeProcessingListConverter extends BaseJsonConverter<List<ShippingDocumentUpload.DataTypeProcessing>>
        implements AttributeConverter<List<ShippingDocumentUpload.DataTypeProcessing>, String> {

    @SneakyThrows
    @Override
    public String convertToDatabaseColumn(List<ShippingDocumentUpload.DataTypeProcessing> attribute) {
        return convertToString(attribute);
    }

    @SneakyThrows
    @Override
    public List<ShippingDocumentUpload.DataTypeProcessing> convertToEntityAttribute(String dbData) {
        return convertToObject(dbData);
    }

    @Override
    protected TypeReference<List<ShippingDocumentUpload.DataTypeProcessing>> getObjectTypeReference() {
        return new TypeReference<>() {};
    }
}
