package com.icicall.lukoil.superproject.web.uploads;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.omnifaces.util.Faces;
import org.primefaces.model.file.UploadedFile;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.MAX_FILE_SIZE_IN_BYTES;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadDocumentManager {
    final UploadDocumentService uploadDocumentService;
    final User currentUser;
    final ResourceBundle messagesBundle;
    @Getter
    List<UploadDocumentDto> uploadDocuments = new ArrayList<>();
    @Getter
    @Setter
    UploadedFile file;

    @Getter
    String tableId;

    public void init(UUID entityId) {
        file = null;

        uploadDocuments = new ArrayList<>(uploadDocumentService.getDocumentsByEntityId(entityId));
    }

    public void clearUploadDocuments() {
        file = null;
        uploadDocuments.clear();
    }

    public boolean prepare(String tableId) {
        this.tableId = tableId;
        file = null;
        return true;
    }

    public int getMaxFileSize() {
        return MAX_FILE_SIZE_IN_BYTES;
    }

    public List<UploadDocumentHeaderDto> getDocumentHeaders() {
        return uploadDocuments.stream()
                .map(UploadDocumentDto::getHeader)
                .filter(h -> h.getState() != UploadDocumentState.DELETED)
                .collect(Collectors.toList());
    }

    public void saveWithEntityId(UUID id) {
        uploadDocuments.stream()
                .filter(doc -> doc.getHeader().getState() != UploadDocumentState.UNCHANGED)
                .map(UploadDocumentDto::getHeader)
                .forEach(header -> header.setEntityId(id));

        uploadDocumentService.save(uploadDocuments);
    }

    public void addDocument() {
        if (Objects.isNull(file.getFileName())) {
            ToastAssistant.showError(messagesBundle.getString("needChooseAtLeastOneFile"));
            return;
        }

        if (file.getSize() > MAX_FILE_SIZE_IN_BYTES) {
            ToastAssistant.showError(messagesBundle.getString("unableToUploadFileDueToMaxFileSize"));
            return;
        }

        try {
            var uploadDocument = UploadDocumentDto.builder()
                    .header(buildDocumentHeader())
                    .content(file.getInputStream().readAllBytes())
                    .build();

            uploadDocuments.add(uploadDocument);

            Ajax.oncomplete("M.Modal.getInstance(document.getElementById('simpleDocumentUploaderPopup')).close();");
        } catch (IOException exception) {
            ToastAssistant.showError(messagesBundle.getString("unableToUploadFile"));
        }
    }

    public void downloadDocument(UUID headerId) throws IOException {
        UploadDocumentDto document = findDocumentByHeaderId(headerId);

        if (document.getHeader().getState() != UploadDocumentState.CREATED) {
            document = uploadDocumentService.getDocumentDtoByHeaderId(document.getHeader().getId());
        }

        Faces.sendFile(document.getContent(), document.getHeader().getFileName(), true);
    }

    public void markDeleteDocument(UUID headerId) {
        UploadDocumentDto document = findDocumentByHeaderId(headerId);

        if (document.getHeader().getState() == UploadDocumentState.CREATED) {
            uploadDocuments.remove(document);
        } else {
            document.getHeader().setState(UploadDocumentState.DELETED);
        }
    }

    private UploadDocumentDto findDocumentByHeaderId(UUID headerId) {
        return uploadDocuments.stream()
                .filter(up -> up.getHeader().getId().equals(headerId))
                .findAny()
                .orElseThrow(() ->
                        new NoSuchElementException("Not found document with header id: " + headerId.toString()));
    }

    private UploadDocumentHeaderDto buildDocumentHeader() {
        return UploadDocumentHeaderDto.builder()
                .id(UUID.randomUUID())
                .fileName(file.getFileName())
                .state(UploadDocumentState.CREATED)
                .username(currentUser.getUsername())
                .creationDate(Instant.now().atZone(ZoneId.systemDefault()).toInstant())
                .build();
    }
}
