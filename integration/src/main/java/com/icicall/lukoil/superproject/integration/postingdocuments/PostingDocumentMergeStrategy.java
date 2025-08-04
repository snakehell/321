package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ResourceBundle;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostingDocumentMergeStrategy implements DtoMergeStrategy<PostingDocumentDto, TransshipmentAct> {
    ResourceBundle messagesBundle;

    @Override
    public void merge(PostingDocumentDto dto, TransshipmentAct entity, Status.Builder<TransshipmentAct> status) {

    }
}
