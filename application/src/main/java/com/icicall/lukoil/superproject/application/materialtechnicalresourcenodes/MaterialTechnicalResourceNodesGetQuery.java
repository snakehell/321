package com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes;

import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface MaterialTechnicalResourceNodesGetQuery {

    List<MaterialTechnicalResourceNodeDto> perform(@NotNull MaterialTechnicalResourceNodeSearchCriteria searchCriteria);

}
