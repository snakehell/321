package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;

public interface AlreadyReceivedTransshipmentActsFindQuery {
    boolean perform(TransshipmentActSearchCriteria searchCriteria);
}
