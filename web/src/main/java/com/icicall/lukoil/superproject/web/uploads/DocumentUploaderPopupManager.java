package com.icicall.lukoil.superproject.web.uploads;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventSource;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentImporter;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import com.icicall.lukoil.superproject.web.filesloading.FilesLoadingManager;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Servlets;
import org.primefaces.model.file.UploadedFile;
import org.primefaces.model.file.UploadedFiles;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_DOP_MP;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_DP_PAY;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_MPDOC;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ORDERS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_PAYMENT_DOCUMENT;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_REMOV;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_REMOV_ZP;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ROUTE_TELEGRAM_RECEIPTS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_ROUTE_TELEGRAM_RECONCILIATION;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_SERVICE;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_SERVICE_PAYMENTS;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_TARIFF_CATALOG;
import static com.icicall.lukoil.superproject.common.uploads.DataType.TN_TARIFF_SECTIONS;
import static com.icicall.lukoil.superproject.web.utils.Constants.MAX_FILE_SIZE_IN_BYTES;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DocumentUploaderPopupManager {

    final UploadDocumentImporter uploadDocumentImporter;
    final FilesLoadingManager filesLoadingManager;
    final ResourceBundle messagesBundle;
    final User currentUser;
    final FileUploaderResultPopupManager fileUploaderResultPopupManager;

    @Getter
    @Setter
    DataType dataType;
    @Getter
    @Setter
    UploadedFiles files;
    @Getter
    @Setter
    boolean sendNotification;
    @Getter
    @Setter
    boolean deletedPlanBatches;
    @Getter
    List<FileUploadResult> uploadResults;
    @Getter
    final List<DataType> availableDataTypes;
    final List<DataType> allowDeletedPlanBatches;

    public DocumentUploaderPopupManager(UploadDocumentImporter uploadDocumentImporter,
                                        FilesLoadingManager filesLoadingManager,
                                        ResourceBundle messagesBundle,
                                        User currentUser,
                                        UserService userService,
                                        FileUploaderResultPopupManager fileUploaderResultPopupManager) {
        this.uploadDocumentImporter = uploadDocumentImporter;
        this.filesLoadingManager = filesLoadingManager;
        this.messagesBundle = messagesBundle;
        this.currentUser = userService.build(currentUser.getId(), true);
        this.fileUploaderResultPopupManager = fileUploaderResultPopupManager;

        availableDataTypes = List.of(TN_ORDERS,
                TN_TARIFF_SECTIONS,
                TN_SERVICE,
                TN_SERVICE_PAYMENTS,
                TN_PAYMENT_DOCUMENT,
                TN_DP_PAY,
                TN_MPDOC,
                TN_DOP_MP,
                TN_REMOV_ZP,
                TN_REMOV,
                TN_TARIFF_CATALOG,
                TN_ROUTE_TELEGRAM_RECEIPTS,
                TN_ROUTE_TELEGRAM_RECONCILIATION);

        allowDeletedPlanBatches = List.of(TN_ORDERS,
                TN_TARIFF_SECTIONS,
                TN_SERVICE,
                TN_SERVICE_PAYMENTS,
                TN_PAYMENT_DOCUMENT,
                TN_DP_PAY,
                TN_MPDOC,
                TN_DOP_MP,
                TN_REMOV_ZP,
                TN_REMOV);
    }

    public void upload() {
        //TODO: move to xhtml or custom component
        if (files.getSize() > MAX_FILE_SIZE_IN_BYTES) {
            ToastAssistant.showError(messagesBundle.getString("unableToUploadFileDueToMaxFileSize"));
            return;
        }

        LocalDateTime uploadTimestamp = Instant.now().atZone(ZoneId.systemDefault()).toLocalDateTime();
        uploadResults = new ArrayList<>();

        for (UploadedFile file : files.getFiles()) {
            try {
                UploadDocumentEventDto event = UploadDocumentEventDto.builder()
                        .id(UUID.randomUUID())
                        .fileName(file.getFileName())
                        .contentType(file.getContentType())
                        .size(file.getSize())
                        .dataType(dataType)
                        .uploadUsername(currentUser.getUsername())
                        .uploadUserCompanyCode(currentUser.getEnclosedInformation().getCompanyId())
                        .uploadTimestamp(uploadTimestamp)
                        .processedUsername(currentUser.getUsername())
                        .uploadDocumentHeaderId(UUID.randomUUID())
                        .source(UploadDocumentEventSource.MANUAL_LOAD)
                        .sourceHost(Servlets.getRemoteAddr(Faces.getRequest()))
                        .occurrenceTimestamp(uploadTimestamp)
                        .build();

                List<UploadResult.Message> processingMessages = new ArrayList<>(
                        uploadDocumentImporter.importData(event,
                                file.getInputStream().readAllBytes(),
                                UploadDocumentImportProcessingConfig.build(sendNotification,
                                        isDeletedPlanBatchesAllowed() && deletedPlanBatches)));
                uploadResults.add(new FileUploadResult(file.getFileName(), processingMessages));
            } catch (IOException ex) {
                ToastAssistant.showError(messagesBundle.getString("unableToUploadFile") + " " + file.getFileName());
            }
        }

        filesLoadingManager.update();
        sendNotification = false;

        fileUploaderResultPopupManager.showResults(uploadResults);
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('documentUploaderPopup')).close();");
    }

    public boolean isDeletedPlanBatchesAllowed() {
        return dataType != null && allowDeletedPlanBatches.contains(dataType);
    }
}
