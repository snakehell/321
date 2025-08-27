package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import com.icicall.lukoil.superproject.integration.importer.MonitoringItemHolder;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.isBlank;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.join;

@Getter(AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostingDocumentDtoWrapper implements MonitoringItemHolder {
    PostingDocumentDto postingDocument;
    @Getter(AccessLevel.NONE)
    ImportSetting importSetting;
    CargoType cargoType;
    Map<ActData, List<PostingDocumentDto.Acceptance>> acts = new HashMap<>();

    public PostingDocumentDtoWrapper(PostingDocumentDto postingDocument, ImportSetting importSetting) {
        this.postingDocument = postingDocument;
        this.importSetting = importSetting;

        if (importSetting != null) {
            //TODO: replace with custom deserializer
            this.postingDocument.getAcceptances()
                    .forEach(c -> c.setPostingDocument(this.postingDocument));
            this.postingDocument.getAcceptances()
                    .forEach(acceptance ->
                            acts.computeIfAbsent(buildActData(acceptance, importSetting), actData -> new ArrayList<>())
                                    .add(acceptance));
        }

        if (!isBlank(postingDocument.getMtrKsssCode())) {
            if (KsssCodeConstants.MaterialTechnicalResources.OIL.equalsIgnoreCase(postingDocument.getMtrKsssCode())) {
                cargoType = CargoType.OIL;
            } else {
                cargoType = CargoType.OIL_PRODUCT;
            }
        } else {
            cargoType = null;
        }
    }

    private static ActData buildActData(PostingDocumentDto.Acceptance acceptance, ImportSetting importSetting) {
        if (importSetting.getMappingStrategy() == null) {
            return new ActData(
                    join("/",
                            acceptance.getAcceptanceDocumentNumber(),
                            acceptance.getPostingDocument().getPostingDocumentNumber()),
                    acceptance.getAcceptanceDocumentDate());
        }

        throw new IllegalArgumentException("Unknown import settings mapping: " + importSetting.getMappingStrategy());
    }

    @Override
    public Object getMonitoringItem() {
        return postingDocument;
    }

    public boolean hasImportSetting() {
        return importSetting != null;
    }

    public ShipmentCondition getShipmentCondition() {
        return importSetting.getShipmentCondition();
    }

    public TransportHub getTransportHub() {
        return importSetting.getTransportHub();
    }

    public RouteNode getTransshipmentPoint() {
        return importSetting.getTransshipmentPoint();
    }

    public int getPreviousActsSearchDepth() {
        return importSetting.getPreviousActsSearchDepth();
    }

    public boolean isDeleted() {
        return Boolean.TRUE.equals(postingDocument.getDeleted());
    }

    public record ActData(String number, LocalDate date) { }
}
