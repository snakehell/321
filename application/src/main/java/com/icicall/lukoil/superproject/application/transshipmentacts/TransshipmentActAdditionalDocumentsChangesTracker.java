package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.planbatches.ObjectChangesTracker;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocument;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

/**
 * Трекер отслеживания изменений списка Доп. документов в Первичном документе.
 */
@Component
public class TransshipmentActAdditionalDocumentsChangesTracker implements ObjectChangesTracker {

    public ComparedObjectBuilder get(TransshipmentActDto transshipmentAct) {
        TransshipmentActFieldValuesHolder holder =  new TransshipmentActFieldValuesHolder(transshipmentAct);
        return () -> holder;
    }

    public ComparedObjectBuilder get(TransshipmentAct transshipmentAct) {
        TransshipmentActFieldValuesHolder holder =  new TransshipmentActFieldValuesHolder(transshipmentAct);
        return () -> holder;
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
                this.additionalDocuments = extractAdditionalDocuments(transshipmentAct.getAdditionalDocuments(),
                        this::stringifyDocument);
            }
        }

        TransshipmentActFieldValuesHolder(TransshipmentAct transshipmentAct) {
            if (transshipmentAct != null) {
                this.entityId = extractField(transshipmentAct.getId(), Object::toString);
                this.additionalDocuments = extractAdditionalDocuments(transshipmentAct.getAdditionalDocuments(),
                        this::stringifyDocument);
            }
        }

        private <T> String extractAdditionalDocuments(Collection<T> additionalDocuments,
                                                      Function<T, String> mapper) {
            return additionalDocuments.stream()
                    .map(mapper)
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

        private String stringifyDocument(AdditionalDocument document) {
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
