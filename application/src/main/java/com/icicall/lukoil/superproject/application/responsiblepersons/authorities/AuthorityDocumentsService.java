package com.icicall.lukoil.superproject.application.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthorityDocumentsService {
    AuthorityDocuments authorityDocuments;
    AuthorityDocumentFullMapper mapper;

    public List<AuthorityDocumentDto> getAll(@NonNull AuthorityDocumentSearchCriteria searchCriteria) {
        return authorityDocuments.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }
}
