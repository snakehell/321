package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation.RECEIPT;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActUploadImporter {
    TransshipmentActDataConverter transshipmentActDataConverter;
    TransshipmentActService transshipmentActService;
    TransshipmentActDataMergeStrategy transshipmentActDataMergeStrategy;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;

    public Collection<Status<TransshipmentAct>> doImport(Collection<TransshipmentActUploadDto> dtos) {
        Collection<Status<TransshipmentAct>> statuses = new ArrayList<>();

        Collection<TransshipmentActData> transshipmentActData = transshipmentActDataConverter.convert(dtos);

        SavingTransshipmentActsData receiptSavingTransshipmentActs = SavingTransshipmentActsData.of(RECEIPT);
        Config<TransshipmentActsData, TransshipmentAct> receiptConfig =
                importConfiguration(receiptSavingTransshipmentActs);
        Collection<TransshipmentActsData> receiptData = transshipmentActData.stream()
                .collect(groupingBy(ActGroupKey::buildDrainKey, toList()))
                .entrySet()
                .stream()
                .filter(e -> e.getKey().isValid())
                .map(e -> new TransshipmentActsData(e.getValue(), receiptSavingTransshipmentActs))
                .peek(data -> statuses.add(importer.importData(data, receiptConfig)))
                .collect(toList());

        SavingTransshipmentActsData dispatchSavingTransshipmentActs = SavingTransshipmentActsData.of(DISPATCH);
        Config<TransshipmentActsData, TransshipmentAct> dispatchConfig =
                importConfiguration(dispatchSavingTransshipmentActs);
        transshipmentActData.stream()
                .collect(groupingBy(ActGroupKey::buildLoadKey, toList()))
                .entrySet()
                .stream()
                .filter(e -> e.getKey().isValid())
                .map(e -> new TransshipmentActsData(e.getValue(), dispatchSavingTransshipmentActs, receiptData))
                .forEach(data -> statuses.add(importer.importData(data, dispatchConfig)));

        return statuses;
    }

    private Config<TransshipmentActsData, TransshipmentAct> importConfiguration(
            SavingTransshipmentActsData savingTransshipmentActsData) {
        return new Config<>((dto, status) -> {},
                (dto, status) -> null,
                savingTransshipmentActsData::createEntity,
                transshipmentActDataMergeStrategy,
                (entity, status) -> {
                    savingTransshipmentActsData.getActs()
                            .forEach(a -> savingTransshipmentActsData.addAct(transshipmentActService.save(a)));
                    return Optional.empty();
                });
    }

    @Value
    private static class ActGroupKey {
        String number;
        LocalDate date;
        RouteNode transshipmentPoint;
        RouteNode destinationPoint;
        MaterialTechnicalResource material;

        boolean isValid() {
            return StringUtils.hasText(number) && date != null;
        }

        static ActGroupKey buildDrainKey(TransshipmentActData transshipmentActData) {
            return new ActGroupKey(transshipmentActData.getActNumber(RECEIPT).getValue(),
                    transshipmentActData.getActDate(RECEIPT).getValue(),
                    transshipmentActData.getActTransshipmentPoint(RECEIPT).getValue(),
                    transshipmentActData.getActDestinationPoint(RECEIPT),
                    transshipmentActData.getActMaterial(RECEIPT).getValue());
        }

        static ActGroupKey buildLoadKey(TransshipmentActData transshipmentActData) {
            return new ActGroupKey(transshipmentActData.getActNumber(DISPATCH).getValue(),
                    transshipmentActData.getActDate(DISPATCH).getValue(),
                    transshipmentActData.getActTransshipmentPoint(DISPATCH).getValue(),
                    transshipmentActData.getActDestinationPoint(DISPATCH),
                    transshipmentActData.getActMaterial(DISPATCH).getValue());
        }
    }
}
