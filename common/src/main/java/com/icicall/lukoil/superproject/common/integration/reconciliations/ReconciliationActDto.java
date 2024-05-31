package com.icicall.lukoil.superproject.common.integration.reconciliations;

import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ReconciliationActDto implements Serializable {
    @EqualsAndHashCode.Include
    String entityId;
    String serializedBody;
    TransferStatus status;
}
