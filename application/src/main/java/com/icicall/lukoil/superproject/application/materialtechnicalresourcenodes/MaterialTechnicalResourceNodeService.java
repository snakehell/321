package com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes;

import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceNodeService {
    MaterialTechnicalResourceNodesGetQuery materialTechnicalResourceNodesGetQuery;

    public List<MaterialTechnicalResourceNodeDto> getAllWithoutEmptyClasses(
            @NonNull MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        return materialTechnicalResourceNodesGetQuery.perform(searchCriteria);
    }
}
