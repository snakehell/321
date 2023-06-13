package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.web.utils.AmountUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadEditor implements EditorController<TankerloadDto> {
    final TankerloadService tankerloadService;
    final UomService uomService;

    @Getter
    TankerloadDto tankerload;

    @Getter
    List<TankerloadPlanBatchDto> tankerloadPlanBatches = new ArrayList<>();

    @Getter
    LocalDate actualLoadingDate;

    @Getter
    @Setter
    BigDecimal plannedGrossLoadingVolumeTon;

    @Getter
    @Setter
    BigDecimal plannedNetLoadingVolumeTon;

    @Getter
    BigDecimal actualLoadingVolumeTon;

    @Getter
    @Setter
    BigDecimal actualLoadingVolumeBarrel;

    @Getter
    @Setter
    PlanBatchDto planBatch;

    @Getter
    LoadingStatus loadingStatus = LoadingStatus.AWAITING;

    @Override
    public void prepare(TankerloadDto tankerload) {
        this.tankerload = tankerload;

        fillActualLoadingData();
        fillVolumes();
        fillPlanBatchTankerloads();
    }

    @Override
    public void save() {
        saveVolumes();
        savePlanBatchTankerloads();
        tankerloadService.save(tankerload);
    }

    private void fillActualLoadingData() {
        actualLoadingDate = null;
        actualLoadingVolumeTon = null;
        loadingStatus = LoadingStatus.AWAITING;

        if (tankerload.getId() == null) {
            return;
        }

        tankerloadService.getActualLoadingData(tankerload.getId())
                .ifPresent(actualLoadingData -> {
                    actualLoadingDate = actualLoadingData.getActualLoadingDate();
                    actualLoadingVolumeTon = actualLoadingData.getShippedVolume();
                    loadingStatus = actualLoadingData.getLoadingStatus();
                });
    }

    private void fillVolumes() {
        plannedGrossLoadingVolumeTon = AmountUtils.getVolumeByUomKsssCode(tankerload.getPlannedGrossLoadingVolume(),
                KsssCodeConstants.Uom.TON);
        plannedNetLoadingVolumeTon = AmountUtils.getVolumeByUomKsssCode(tankerload.getPlannedNetLoadingVolume(),
                KsssCodeConstants.Uom.TON);
    }

    private void fillPlanBatchTankerloads() {
        if (CollectionUtils.isEmpty(tankerload.getPlanBatches())) {
            tankerloadPlanBatches = new ArrayList<>();
            return;
        }

        tankerloadPlanBatches = tankerload.getPlanBatches()
                .stream()
                .map(TankerloadPlanBatchDto::new)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private void savePlanBatchTankerloads() {
        List<PlanBatchDto> relatedPlanBatches = tankerloadPlanBatches.stream()
                .map(TankerloadPlanBatchDto::getPlanBatch)
                .collect(Collectors.toList());

        relatedPlanBatches.forEach(p -> p.setTankerload(tankerload));
        tankerload.setPlanBatches(relatedPlanBatches);
    }

    private void saveVolumes() {
        UomDto uomTon = uomService.getByCode(KsssCodeConstants.Uom.TON);

        tankerload.setPlannedGrossLoadingVolume(buildAmount(plannedGrossLoadingVolumeTon, uomTon));
        tankerload.setPlannedNetLoadingVolume(buildAmount(plannedNetLoadingVolumeTon, uomTon));
    }

    private AmountDto buildAmount(BigDecimal volume, UomDto uom) {
        if (volume == null) {
            return null;
        }

        return AmountDto.builder()
                .value(volume)
                .uom(uom)
                .build();
    }

    public void addRelatedPlanBatch() {
        tankerloadPlanBatches.add(new TankerloadPlanBatchDto());
    }

    public void removeRelatedPlanBatch(TankerloadPlanBatchDto planBatchTankerload) {
        tankerloadPlanBatches.remove(planBatchTankerload);
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class TankerloadPlanBatchDto implements Serializable {
        PlanBatchDto planBatch;

        public String getCargoName() {
            if (planBatch == null) {
                return null;
            }

            if (planBatch.getCargoType() == CargoType.OIL && planBatch.getOilType() != null) {
                return planBatch.getOilType()
                        .getName();
            }

            return planBatch.getMaterial()
                    .getName();
        }

        public BigDecimal getVolumeNetTon() {
            if (planBatch == null) {
                return null;
            }

            return AmountUtils.getVolumeByUomKsssCode(planBatch.getAmount(), KsssCodeConstants.Uom.TON);
        }
    }
}
