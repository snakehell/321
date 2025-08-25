package com.icicall.lukoil.superproject.web.validators;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.StringUtils;
import org.primefaces.model.file.UploadedFile;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.web.utils.Constants.MAX_FILE_SIZE_IN_BYTES;

@Component
@RequestScope
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SimpleExcelUploadValidator implements Validator<UploadedFile> {

    ResourceBundle messagesBundle;

    @Override
    public void validate(FacesContext context, UIComponent component, UploadedFile file) throws ValidatorException {
        if (file == null || StringUtils.isEmpty(file.getFileName())) {
            String message = messagesBundle.getString("fileNotSelected");
            throw new ValidatorException(new FacesMessage(message));
        }

        long fileSize = file.getSize();
        if (fileSize > MAX_FILE_SIZE_IN_BYTES) {
            String message = messagesBundle.getString("unableToUploadFileDueToMaxFileSize");
            throw new ValidatorException(new FacesMessage(message));
        }

        if (!isValidFileExtension(file.getFileName())) {
            String message = messagesBundle.getString("invalidFileExtension");
            throw new ValidatorException(new FacesMessage(message));
        }
    }

    private boolean isValidFileExtension(String fileName) {
        String lowerCaseFileName = fileName.toLowerCase();
        return lowerCaseFileName.endsWith(".xlsx") || lowerCaseFileName.endsWith(".xls");
    }
}
