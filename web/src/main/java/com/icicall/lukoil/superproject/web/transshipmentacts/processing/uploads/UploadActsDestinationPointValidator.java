package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.springframework.data.util.Pair;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE)
class UploadActsDestinationPointValidator {
    Map<Pair<String, String>, Collection<UploadActData>> uploadActsData = Collections.emptyMap();

    void configure(Collection<UploadAct> uploadActs) {
        uploadActsData = new HashMap<>();

        uploadActs.stream()
                .filter(a -> a.getOperation() == Operation.DISPATCH)
                .filter(UploadAct::isEnabledDestinationPointCheck)
                .forEach(uploadAct -> {
                    Collection<UploadActData> uploadActData =
                            uploadActsData.computeIfAbsent(buildActData(uploadAct), k -> new ArrayList<>());
                    uploadActData.stream()
                            .filter(a -> a.isSameVehicle(uploadAct.getVehicleNumber()))
                            .findFirst()
                            .orElseGet(() -> {
                                UploadActData created = new UploadActData(uploadAct);
                                uploadActData.add(created);
                                return created;
                            })
                            .addDestinationPoints(uploadAct);
                });
    }

    boolean isDestinationPointMissing(UploadAct uploadAct) {
        return uploadAct.getOperation() == Operation.DISPATCH
                && uploadAct.isEnabledDestinationPointCheck()
                && !StringUtils.hasText(uploadAct.getDestinationPointCode());
    }

    boolean isMultipleDestinationPoints(UploadAct uploadAct, boolean includeVehicleNumber) {
        Collection<UploadActData> uploadActData =
                uploadActsData.getOrDefault(buildActData(uploadAct), Collections.emptyList());

        boolean multipleDestinationPoints = uploadActData.stream()
                .filter(a -> !includeVehicleNumber || a.isSameVehicle(uploadAct.getVehicleNumber()))
                .flatMap(a -> a.getDestinationPoints().stream())
                .distinct()
                .count() > 1;

        return (includeVehicleNumber || uploadActData.size() > 1)
                && multipleDestinationPoints;
    }

    private Pair<String, String> buildActData(UploadAct uploadAct) {
        return Pair.of(String.valueOf(uploadAct.getNumber()), String.valueOf(uploadAct.getDate()));
    }

    @Value
    private static class UploadActData {
        String vehicleNumber;
        Set<String> destinationPoints;

        UploadActData(UploadAct uploadAct) {
            vehicleNumber = String.valueOf(uploadAct.getVehicleNumber()).toLowerCase();
            destinationPoints = new HashSet<>();
        }

        boolean isSameVehicle(String vehicleNumber) {
            return this.vehicleNumber.equals(String.valueOf(vehicleNumber).toLowerCase());
        }

        void addDestinationPoints(UploadAct uploadAct) {
            uploadAct.getSource()
                    .stream()
                    .map(s -> s.getLoadingDestinationPointCode() == null
                            ? null
                            : s.getLoadingDestinationPointCode().toLowerCase())
                    .distinct()
                    .forEach(destinationPoints::add);
        }
    }
}
