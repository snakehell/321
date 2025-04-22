package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.transshipmentacts.actslinkage.ActLinkageService;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfo;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfoSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LinkActsPopup implements Serializable {
    final ActLinkageService service;

    @Getter
    @Setter
    YearMonth shippingPeriod;
    @Getter
    @Setter
    String routeTelegram;
    @Getter
    @Setter
    boolean selectedAll;

    @Getter
    final List<ActsDistributionInfo> items = new ArrayList<>();

    ActsDistributionInfoSearchCriteria lastSearchCriteria;

    public boolean prepare(String routeTelegram) {
        shippingPeriod = YearMonth.now();
        selectedAll = false;
        this.routeTelegram = routeTelegram;
        items.clear();

        return true;
    }

    private void fillDistributionInfo() {
        items.clear();
        lastSearchCriteria = toSearchCriteria();
        items.addAll(service.getActsDistributionInfo(lastSearchCriteria)
                .stream()
                .sorted(Comparator.comparing(ActsDistributionInfo::getRouteTelegramNumber))
                .collect(Collectors.toList()));
    }

    public void update() {
        selectedAll = false;
        fillDistributionInfo();
    }

    public void onSelectedAllChange() {
        items.stream()
                .filter(i -> !i.isDisabled())
                .forEach(i -> i.setSelected(selectedAll));
    }

    public void onSelectChange() {
        selectedAll = items.stream()
                .filter(i -> !i.isDisabled())
                .allMatch(ActsDistributionInfo::isSelected);
    }

    public void linkPipeActs() {
        val selectedPlanBatchIds = items.stream()
                .filter(ActsDistributionInfo::isSelected)
                .map(ActsDistributionInfo::getPlanBatchId)
                .toList();

        if (!CollectionUtils.isEmpty(selectedPlanBatchIds)) {
            ActsDistributionInfoSearchCriteria searchCriteria = ActsDistributionInfoSearchCriteria.builder()
                    .planBatchIds(selectedPlanBatchIds)
                    .shippingPeriod(lastSearchCriteria.getShippingPeriod())
                    .build();

            service.linkPipeActs(searchCriteria);
            update();
        }
    }

    public boolean hasAnySelectedRow() {
        return items.stream()
                .anyMatch(ActsDistributionInfo::isSelected);
    }

    private ActsDistributionInfoSearchCriteria toSearchCriteria() {
        val routeTelegrams = StringUtils.split(
                strip(routeTelegram), STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);

        return ActsDistributionInfoSearchCriteria.builder()
                .routeTelegrams(routeTelegrams)
                .shippingPeriod(shippingPeriod)
                .build();
    }
}
