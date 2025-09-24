package com.icicall.lukoil.superproject.integration.transshipmentacts.out;

import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.SalesMarket;
import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerName;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.ActionType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPositionCode;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.Builder;
import lombok.Value;
import org.springframework.data.util.Optionals;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.tankers.TankerNameByDateMatcher.findByDate;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.domain.main.EntityCodeType.OUTBOUND;
import static com.icicall.lukoil.superproject.integration.utils.Constants.PIPE_VEHICLE_NUMBER;

@Value
@Builder
public class PositionGroupData {
    //TODO: get rid
    /**
     * Временное поле для корректной группировки позиций актов по нефти.
     */
    String code;
    String order;
    Integer orderPosition;
    UUID material;
    String materialCode;
    String planBatch;
    String vehicleCode;
    String vehicleNumber;
    Boolean routeChangeIndicator;
    UUID uom;
    String uomCode;
    String vehicleNameId;
    String vehicleImo;
    String vehicleNameIdPrevious;
    UUID shippingDocumentId;
    String routeTelegram;
    LocalDate routeTelegramDate;
    String containerNumber;
    String ccd;
    String actNumberPrevious;
    LocalDate actDatePrevious;
    String vehicleCodePrevious;
    String vehicleNumberPrevious;
    String inventoryCode;

    public static PositionGroupData of(TransshipmentActPosition position,
                                Optional<PreviousStageTransshipmentActData> previousActData) {
        final TransshipmentAct transshipmentAct = position.getTransshipmentAct();
        final boolean pipeTransportation =
                transshipmentAct.getShipmentCondition().getTransportationType() == TransportationType.PIPE;
        final boolean waterShipmentCondition =
                transshipmentAct.getShipmentCondition().getTransportationType() == TransportationType.WATER;

        PositionGroupDataBuilder builder = PositionGroupData.builder();

        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            builder.code(extractField(position.getCode(OUTBOUND),
                    TransshipmentActPositionCode::getValue,
                    position.getId().toString()));
        }

        if (pipeTransportation) {
            builder.vehicleNumber(PIPE_VEHICLE_NUMBER);
        }

        boolean inventorySurplus = position.getInventoryPositionSurplus() != null
                && position.getPreviousTransshipmentAct() == null;

        Optional<Shipment> foundShipment =
                Optionals.firstNonEmpty(() -> Optional.ofNullable(position.getShipment()),
                        () -> Optional.ofNullable(position.getInventoryPositionSurplus())
                                .filter(p -> inventorySurplus)
                                .map(InventoryPosition::getShipment));

        if (foundShipment.isPresent()) {
            Shipment shipment = foundShipment.get();

            if (SalesMarket.EXPORT == shipment.getSalesMarket()) {
                builder.order(shipment.getOrderNumberLukoil());

                if (StringUtils.hasText(shipment.getOrderPositionLukoil())) {
                    Integer orderPosition;
                    try {
                        orderPosition = Integer.parseInt(shipment.getOrderPositionLukoil());
                    } catch (NumberFormatException e) {
                        orderPosition = null;
                    }
                    builder.orderPosition(orderPosition);
                }
            } else {
                builder.order(shipment.getShipmentRequest());
            }

            if (!pipeTransportation
                    && position.getPreviousTransshipmentAct() == null
                    && !inventorySurplus) {
                builder.vehicleNumber(shipment.getVehicleNumber());
            }
        }

        previousActData.ifPresent(d -> {
            builder.actNumberPrevious(d.getActNumber())
                    .actDatePrevious(d.getActDate())
                    .vehicleNameIdPrevious(d.getVehicleNameId())
                    .vehicleNumberPrevious(d.isPipeTransportation()
                            ? PIPE_VEHICLE_NUMBER
                            : d.getVehicleNumber())
                    .vehicleCodePrevious(d.getVehicleCode());

            if (transshipmentAct.getActType().getActionType() == ActionType.RECEIPT) {
                builder.vehicleCode(d.getVehicleCode())
                        .vehicleNumber(d.isPipeTransportation()
                                ? PIPE_VEHICLE_NUMBER
                                : d.getVehicleNumber())
                        .vehicleNameId(d.getVehicleNameId());
            }
        });

