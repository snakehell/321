package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.ideal.jobs.api.JobFactory;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentActPosition;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentAct.Constants.JOB_TYPE;
import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActService {
    TransshipmentActs transshipmentActs;
    TransshipmentActIntegrationReportQuery transshipmentActIntegrationReportQuery;
    TransshipmentActIntegrationMapper integrationMapper;
    TransshipmentActMapper mapper;
    JobFactory jobFactory;

    public List<TransshipmentActPositionDto> getAll(@NotNull SearchCriteria searchCriteria) {
        return transshipmentActIntegrationReportQuery.perform(searchCriteria);
    }

    public List<TransshipmentActDto> getActs(@NotNull TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActs.getActs(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public TransshipmentActDto get(UUID id) {
        return mapper.mapToDto(transshipmentActs.get(id));
    }

    @Transactional
    public void save(TransshipmentActDto transshipmentActDto) {
        transshipmentActs.add(mapper.mapToEntity(transshipmentActDto));
    }

    @Transactional
    public void exportActs(Collection<UUID> ids, Collection<UUID> positionIds) {
        Collection<com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentAct> acts =
                new ArrayList<>();

        if (!CollectionUtils.isEmpty(ids)) {
            acts.addAll(transshipmentActs.get(ids)
                            .stream()
                            .flatMap(a -> a.getPositions().stream())
                            .collect(Collectors.groupingBy(ActGroup::new))
                            .entrySet()
                            .stream()
                            .map(e -> integrationMapper.mapToDto(e.getKey().getAct(), e.getValue()))
                            .collect(Collectors.toList()));
        }

        if (!CollectionUtils.isEmpty(positionIds)) {
            acts.addAll(transshipmentActs.getPositions(positionIds)
                    .stream()
                    .collect(Collectors.groupingBy(ActGroup::new))
                    .entrySet()
                    .stream()
                    .map(e -> integrationMapper.mapToDto(e.getKey().getAct(), e.getValue()))
                    .collect(Collectors.toList()));
        }
        jobFactory.createJob(JOB_TYPE, acts);
    }

    public void updateExternalCode(UUID positionId, String externalCode) {
        StTransshipmentActPosition position = transshipmentActs.getPosition(positionId);
        position.setExternalCode(externalCode);
        transshipmentActs.add(position);
    }

    @Value
    private static class ActGroup {
        String ticket;
        StTransshipmentAct act;

        ActGroup(StTransshipmentActPosition position) {
            this.ticket = position.getExternalCode();
            this.act = position.getTransshipmentAct();
        }
    }
}
