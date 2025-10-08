package com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import com.icicall.lukoil.superproject.integration.importer.MonitoringItemHolder;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ActData;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ImportSetting;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.join;

@Getter(AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostingDocumentDtoWrapper implements MonitoringItemHolder {
    PostingDocumentDto postingDocument;
    @Getter(AccessLevel.NONE)
    ImportSetting importSetting;
    Map<ActData, List<PostingDocumentDto.Acceptance>> acts = new HashMap<>();

    public PostingDocumentDtoWrapper(PostingDocumentDto postingDocument, ImportSetting importSetting) {
        this.postingDocument = postingDocument;
        this.importSetting = importSetting;

        if (importSetting != null) {
            this.postingDocument.getAcceptances()
                    .forEach(acceptance -> {
                        ActData built = buildActData(acceptance, postingDocument, importSetting);
                        acts.computeIfAbsent(built, actData -> new ArrayList<>())
                                .add(acceptance);
                    });
        }
    }

    private static ActData buildActData(PostingDocumentDto.Acceptance acceptance,
                                        PostingDocumentDto postingDocument,
                                        ImportSetting importSetting) {
        if (importSetting.getMappingStrategy() == null) {
            return new ActData(
                    join("/",
                            acceptance.getAcceptanceDocumentNumber(),
                            postingDocument.getPostingDocumentNumber()),
                    acceptance.getAcceptanceDocumentDate(),
                    postingDocument.getMtrKsssCode(),
                    postingDocument.getMass(),
                    acceptance.getAcceptanceTankerImo());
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
}
