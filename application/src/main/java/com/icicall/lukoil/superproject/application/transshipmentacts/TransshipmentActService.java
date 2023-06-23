package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.ideal.jobs.api.JobFactory;
import com.icicall.lukoil.superproject.common.integration.JobTypes;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentActPosition;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActService {
    TransshipmentActs transshipmentActs;
    TransshipmentActIntegrationReportQuery transshipmentActIntegrationReportQuery;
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

    public Collection<StTransshipmentAct> getActs(Collection<UUID> ids) {
        return transshipmentActs.get(ids);
    }

    public Collection<StTransshipmentActPosition> getActPositions(Collection<UUID> ids) {
        return transshipmentActs.getPositions(ids);
    }

    public TransshipmentActDto get(UUID id) {
        return mapper.mapToDto(transshipmentActs.get(id));
    }

    @Transactional
    public TransshipmentAct save(TransshipmentAct transshipmentAct) {
        return transshipmentActs.add(transshipmentAct);
    }

    @Transactional
    public void save(TransshipmentActDto transshipmentActDto) {
        transshipmentActs.add(mapper.mapToEntity(transshipmentActDto));
    }

    @Transactional
    public void exportActs(Collection<UUID> ids, Collection<UUID> positionIds) {
        if (!CollectionUtils.isEmpty(ids)) {
            jobFactory.createJob(JobTypes.ST_TRANSSHIPMENT_ACTS, ids);
        }
        if (!CollectionUtils.isEmpty(positionIds)) {
            jobFactory.createJob(JobTypes.ST_TRANSSHIPMENT_ACT_POSITIONS, positionIds);
        }
    }

    public void updateExternalCode(UUID positionId, String externalCode) {
        StTransshipmentActPosition position = transshipmentActs.getPosition(positionId);
        position.setExternalCode(externalCode);
        transshipmentActs.add(position);
    }
}
