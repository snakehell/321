package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toSet;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE)
class UploadActsDestinationPointValidator {
    Collection<ActData> uploadActsDestinationPoints;

    void configure(Collection<UploadAct> uploadActs) {
        uploadActsDestinationPoints = uploadActs.stream()
                .filter(a -> a.getOperation() == Operation.DISPATCH)
                .filter(UploadAct::isEnabledDestinationPointCheck)
                .map(ActData::new)
                .collect(toSet());
    }

    boolean isRequiredDestinationPointMissing(UploadAct uploadAct) {
        return uploadAct.getOperation() == Operation.DISPATCH
                && uploadAct.isEnabledDestinationPointCheck()
                && !StringUtils.hasText(uploadAct.getDestinationPointCode());
    }

    boolean isMultipleDestinationPoints(UploadAct uploadAct, boolean includeVehicleNumber) {
        return uploadActsDestinationPoints.stream()
                .filter(i -> i.isSame(uploadAct, includeVehicleNumber))
                .flatMap(i -> i.getDestinationPoints(includeVehicleNumber))
                .distinct()
                .count() > 1;
    }

    @Value
    private static class ActData {
        String number;
        LocalDate date;
        String vehicleNumber;
        Set<String> destinationPoints;

        ActData(UploadAct uploadAct) {
            number = uploadAct.getNumber();
            date = uploadAct.getDate();
            vehicleNumber = uploadAct.getVehicleNumber();
            destinationPoints = uploadAct.getSource()
                    .stream()
                    .map(ConvertedData::getLoadingDestinationPointCode)
                    .collect(toSet());
        }

        boolean isSame(UploadAct uploadAct, boolean includeVehicleNumber) {
            return Objects.equals(number, uploadAct.getNumber())
                    && Objects.equals(date, uploadAct.getDate())
                    && (!includeVehicleNumber
                            || Objects.equals(vehicleNumber, uploadAct.getVehicleNumber()));
        }

        Stream<String> getDestinationPoints(boolean includeVehicleNumber) {
            if (includeVehicleNumber) {
                return destinationPoints.stream();
            }

            return Stream.of(destinationPoints.stream()
                    .map(String::valueOf)
                    .sorted()
                    .collect(joining("", vehicleNumber, "")));
        }
    }
}
