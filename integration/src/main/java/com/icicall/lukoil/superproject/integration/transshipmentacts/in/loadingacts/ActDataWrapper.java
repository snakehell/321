package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ActData;

import java.util.List;
import java.util.UUID;

record ActDataWrapper(ActData actData,
                      List<LoadingActDto.Position> positions,
                      ShipmentCondition shipmentCondition,
                      TransportHub transportHub,
                      RouteNode transshipmentPoint,
                      UUID expenseInvoiceId,
                      String destinationPortCode,
                      boolean deleted) {
}
