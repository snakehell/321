package com.icicall.lukoil.superproject.web.dictionaries.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.validators.PeriodValidator;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.HashSet;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AuthorityEditor {
    final AuthorityCopyStrategy copyStrategy;
    final ResourceBundle messagesBundle;

    @Getter
    AuthorityDto authority;

    @Getter
    boolean opened;

    public void close() {
        opened = false;
    }

    public void open() {
        opened = true;
    }

    public void prepare(@NonNull AuthorityDto authority) {
        this.authority = copyStrategy.copy(authority);
    }

    public void createAuthorityDocument() {
        AuthorityDocumentDto document = AuthorityDocumentDto.builder()
                .id(UUID.randomUUID())
                .authority(authority)
                .build();

        authority.getDocuments().add(document);
    }

    public void removeAuthorityDocument(AuthorityDocumentDto document) {
        authority.getDocuments().remove(document);
    }

    public void save() {
        if (isNumberNotUnique()) {
            ToastAssistant.showError(messagesBundle.getString("documentNumberAlreadyUsed"));
            return;
        }

        if (isAuthorityAlreadyUsed()) {
            ToastAssistant.showError(messagesBundle.getString("authorityAlreadyUsed"));
            return;
        }

        authority.getResponsiblePerson()
                .getAuthorities()
                .remove(authority);

        authority.getResponsiblePerson()
                .getAuthorities()
                .add(authority);

        Ajax.oncomplete("closeAuthorityEditor()");
    }

    private boolean isNumberNotUnique() {
        if (authority.getDocuments().isEmpty()) {
            return false;
        }

        Set<DocumentNumber> documentNumbers = new HashSet<>();

        for (AuthorityDocumentDto document : authority.getDocuments()) {
            DocumentNumber documentNumber = new DocumentNumber(document.getDocumentType(), document.getNumber());

            if (!documentNumbers.add(documentNumber)) {
                return true;
            }
        }

        return false;
    }

    private boolean isAuthorityAlreadyUsed() {
        ResponsiblePersonDto responsiblePerson = authority.getResponsiblePerson();

        return responsiblePerson.getAuthorities()
                .stream()
                .filter(a -> !authority.equals(a))
                .map(AuthorityDto::getPrintedFormAuthority)
                .anyMatch(t -> t.equals(authority.getPrintedFormAuthority()));
    }

    public void onTillDateChange(AuthorityDocumentDto document) {
        String validationMessage = PeriodValidator.isSinceAfterTill(document.getSinceDate(), document.getTillDate())
                ? "invalidTillDateBeforeSince"
                : null;

        if (!StringUtils.isBlank(validationMessage)) {
            ToastAssistant.showError(messagesBundle.getString(validationMessage));
            document.setTillDate(null);
        }
    }

    public void onSinceDateChange(AuthorityDocumentDto document) {
        String validationMessage = PeriodValidator.isSinceAfterTill(document.getSinceDate(), document.getTillDate())
                ? "invalidSinceDateAfterTill"
                : null;

        if (!StringUtils.isBlank(validationMessage)) {
            ToastAssistant.showError(messagesBundle.getString(validationMessage));
            document.setSinceDate(null);
        }
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @EqualsAndHashCode
    private static class DocumentNumber {
        DocumentType documentType;
        String number;
    }
}