        if (inventorySurplus) {
            Inventory inventory = position.getInventoryPositionSurplus().getInventory();

            builder.inventoryCode(position.getInventoryPositionSurplus().getExternalCode())
                    .actNumberPrevious(inventory.getNumber())
                    .actDatePrevious(inventory.getDate())
                    .vehicleNumberPrevious(null)
                    .vehicleCodePrevious(null);
        }

        if (transshipmentAct.getMaterial() != null) {
            MaterialTechnicalResource material = transshipmentAct.getMaterial();

            builder.material(material.getId())
                    .materialCode(material.getCode());
        }

        if (position.getPlanBatch() != null) {
            PlanBatch positionPlanBatch = position.getPlanBatch();

            if (positionPlanBatch.getCargoType() == CargoType.OIL
                    || positionPlanBatch.getCargoType() == CargoType.GAS_CONDENSATE) {
                builder.planBatch(positionPlanBatch.getId().toString());
            }

            if (pipeTransportation && positionPlanBatch.getBusinessOperation().isTransportable()) {
                Optional.ofNullable(positionPlanBatch.getShippingDocument())
                        .ifPresent(shippingDocument -> builder.shippingDocumentId(shippingDocument.getId())
                                .routeTelegram(shippingDocument.getRouteTelegramNumber())
                                .routeTelegramDate(shippingDocument.getRouteTelegramDate()));
            }
        }

        if (waterShipmentCondition && transshipmentAct.getTanker() != null) {
            fillVehicleData(builder, transshipmentAct.getTanker(), transshipmentAct.getDate());
        }

        if (StringUtils.hasText(transshipmentAct.getVehicleNumber())) {
            builder.vehicleNumber(transshipmentAct.getVehicleNumber());
        }

        if (StringUtils.hasText(position.getCustomsCargoDeclaration())) {
            builder.ccd(position.getCustomsCargoDeclaration());
        }

        if (transshipmentAct.getSalesOrder() != null) {
            builder.order(transshipmentAct.getSalesOrder().getCode());

            if (transshipmentAct.getSalesOrderPosition() != null) {
                builder.orderPosition(transshipmentAct.getSalesOrderPosition().getPositionNumber());
            }
        }

        builder.routeChangeIndicator(EntityUtils.convertSign(position.getRouteChangeIndicator()))
                .uom(position.getAmount().getUom().getId())
                .uomCode(position.getAmount().getUom().getCode())
                .containerNumber(position.getContainerNumber());

        return builder.build();
    }

    private static void fillVehicleData(PositionGroupDataBuilder builder, Tanker tanker, LocalDate date) {
        if (tanker != null) {
            builder.vehicleCode(tanker.getId().toString());

            if (tanker.getImo() != null) {
                builder.vehicleImo(tanker.getImo().toString());
            }

            TankerName tankerName = getTankerNameByDate(tanker, date);

            if (tankerName != null) {
                builder.vehicleNumber(tankerName.getName())
                        .vehicleNameId(tankerName.getId().toString());
            }
        }
    }

    private static TankerName getTankerNameByDate(Tanker tanker, LocalDate date) {
        if (tanker == null) {
            return null;
        }

        List<TankerName> tankerNames = tanker.getTankerNames();

        if (tankerNames == null || tankerNames.isEmpty()) {
            return null;
        }

        TankerName lastElement = tankerNames.stream()
                .max(Comparator.comparing(TankerName::getSinceDate))
                .get();

        if (date == null || lastElement.getSinceDate().compareTo(date) <= 0) {
            return lastElement;
        }

        return findByDate(tankerNames, TankerName::getSinceDate, TankerName::getTillDate, date)
                .orElse(null);
    }
}
