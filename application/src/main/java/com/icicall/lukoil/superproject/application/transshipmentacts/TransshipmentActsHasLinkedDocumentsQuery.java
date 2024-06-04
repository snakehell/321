package com.icicall.lukoil.superproject.application.transshipmentacts;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

public interface TransshipmentActsHasLinkedDocumentsQuery {

    boolean perform(@NotEmpty List<UUID> actIds);
}
