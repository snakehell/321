package com.icicall.lukoil.superproject.web.components.shipments;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActChooserDto;
import lombok.val;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(ShipmentChooser.COMPONENT_TYPE)
public class ShipmentChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.shipments.ShipmentChooser";

    public void init() {
        LocalDate dateSince = DateUtils.getStartOfCurrentMonth().minusMonths(1);
        setShipmentDateSince(dateSince);

        LocalDate dateTill = DateUtils.getEndOfCurrentMonth();
        setShipmentDateTill(dateTill);
    }

    public ShipmentSearchCriteria getSearchCriteria(@NotBlank String username) {
        RouteNodeDto destinationStation = getDestinationStation();
        CounterpartyDto refinery = getRefinery();
        MaterialTechnicalResourceNodeDto mtrNode = getMaterialTechnicalResource();
        ShipmentConditionDto shipmentCondition = getShipmentConditionType();
        TransshipmentActChooserDto transshipmentAct = getTransshipmentAct();

        return ShipmentSearchCriteria.builder()
                .destinationStationId(destinationStation == null
                        ? null
                        : destinationStation.getId())
                .destinationStationName(destinationStation == null
                        ? strip(getDestinationStationNameTemplateValue())
                        : null)
                .refineryId(refinery == null
                        ? null
                        : refinery.getId())
                .refineryName(refinery == null
                        ? strip(getRefineryNameTemplateValue())
                        : null)
                .materialTechnicalResourceId(mtrNode == null
                        ? null
                        : mtrNode.getId())
                .materialTechnicalResourceName(mtrNode == null
                        ? strip(getMaterialTechnicalResourceNameTemplateValue())
                        : null)
                .shipmentConditionId(shipmentCondition == null
                        ? null
                        : shipmentCondition.getId())
                .actId(transshipmentAct == null
                        ? null
                        : transshipmentAct.getId())
                .actNumber(transshipmentAct == null
                        ? strip(getTransshipmentActNumberTemplate())
                        : null)
                .vehicleNumber(strip(getVehicleNumberTemplate()))
                .shippingDocumentNumber(strip(getShippingDocumentNumberTemplate()))
                .shipmentDateSince(getShipmentDateSince())
                .shipmentDateTill(getShipmentDateTill())
                .shipmentRequest(strip(getShipmentRequestTemplate()))
                .username(username)
                .onlyActive(true)
                .filledTransshipmentStations(true)
                .restricted(isRestricted())
                .build();
    }

    public String getDestinationStationNameTemplate() {
        RouteNodeDto destinationStation = getDestinationStation();
        if (destinationStation != null) {
            val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
            return destinationStation.getLocalizedName(locale);
        }

        return getDestinationStationNameTemplateValue();
    }

    private String getDestinationStationNameTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.destinationStationNameTemplate);
    }

    public void setDestinationStationNameTemplate(String destinationStationNameTemplate) {
        getStateHelper().put(PropertyKeys.destinationStationNameTemplate, destinationStationNameTemplate);
    }

    public String getRefineryNameTemplate() {
        CounterpartyDto refinery = getRefinery();
        if (refinery != null) {
            val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
            return refinery.getLocalizedName(locale);
        }

        return getRefineryNameTemplateValue();
    }

    private String getRefineryNameTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.refineryNameTemplate);
    }

    public void setRefineryNameTemplate(String refineryNameTemplate) {
        getStateHelper().put(PropertyKeys.refineryNameTemplate, refineryNameTemplate);
    }

    public String getMaterialTechnicalResourceNameTemplate() {
        MaterialTechnicalResourceNodeDto mtrNode = getMaterialTechnicalResource();
        if (mtrNode != null) {
            val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
            return mtrNode.getLocalizedName(locale);
        }

        return getMaterialTechnicalResourceNameTemplateValue();
    }

    private String getMaterialTechnicalResourceNameTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.materialTechnicalResourceNameTemplate);
    }

    public void setMaterialTechnicalResourceNameTemplate(String materialTechnicalResourceNameTemplate) {
        getStateHelper().put(PropertyKeys.materialTechnicalResourceNameTemplate, materialTechnicalResourceNameTemplate);
    }

    public ShipmentConditionDto getShipmentConditionType() {
        if (getShipmentCondition() != null) {
            return getShipmentCondition();
        }

        return (ShipmentConditionDto) getStateHelper().get(PropertyKeys.shipmentConditionType);
    }

    public void setShipmentConditionType(ShipmentConditionDto shipmentConditionType) {
        getStateHelper().put(PropertyKeys.shipmentConditionType, shipmentConditionType);
    }

    public String getVehicleNumberTemplate() {
        return (String) getStateHelper().get(PropertyKeys.vehicleNumberTemplate);
    }

    public void setVehicleNumberTemplate(String template) {
        getStateHelper().put(PropertyKeys.vehicleNumberTemplate, template);
    }

    public String getShippingDocumentNumberTemplate() {
        return (String) getStateHelper().get(PropertyKeys.shippingDocumentNumberTemplate);
    }

    public void setShippingDocumentNumberTemplate(String template) {
        getStateHelper().put(PropertyKeys.shippingDocumentNumberTemplate, template);
    }

    public LocalDate getShipmentDateSince() {
        return (LocalDate) getStateHelper().get(PropertyKeys.shipmentDateSince);
    }

    public void setShipmentDateSince(LocalDate date) {
        getStateHelper().put(PropertyKeys.shipmentDateSince, date);
    }

    public LocalDate getShipmentDateTill() {
        return (LocalDate) getStateHelper().get(PropertyKeys.shipmentDateTill);
    }

    public void setShipmentDateTill(LocalDate date) {
        getStateHelper().put(PropertyKeys.shipmentDateTill, date);
    }

    public String getShipmentRequestTemplate() {
        return (String) getStateHelper().get(PropertyKeys.shipmentRequestTemplate);
    }

    public void setShipmentRequestTemplate(String template) {
        getStateHelper().put(PropertyKeys.shipmentRequestTemplate, template);
    }

    private ShipmentConditionDto getShipmentCondition() {
        return (ShipmentConditionDto) getStateHelper().eval(PropertyKeys.shipmentCondition);
    }

    private MaterialTechnicalResourceNodeDto getMaterialTechnicalResource() {
        return (MaterialTechnicalResourceNodeDto) getStateHelper().eval(PropertyKeys.materialTechnicalResource);
    }

    private CounterpartyDto getRefinery() {
        return (CounterpartyDto) getStateHelper().eval(PropertyKeys.refinery);
    }

    private RouteNodeDto getDestinationStation() {
        return (RouteNodeDto) getStateHelper().eval(PropertyKeys.destinationStation);
    }

    public String getTransshipmentActNumberTemplate() {
        TransshipmentActChooserDto transshipmentAct = getTransshipmentAct();
        if (transshipmentAct != null) {
            return transshipmentAct.getNumber();
        }

        return getTransshipmentActNumberTemplateValue();
    }

    private String getTransshipmentActNumberTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.transshipmentActNumberTemplate);
    }

    public void setTransshipmentActNumberTemplate(String destinationStationNameTemplate) {
        getStateHelper().put(PropertyKeys.transshipmentActNumberTemplate, destinationStationNameTemplate);
    }

    private TransshipmentActChooserDto getTransshipmentAct() {
        return (TransshipmentActChooserDto) getStateHelper().eval(PropertyKeys.transshipmentAct);
    }

    private boolean isRestricted() {
        return (boolean) getAttributes().get("restricted");
    }

    private enum PropertyKeys {
        destinationStation,
        destinationStationNameTemplate,
        refinery,
        refineryNameTemplate,
        materialTechnicalResource,
        materialTechnicalResourceNameTemplate,
        shipmentCondition,
        shipmentConditionType,
        vehicleNumberTemplate,
        shippingDocumentNumberTemplate,
        shipmentDateSince,
        shipmentDateTill,
        shipmentRequestTemplate,
        transshipmentAct,
        transshipmentActNumberTemplate
    }
}
