package com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments;

import com.icicall.ideal.integrator.importer.api.DtoValidationStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.integration.utils.StatusUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.validation.Validator;

import java.util.ResourceBundle;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostingDocumentValidationStrategy implements DtoValidationStrategy<PostingDocumentDtoWrapper> {
    DtoValidationStrategy<PostingDocumentDto> jsr303Validator;
    ResourceBundle messagesBundle;

    public PostingDocumentValidationStrategy(Validator validator, ResourceBundle messagesBundle) {
        this.jsr303Validator = DtoValidation.jsr303(validator);
        this.messagesBundle = messagesBundle;
    }

    @Override
    public void validate(PostingDocumentDtoWrapper dto, Status.Builder status) {
        if (!dto.hasImportSetting()) {
            status.addInfo(messagesBundle.getString("unknownTransshipmentActIntegrationImportSettings"));
            StatusUtils.addImportSkippedMessage(status);
        } else {
            jsr303Validator.validate(dto.getPostingDocument(), status);
        }
    }
}
