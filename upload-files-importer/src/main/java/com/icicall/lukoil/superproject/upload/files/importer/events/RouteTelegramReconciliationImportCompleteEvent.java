package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.mailings.routetelegramreconciliation.MessageType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;

@Value
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class RouteTelegramReconciliationImportCompleteEvent
        extends UploadDocumentImportCompleteEvent<Map<MessageType, List<String>>> {
    Map<MessageType, List<String>> results;
    CargoType cargoType;
}
