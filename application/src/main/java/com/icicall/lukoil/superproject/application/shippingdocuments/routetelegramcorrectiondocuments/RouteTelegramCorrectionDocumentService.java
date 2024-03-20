package com.icicall.lukoil.superproject.application.shippingdocuments.routetelegramcorrectiondocuments;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramCorrectionDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramCorrectionDocumentService {
    RouteTelegramCorrectionDocuments routeTelegramCorrectionDocuments;

    @Transactional
    public RouteTelegramCorrectionDocument save(RouteTelegramCorrectionDocument routeTelegramCorrectionDocument) {
        return routeTelegramCorrectionDocuments.add(routeTelegramCorrectionDocument);
    }

    @Transactional
    public void remove(RouteTelegramCorrectionDocument routeTelegramCorrectionDocument) {
        routeTelegramCorrectionDocuments.remove(routeTelegramCorrectionDocument);
    }
}
