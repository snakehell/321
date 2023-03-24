package com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MaterialTechnicalResourceNodeSearchCriteria {
    String username;
    String nameTemplate;
    String code;
    boolean filterEmptyNodes;
    MaterialTechnicalResourceNodeDocumentType documentType;
}
