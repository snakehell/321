package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.planbatches.ObjectChangesTracker;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

/**
 * Трекер отслеживания изменений списка Доп. документов в Первичном документе.
 */
@Component
public class TransshipmentActAdditionalDocumentsChangesTracker implements ObjectChangesTracker {

    public ComparedObjectBuilder get(TransshipmentActDto transshipmentAct) {
        return () -> new TransshipmentActFieldValuesHolder(transshipmentAct);
    }

    /**
     * Класс, для хранения состояния сущности.
     */
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @EqualsAndHashCode
    protected static class TransshipmentActFieldValuesHolder implements ComparedObject {
        String entityId;
        String additionalDocuments;

        TransshipmentActFieldValuesHolder(TransshipmentActDto transshipmentAct) {
            if (transshipmentAct != null) {
                this.entityId = extractField(transshipmentAct.getId(), Object::toString);
                this.additionalDocuments = extractAdditionalDocuments(transshipmentAct.getAdditionalDocuments());
            }
        }

        private String extractAdditionalDocuments(Collection<AdditionalDocumentDto> additionalDocuments) {
            return additionalDocuments.stream()
                    .map(this::stringifyDocument)
                    .collect(Collectors.joining(";"));
        }

        private String stringifyDocument(AdditionalDocumentDto document) {
            if (document == null) {
                return "";
            }

            return String.join(",",
                    Objects.toString(document.getId(), ""),
                    Objects.toString(document.getType(), ""),
                    Objects.toString(document.getNumber(), ""),
                    Objects.toString(document.getDate(), ""),
                    Objects.toString(document.getStampDate(), ""),
                    Objects.toString(document.getOriginalsNumber(), ""));
        }
    }
}
