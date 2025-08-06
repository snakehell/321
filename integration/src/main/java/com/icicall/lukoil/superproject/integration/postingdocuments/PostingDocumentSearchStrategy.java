package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostingDocumentSearchStrategy implements EntitySearchStrategy<PostingDocumentDto, TransshipmentAct> {

    @Override
    public TransshipmentAct findCorrespondingEntity(PostingDocumentDto dto,
                                                    Status.Builder<TransshipmentAct> status) {
        return null;
    }
}
