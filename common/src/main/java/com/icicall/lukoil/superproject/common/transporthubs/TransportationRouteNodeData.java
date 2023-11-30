package com.icicall.lukoil.superproject.common.transporthubs;

import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

/**
 * Класс, содержащий данные транспортного узла в зависимости от присутствия данного узла в транспортном хабе.
 */
@Value
@Builder
public class TransportationRouteNodeData implements Serializable {
    /**
     * Id транспортного узла/хаба.
     */
    UUID id;
    /**
     * Признак того, что транспортный узел относится к транспортному хабу.
     */
    boolean isRelatedToTransportHub;
}
