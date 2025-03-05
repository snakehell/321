package com.icicall.lukoil.superproject.web.components.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDataDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.Constants;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.util.CollectionUtils;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractElementFieldsToCollection;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(TransshipmentActPositionsMultiSelectionPopup.COMPONENT_TYPE)
public class TransshipmentActPositionsMultiSelectionPopup extends UINamingContainer {

    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.transshipmentacts"
            + ".TransshipmentActPositionsMultiSelectionPopup";

    public boolean preparePopup(String username) {
        PopupFilters popupFilters = getPopupFilters();

        LocalDate sinceDate = getDateSince();
        if (sinceDate != null) {
            popupFilters.setSinceDate(sinceDate);
        }

        LocalDate tillDate = getDateTill();
        if (tillDate != null) {
            popupFilters.setTillDate(tillDate);
        }

        CargoType cargoType = getCargoType();
        if (cargoType != null) {
            popupFilters.setCargoType(cargoType);
        }

        ShipmentConditionDto shipmentCondition = getShipmentCondition();
        if (shipmentCondition != null) {
            popupFilters.setShipmentCondition(shipmentCondition);
        }

        List<TransshipmentActTypeDto> actTypes = getTransshipmentActTypes();
        if (!CollectionUtils.isEmpty(actTypes)) {
            popupFilters.setActTypes(actTypes);
        }

        String contractNumber = getContractNumber();
        if (contractNumber != null) {
            popupFilters.setContractNumber(contractNumber);
        }

        RouteNodeDto operationPoint = getOperationPoint();
        if (operationPoint != null) {
            popupFilters.setOperationPoint(operationPoint);
            popupFilters.setOperationPointName(operationPoint.getName());
        }

        CounterpartyDto producer = getProducer();
        if (producer != null) {
            popupFilters.setProducer(producer);
            popupFilters.setProducerName(producer.getName());
        }

        MaterialTechnicalResourceNodeDto product = getProduct();
        if (product != null) {
            popupFilters.setProduct(product);
            popupFilters.setProductName(product.getName());
        }

        popupFilters.setUsername(username);
        getPositions().clear();

        return true;
    }

    public TransshipmentActPositionSearchCriteria getSearchCriteria() {
        return getPopupFilters().toSearchCriteria();
    }

    public PopupFilters getPopupFilters() {
        PopupFilters popupFilters = (PopupFilters) getProperty(PropertyKeys.POPUP_FILTERS);

        if (popupFilters == null) {
            popupFilters = new PopupFilters();
            setPopupFilters(popupFilters);
        }

        return popupFilters;
    }

    public List<TransshipmentActPositionDataDto> getPositions() {
        List<TransshipmentActPositionDataDto> positions =
                (List<TransshipmentActPositionDataDto>) getProperty(PropertyKeys.TRANSSHIPMENT_ACT_POSITIONS);

        if (positions == null) {
            positions = new ArrayList<>();
            setPositions(positions);
        }

        return positions;
    }

    private Object getProperty(Serializable key) {
        Map<?, ?> map = (Map<?, ?>) getStateHelper().get(key);
        if (map != null) {
            return map.get(getClientId());
        }

        return null;
    }

    private void setPopupFilters(PopupFilters popupFilters) {
        setProperty(PropertyKeys.POPUP_FILTERS, popupFilters);
    }

    private void setPositions(List<TransshipmentActPositionDataDto> positions) {
        setProperty(PropertyKeys.TRANSSHIPMENT_ACT_POSITIONS, positions);
    }

    private void setProperty(Serializable key, Object value) {
        if (value == null) {
            getStateHelper().remove(key, getClientId());
        } else {
            getStateHelper().put(key, getClientId(), value);
        }
    }

    private LocalDate getDateSince() {
        return (LocalDate) getAttributes().get(Attributes.DATE_SINCE);
    }

    private LocalDate getDateTill() {
        return (LocalDate) getAttributes().get(Attributes.DATE_TILL);
    }

