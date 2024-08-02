package com.icicall.lukoil.superproject.common.web.transporthubs;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransportHubReportDto {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    boolean active;
    CargoType cargoType;
    String routeNodeCode;
    String routeNodeName;
    String shipmentConditionName;
}
