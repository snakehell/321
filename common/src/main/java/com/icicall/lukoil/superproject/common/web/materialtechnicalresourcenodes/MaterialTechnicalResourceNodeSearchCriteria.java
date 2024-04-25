package com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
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
    CargoType cargoType;
    boolean onlySelectable;
    boolean needToRestriction;
}