    private CargoType getCargoType() {
        return (CargoType) getAttributes().get(Attributes.CARGO_TYPE);
    }

    private ShipmentConditionDto getShipmentCondition() {
        return (ShipmentConditionDto) getAttributes().get(Attributes.SHIPMENT_CONDITION);
    }

    private MaterialTechnicalResourceNodeDto getProduct() {
        return (MaterialTechnicalResourceNodeDto) getAttributes().get(Attributes.PRODUCT);
    }

    private CounterpartyDto getProducer() {
        return (CounterpartyDto) getAttributes().get(Attributes.PRODUCER);
    }

    private String getContractNumber() {
        return (String) getAttributes().get(Attributes.CONTRACT_NUMBER);
    }

    private RouteNodeDto getOperationPoint() {
        return (RouteNodeDto) getAttributes().get(Attributes.OPERATION_POINT);
    }

    @SuppressWarnings("unchecked")
    private List<TransshipmentActTypeDto> getTransshipmentActTypes() {
        return (List<TransshipmentActTypeDto>) getAttributes().get(Attributes.TRANSSHIPMENT_ACT_TYPES);
    }

    private enum PropertyKeys {
        POPUP_FILTERS,
        TRANSSHIPMENT_ACT_POSITIONS
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    private static final class Attributes {
        private static final String DATE_SINCE = "dateSince";
        private static final String DATE_TILL = "dateTill";
        private static final String CARGO_TYPE = "cargoType";
        private static final String SHIPMENT_CONDITION = "shipmentCondition";
        private static final String PRODUCT = "product";
        private static final String PRODUCER = "producer";
        private static final String CONTRACT_NUMBER = "contractNumber";
        private static final String OPERATION_POINT = "operationPoint";
        private static final String TRANSSHIPMENT_ACT_TYPES = "transshipmentActTypes";
    }

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class PopupFilters implements Serializable {
        LocalDate sinceDate;
        LocalDate tillDate;
        CargoType cargoType;
        ShipmentConditionDto shipmentCondition;
        String documentNumber;
        List<TransshipmentActTypeDto> actTypes;
        RouteNodeDto operationPoint;
        String operationPointName;
        CounterpartyDto producer;
        String producerName;
        LocalDate shipmentDateSince;
        LocalDate shipmentDateTill;
        String shipmentDocumentNumber;
        String shipmentVehicleNumber;
        MaterialTechnicalResourceNodeDto product;
        String productName;
        String contractNumber;
        String customsCargoDeclaration;
        String username;

        TransshipmentActPositionSearchCriteria toSearchCriteria() {
            val documentNumbers = StringUtils.split(
                    strip(documentNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val shipmentDocumentNumbers = StringUtils.split(
                    strip(shipmentDocumentNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val shipmentVehicleNumbers = StringUtils.split(
                    strip(shipmentVehicleNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);

            return TransshipmentActPositionSearchCriteria.builder()
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .cargoType(cargoType)
                    .shipmentConditionId(extractField(shipmentCondition, ShipmentConditionDto::getId))
                    .documentNumbers(documentNumbers)
                    .actTypeIds(extractElementFieldsToCollection(actTypes, TransshipmentActTypeDto::getId,
                            ArrayList::new))
                    .operationPointId(extractField(operationPoint, RouteNodeDto::getId))
                    .operationPointName(operationPointName)
                    .producerId(extractField(producer, CounterpartyDto::getId))
                    .producerName(producerName)
                    .shipmentDateSince(shipmentDateSince)
                    .shipmentDateTill(shipmentDateTill)
                    .shipmentDocumentNumbers(shipmentDocumentNumbers)
                    .shipmentVehicleNumbers(shipmentVehicleNumbers)
                    .productId(extractField(product, MaterialTechnicalResourceNodeDto::getId))
                    .productName(productName)
                    .contractNumber(contractNumber)
                    .customsCargoDeclaration(customsCargoDeclaration)
                    .username(username)
                    .build();
        }
    }
}
