package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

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
public class TransshipmentActUploadImporter {
    TransshipmentActService transshipmentActService;
    TransshipmentActDataMergeStrategy transshipmentActDataMergeStrategy;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;

    public Collection<Status<TransshipmentAct>> doImport(Collection<TransshipmentActUploadDto> dtos) {
        Collection<Status<TransshipmentAct>> statuses = new ArrayList<>();

        Config<Collection<TransshipmentActUploadDto>, TransshipmentAct> receiptConfig =
                importConfiguration(Operation.RECEIPT);
        dtos.stream()
                .collect(groupingBy(ActGroupKey::buildDrainKey, toList()))
                .entrySet()
                .stream()
                .filter(e -> e.getKey().isValid())
                .forEach(e -> statuses.add(importer.importData(e.getValue(), receiptConfig)));

        Config<Collection<TransshipmentActUploadDto>, TransshipmentAct> dispatchConfig =
                importConfiguration(Operation.DISPATCH);
        dtos.stream()
                .collect(groupingBy(ActGroupKey::buildLoadKey, toList()))
                .entrySet()
                .stream()
                .filter(e -> e.getKey().isValid())
                .forEach(e -> statuses.add(importer.importData(e.getValue(), dispatchConfig)));

        return statuses;
    }

    private Config<Collection<TransshipmentActUploadDto>, TransshipmentAct> importConfiguration(Operation operation) {
        return new Config<>((dto, status) -> {},
                (dto, status) -> null,
                () -> new TransshipmentAct(operation),
                transshipmentActDataMergeStrategy,
                (entity, status) -> Optional.of(transshipmentActService.save(entity)));
    }

    @Value
    private static class ActGroupKey {
        String number;
        String date;

        boolean isValid() {
            return StringUtils.hasText(number) && StringUtils.hasText(date);
        }

        static ActGroupKey buildDrainKey(TransshipmentActUploadDto dto) {
            return new ActGroupKey(dto.getDrainActNumber(), dto.getDrainActDate());
        }

        static ActGroupKey buildLoadKey(TransshipmentActUploadDto dto) {
            String number = StringUtils.hasText(dto.getLoadingActNumber())
                    ? dto.getLoadingActNumber()
                    : dto.getLoadingActNumberData();
            return new ActGroupKey(number, dto.getLoadingActDate());
        }
    }
}
