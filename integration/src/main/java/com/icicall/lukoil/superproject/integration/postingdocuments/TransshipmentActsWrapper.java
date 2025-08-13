package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsWrapper {
    Map<PostingDocumentDtoWrapper.ActData, TransshipmentAct> transshipmentActs = new HashMap<>();

    TransshipmentAct add(@NonNull PostingDocumentDtoWrapper.ActData actData, TransshipmentAct transshipmentAct) {
        return transshipmentActs.put(actData, transshipmentAct);
    }

    Optional<TransshipmentAct> find(@NonNull PostingDocumentDtoWrapper.ActData actData) {
        return Optional.ofNullable(transshipmentActs.get(actData));
    }

    TransshipmentAct remove(@NonNull PostingDocumentDtoWrapper.ActData actData) {
        return transshipmentActs.remove(actData);
    }

    Collection<TransshipmentAct> getTransshipmentActs() {
        return transshipmentActs.values();
    }
}
