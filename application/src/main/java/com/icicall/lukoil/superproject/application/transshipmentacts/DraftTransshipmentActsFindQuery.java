package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import lombok.NonNull;

import java.util.Collection;
import java.util.UUID;

public interface DraftTransshipmentActsFindQuery {

    Collection<DocumentInfo> perform(@NonNull Collection<UUID> ids);
}
