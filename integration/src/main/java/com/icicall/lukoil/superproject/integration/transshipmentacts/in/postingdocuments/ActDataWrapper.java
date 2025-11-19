package com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments;

import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ActData;

import java.util.List;

record ActDataWrapper(ActData actData,
                      List<PostingDocumentDto.Acceptance> positions,
                      PostingDocumentDtoWrapper postingDocumentData) {
    boolean isWater() {
        return postingDocumentData.getShipmentCondition().getTransportationType() == TransportationType.WATER;
    }

    boolean isDeleted() {
        return postingDocumentData.isDeleted();
    }

    RouteNode getTransshipmentPoint() {
        return postingDocumentData.getTransshipmentPoint();
    }

    TransportHub getTransportHub() {
        return postingDocumentData.getTransportHub();
    }

    ShipmentCondition getShipmentCondition() {
        return postingDocumentData.getShipmentCondition();
    }

    int getPreviousActsSearchDepth() {
        return postingDocumentData.getPreviousActsSearchDepth();
    }

    PostingDocumentDto getPostingDocument() {
        return postingDocumentData.getPostingDocument();
    }
}
