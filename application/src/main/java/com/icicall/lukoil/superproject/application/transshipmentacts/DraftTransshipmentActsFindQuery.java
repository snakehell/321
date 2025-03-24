package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActContent;
import lombok.NonNull;

import java.util.Collection;
import java.util.UUID;

public interface DraftTransshipmentActsFindQuery {

    Collection<TransshipmentActContent> perform(@NonNull Collection<UUID> ids);
}
