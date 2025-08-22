package com.icicall.lukoil.superproject.web.cargomovement.deviations;

import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDetailDto;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDeviationData;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDto;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActDeviationMailingConverter {
    ResourceBundle deviationsBundle;

    public TransshipmentActDeviationMailingConverter() {
        this.deviationsBundle = ResourceBundle.getBundle(
                "com.icicall.lukoil.superproject.web.mailings.TransshipmentActDeviations");
    }

    public Map<TransshipmentActDeviationType, List<TransshipmentActDeviation>> convert(
            Map<TransshipmentActDeviationType, List<TransshipmentActDeviationDto>> deviations) {
        return deviations.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        this::convert,
                        (a, b) -> b,
                        () -> new EnumMap<>(TransshipmentActDeviationType.class))
                );
    }

    private List<TransshipmentActDeviation> convert(
            Map.Entry<TransshipmentActDeviationType, List<TransshipmentActDeviationDto>> entry) {
        return entry.getValue()
                .stream()
                .map(this::convertDeviation)
                .toList();
    }

    private TransshipmentActDeviation convertDeviation(TransshipmentActDeviationDto sourceDeviation) {
        return new TransshipmentActDeviation(
                sourceDeviation.getActNumber(),
                sourceDeviation.getActDate(),
                sourceDeviation.getTransshipmentPointName(),
                convertDetails(sourceDeviation));
    }

    private List<TransshipmentActDeviationDetail> convertDetails(TransshipmentActDeviationDto sourceDeviation) {
        return sourceDeviation.getDetails()
                .stream()
                .map(this::convertDetail)
                .toList();
    }

    private TransshipmentActDeviationDetail convertDetail(TransshipmentActDeviationDetailDto detailDto) {
        return new TransshipmentActDeviationDetail(
                getShipmentInfo(detailDto),
                getDeviationInfo(detailDto)
        );
    }

    private String getShipmentInfo(TransshipmentActDeviationDetailDto detail) {
        return detail.getDeviationData()
                .stream()
                .map(data -> {
                    List<String> parts = new ArrayList<>();
                    parts.add(extractField(data.getWagonNumber(), Function.identity(), ""));

                    String waybillNumber = StringUtils.hasText(data.getWaybillNumber())
                            ? deviationsBundle.getString("waybillNumber") + " " + data.getWaybillNumber()
                            : deviationsBundle.getString("waybillNumber");
                    parts.add(waybillNumber);

                    if (StringUtils.hasText(data.getContractNumber())) {
                        parts.add(deviationsBundle.getString("contract") + " " + data.getContractNumber());
                    }

                    return String.join(" (", parts.get(0), String.join(", ", parts.subList(1, parts.size())) + ")");
                })
                .collect(Collectors.joining(", "));
    }

    private String getDeviationInfo(TransshipmentActDeviationDetailDto detail) {
        List<TransshipmentActDeviationDeviationData> deviationData = detail.getDeviationData();

        if (CollectionUtils.isEmpty(deviationData)) {
            return "";
        }

        final String formatPattern = deviationData.get(0).getDeviationType() == TransshipmentActDeviationType.PERCENT
                ? "#,##0.00"
                : "#,##0.000";

        return deviationData
                .stream()
                .map(data -> FormatUtils.formatDecimalValue(formatPattern, data.getDeviationVolume()))
                .collect(Collectors.joining(" "));
    }
}
