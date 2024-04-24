package com.icicall.lukoil.superproject.common.utils;

import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import lombok.experimental.UtilityClass;

import java.util.List;

@UtilityClass
public class AuthoritiesUtils {

    public ResponsiblePersonDto chooseAppropriatePerson(List<ResponsiblePersonDto> persons,
                                                        PrintedFormAuthority printedFormAuthority) {
        // если список пустой, сразу возвращаем null
        if (persons.size() == 0) {
            return null;
        }

        // если нашлось лишь одно ответственное лицо, выбираем его сразу
        if (persons.size() == 1) {
            return persons.get(0);
        }

        // иначе ищем отв. лицо, у которого есть полномочие по данной печатной форме с признаком "по умолчанию"
        return persons.stream()
                .filter(person -> person.getAuthorities()
                        .stream()
                        .anyMatch(a -> a.getPrintedFormAuthority().equals(printedFormAuthority) && a.getByDefault()))
                .findFirst()
                .orElse(null);
    }

    public AuthorityDocumentDto chooseAppropriateAuthorityDocument(List<AuthorityDocumentDto> documents) {
        // подставляем значение, только если доступно лишь одно значение
        return documents.size() == 1
                ? documents.get(0)
                : null;
    }
}
