package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.INTEGRATION_VERSION;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.values;
import static org.jooq.impl.DSL.when;

public class TransshipmentActsTransferStatusesView {
    public static final Field<String> ADDITIONAL_DOCUMENTS_TRANSFER_STATUS
            = field("additional_documents_transfer_status", String.class);

    public static Field<String> getAdditionalDocumentsTransferStatusField(Table<? extends Record> requestStatuses) {
        return when(requestStatuses.field(INTEGRATION_VERSION).isNotNull(), requestStatuses.field(STATUS))
                .otherwise(inline(TransferStatus.UNAVAILABLE.name()));
    }

    public static Table<? extends Record> buildDefaultTransferStatusValues() {
        return values(row(TransferStatus.ACTUAL_VERSION_NOT_SENT.name()), row(TransferStatus.UNAVAILABLE.name()))
                .as("defaultStatuses", STATUS.getName());
    }

    public static Table<? extends Record> buildAdditionalDocumentsRequestStatus(
            Field<UUID> actID,
            Field<LocalDateTime> additionalDocumentVersion) {

        return buildCurrentRequestStatus(actID.cast(String.class),
                additionalDocumentVersion,
                TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.ACT_ADDITIONAL_DOCUMENTS)
                .asTable("additional_documents_transfer_status");
    }

    public static Condition buildRequestStatusesCondition(Field<String> requestStatus,
                                                          List<TransferStatus> transferStatusesCriteria) {
        List<String> transferStatuses = transferStatusesCriteria.stream()
                .map(Enum::name)
                .collect(Collectors.toList());

        return requestStatus.in(transferStatuses);
    }
}
