package com.icicall.lukoil.superproject.web.uploads;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventSource;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentImporter;
import com.icicall.lukoil.superproject.web.filesloading.FilesLoadingManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import javax.servlet.http.Part;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.uploads.DataType.MIGRATION_TRANSSHIPMENT_ACT_UPLOADS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_DOP_MP;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_MPDOC;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ORDERS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_PAYMENT_DOCUMENT;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ROUTE_TELEGRAM_RECEIPTS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ROUTE_TELEGRAM_RECONCILIATION;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_SERVICE;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_SERVICE_PAYMENTS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_TARIFF_SECTIONS;
import static com.icicall.lukoil.superproject.web.utils.Constants.MAX_FILE_SIZE_IN_BYTES;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DocumentUploaderPopupManager {

    final UploadDocumentImporter uploadDocumentImporter;
    final FilesLoadingManager filesLoadingManager;
    final ResourceBundle messagesBundle;
    final User currentUser;

    @Getter
    @Setter
    Part file;
    @Getter
    @Setter
    DataType dataType;
    @Getter
    List<UploadResult.Message> processingMessages;
    List<DataType> availableDataTypes;

    public List<DataType> getAvailableDataTypes() {
        if (availableDataTypes == null) {
            availableDataTypes = List.of(TN_ORDERS,
                    TN_TARIFF_SECTIONS,
                    TN_SERVICE,
                    TN_SERVICE_PAYMENTS,
                    TN_PAYMENT_DOCUMENT,
                    TN_MPDOC,
                    TN_DOP_MP,
                    TN_ROUTE_TELEGRAM_RECEIPTS,
                    TN_ROUTE_TELEGRAM_RECONCILIATION,
                    MIGRATION_TRANSSHIPMENT_ACT_UPLOADS);
        }
        return availableDataTypes;
    }

    public void upload() {
        if (file.getSize() > MAX_FILE_SIZE_IN_BYTES) {
            Toasts.showError(messagesBundle.getString("unableToUploadFileDueToMaxFileSize"));
            return;
        }

        try {
            UploadDocumentEventDto event = UploadDocumentEventDto.builder()
                    .fileName(file.getSubmittedFileName())
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .dataType(dataType)
                    .uploadUsername(currentUser.getUsername())
                    .uploadTimestamp(Instant.now().atZone(ZoneId.systemDefault()).toLocalDateTime())
                    .processedUsername(currentUser.getUsername())
                    .uploadDocumentHeaderId(UUID.randomUUID())
                    .source(UploadDocumentEventSource.MANUAL_LOAD)
                    .build();

            processingMessages = new ArrayList<>();
            processingMessages.addAll(uploadDocumentImporter.importData(event, file.getInputStream().readAllBytes()));

            String script = "M.Modal.getInstance(document.getElementById('documentUploaderPopup')).close();";

            filesLoadingManager.update();

            script += "M.Modal.getInstance(document.getElementById('documentUploaderResultPopup')).open();";
            Ajax.oncomplete(script);
        } catch (IOException ex) {
            Toasts.showError(messagesBundle.getString("unableToUploadFile"));
        }
    }
}
