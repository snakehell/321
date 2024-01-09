package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.migration;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActMigrationDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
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

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActMigrationImporter {
    TransshipmentActService transshipmentActService;
    TransshipmentActReceiptMergeStrategy transshipmentActReceiptMergeStrategy;
    TransshipmentActDispatchMergeStrategy transshipmentActDispatchMergeStrategy;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;

    public Collection<Status<TransshipmentAct>> doImport(Collection<TransshipmentActMigrationDto> dtos) {
        Collection<Status<TransshipmentAct>> statuses = new ArrayList<>();

        dtos.stream()
                .collect(groupingBy(d -> new ActGroupKey(d), toList()))
                .forEach((key, value) -> statuses.add(importer.importData(value, getConfig(key.getOperation()))));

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
                (dto, status) -> null,
                TransshipmentAct::new,
                transshipmentActReceiptMergeStrategy,
                (entity, status) -> Optional.of(transshipmentActService.save(entity)));
    }

    private Config<Collection<TransshipmentActMigrationDto>, TransshipmentAct> dispatchImportConfiguration() {
        return new Config<>((dto, status) -> {},
                (dto, status) -> null,
                TransshipmentAct::new,
                transshipmentActDispatchMergeStrategy,
                (entity, status) -> Optional.of(transshipmentActService.save(entity)));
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
