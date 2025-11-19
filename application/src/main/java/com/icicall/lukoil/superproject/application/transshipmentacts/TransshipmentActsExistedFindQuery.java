package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActExistedSearchCriteria;

public interface TransshipmentActsExistedFindQuery {

    boolean perform(TransshipmentActExistedSearchCriteria searchCriteria);
}
