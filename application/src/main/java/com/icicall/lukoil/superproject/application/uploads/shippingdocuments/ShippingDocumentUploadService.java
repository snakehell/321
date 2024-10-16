package com.icicall.lukoil.superproject.application.uploads.shippingdocuments;

import com.icicall.lukoil.superproject.common.uploads.shippingdocuments.ShippingDocumentUploadDto;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentUploadService {
    ShippingDocumentUploads shippingDocumentUploads;
    ShippingDocumentUploadMapper mapper;

    public Optional<ShippingDocumentUploadDto> find(@NonNull String paymentAssignmentNumber) {
        return shippingDocumentUploads.find(paymentAssignmentNumber)
                .map(mapper::mapToDto);
    }

    @Transactional
    public void save(ShippingDocumentUploadDto shippingDocumentUpload) {
        shippingDocumentUploads.add(mapper.mapToEntity(shippingDocumentUpload));
    }
}
