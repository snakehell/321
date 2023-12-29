package com.icicall.lukoil.superproject.application.transshipmentacts;

import javax.validation.constraints.NotNull;
import java.util.UUID;

public interface TransshipmentActHasLinkedDocumentsQuery {
    boolean perform(@NotNull UUID actId);
}
