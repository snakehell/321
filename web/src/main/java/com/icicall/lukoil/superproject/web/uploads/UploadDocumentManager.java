package com.icicall.lukoil.superproject.web.uploads;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.uploads.UploadConfigurationService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import javax.servlet.http.Part;
import java.io.IOException;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.web.utils.Constants.MAX_FILE_SIZE_IN_BYTES;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadDocumentManager {

    final UploadDocumentEventService uploadDocumentEventService;
    final UploadConfigurationService uploadConfigurationService;
    final ResourceBundle messagesBundle;
    final User currentUser;

    @Getter
    @Setter
    Part file;
    @Getter
    @Setter
    DataType dataType;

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
                    .processedUsername(currentUser.getUsername())
                    .uploadDocumentHeaderId(UUID.randomUUID())
                    .build();

            uploadDocumentEventService.upload(event,
                    uploadConfigurationService.find(dataType),
                    file.getInputStream().readAllBytes());
        } catch (IOException ex) {
            Toasts.showError(messagesBundle.getString("unableToUploadFile"));
        }
    }
}
