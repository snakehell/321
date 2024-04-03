package com.icicall.lukoil.superproject.web.dictionaries.responsiblepersons;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.user.UserDto;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsService;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.dictionaries.responsiblepersons.authorities.AuthorityEditor;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.time.Duration;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;
import static java.text.MessageFormat.format;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ResponsiblePersonEditor implements EditorController<ResponsiblePersonDto> {

    final ResponsiblePersonsService service;
    final ResourceBundle messagesBundle;
    final AuthorityEditor authorityEditor;
    final ResponsiblePersonsService responsiblePersonsService;
    final ResourceBundle enumsBundle;

    @Getter
    ResponsiblePersonDto responsiblePerson;

    @Getter
    @Setter
    UserDto user;

    @Override
    public void prepare(ResponsiblePersonDto responsiblePerson) {
        authorityEditor.close();

        this.responsiblePerson = responsiblePerson;
        this.user = UserDto.builder()
                .login(responsiblePerson.getLogin())
                .build();
    }

    @Override
    public void save() {
        service.save(responsiblePerson);
    }

    public AuthorityDto createAuthority() {
        return AuthorityDto.builder()
                .id(UUID.randomUUID())
                .responsiblePerson(responsiblePerson)
                .build();
    }

    public void removeAuthority(AuthorityDto authority) {
        responsiblePerson.getAuthorities().remove(authority);
    }

    public void validate() {
        if (authorityEditor.isOpened()) {
            Toasts.showError(messagesBundle.getString("saveAuthorityBeforeParent"));
            Faces.validationFailed();
        }

        String existingPrintedFormAuthoritiesByDefault = isPrintedFormAuthoritiesAlreadyHaveByDefaultSignatory();

        if (!StringUtils.isBlank(existingPrintedFormAuthoritiesByDefault)) {
            Toasts.showError(format(messagesBundle.getString("printedFormAuthorityAlreadyHasByDefaultSigner"),
                    existingPrintedFormAuthoritiesByDefault), Duration.ofSeconds(10));
            Faces.validationFailed();
        }
    }

    private String isPrintedFormAuthoritiesAlreadyHaveByDefaultSignatory() {
        Set<PrintedFormAuthority> printedFormAuthoritiesByDefault = responsiblePerson.getAuthorities()
                .stream()
                .filter(AuthorityDto::getByDefault)
                .map(AuthorityDto::getPrintedFormAuthority)
                .collect(Collectors.toSet());

        val existingPrintedFormAuthoritiesByDefault = responsiblePersonsService.findPrintedFormAuthoritiesByDefault(
                printedFormAuthoritiesByDefault, responsiblePerson.getId());

        if (existingPrintedFormAuthoritiesByDefault.isEmpty()) {
            return null;
        }

        return formatPrintedAuthorities(existingPrintedFormAuthoritiesByDefault);
    }

    private String formatPrintedAuthorities(List<PrintedFormAuthority> existingPrintedFormAuthoritiesByDefault) {
        StringJoiner formattedAuthorities = new StringJoiner(", ");

        existingPrintedFormAuthoritiesByDefault
                .forEach(a -> formattedAuthorities.add(getEnumDescriptionFromBundle(enumsBundle, a)));

        return formattedAuthorities.toString();
    }

    public void onUserChange() {
        if (user == null) {
            responsiblePerson.setLogin(null);
        } else {
            responsiblePerson.setEmail(user.getEmail());
            responsiblePerson.setName(user.getFirstName());
            responsiblePerson.setMiddleName(user.getMiddleName());
            responsiblePerson.setLogin(user.getLogin());
            responsiblePerson.setLastName(user.getLastName());
            responsiblePerson.setPhone(user.getPhone());
        }
    }
}
