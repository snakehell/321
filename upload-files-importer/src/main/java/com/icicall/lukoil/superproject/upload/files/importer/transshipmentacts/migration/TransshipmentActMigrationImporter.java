package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.migration;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActMigrationDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.upload.files.importer.impl.Config;
import com.icicall.lukoil.superproject.upload.files.importer.impl.UploadDocumentStagedImporter;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ProcessingStatusUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Deprecated
@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActMigrationImporter {
    TransshipmentActService transshipmentActService;
    TransshipmentActReceiptMergeStrategy transshipmentActReceiptMergeStrategy;
    TransshipmentActDispatchMergeStrategy transshipmentActDispatchMergeStrategy;
    UploadDocumentStagedImporter importer;

    public Collection<UploadResult<TransshipmentAct>> doImport(Collection<TransshipmentActMigrationDto> dtos) {
        Collection<UploadResult<TransshipmentAct>> statuses = new ArrayList<>();

        dtos.stream()
                .collect(groupingBy(ActGroupKey::new, toList()))
                .forEach((key, value) -> {
                    UploadResult<TransshipmentAct> status = importer.importData(value, getConfig(key.getOperation()));
                    statuses.add(status);

                    ProcessingStatusUtils.fillProcessingStatus(value, status);
                });

        return statuses;
    }

    private Config<Collection<TransshipmentActMigrationDto>, TransshipmentAct> getConfig(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return receiptImportConfiguration();
        } else {
            return dispatchImportConfiguration();
        }
    }

    private Config<Collection<TransshipmentActMigrationDto>, TransshipmentAct> receiptImportConfiguration() {
        return new Config<>((dto, status) -> {},
                (dto, status) -> Optional.empty(),
                TransshipmentAct::new,
                transshipmentActReceiptMergeStrategy,
                (entity, status) -> transshipmentActService.save(entity));
    }

    private Config<Collection<TransshipmentActMigrationDto>, TransshipmentAct> dispatchImportConfiguration() {
        return new Config<>((dto, status) -> {},
                (dto, status) -> Optional.empty(),
                TransshipmentAct::new,
                transshipmentActDispatchMergeStrategy,
                (entity, status) -> transshipmentActService.save(entity));
    }

    private enum Operation {
        RECEIPT,
        DISPATCH;

        static Operation resolve(String code) {
            if ("1".equals(code)) {
                return RECEIPT;
            }
            if ("2".equals(code)) {
                return DISPATCH;
            }
            throw new IllegalArgumentException("No operation with code " + code);
        }
    }

    @Value
    private static class ActGroupKey {
        Operation operation;
        String transportLeg;
        String number;
        String date;

        public ActGroupKey(TransshipmentActMigrationDto dto) {
            this.operation = Operation.resolve(dto.getOperation());
            this.transportLeg = dto.getTransportLeg();
            this.number = dto.getDrainActNumber();
            this.date = dto.getDrainActDate();
        }
    }
}
