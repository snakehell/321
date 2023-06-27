package com.icicall.lukoil.superproject.integration.subsoiltracts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.domain.main.enums.LicenceStatus;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicence;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicenceType;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilTractMergeStrategy implements DtoMergeStrategy<SubsoilTractDto, SubsoilTract> {

    ResourceBundle messagesBundle;
    CounterpartyService counterpartyService;

    @Override
    public void merge(SubsoilTractDto dto, SubsoilTract entity, Status.Builder<SubsoilTract> status) {
        entity.setName(dto.getTractName());
        entity.setCode(dto.getTractCode());
        var subsoilLicences = buildSubsoilLicences(entity.getSubsoilLicences(), dto.getLicences(), status);
        setSubsoilLicences(entity, subsoilLicences);
    }

    private void setSubsoilLicences(SubsoilTract entity, Collection<SubsoilLicence> subsoilLicences) {
        List<SubsoilLicence> notUpdatedLicences = entity.getSubsoilLicences()
                .stream()
                .filter(sl -> !subsoilLicences.contains(sl))
                .collect(Collectors.toList());

        subsoilLicences.addAll(notUpdatedLicences);
        entity.setSubsoilLicences(subsoilLicences);
    }

    private Collection<SubsoilLicence> buildSubsoilLicences(Collection<SubsoilLicence> existing,
                                                            Collection<SubsoilLicenceDto> dtos,
                                                            Status.Builder<SubsoilTract> status) {
        return dtos.stream()
                .map(dto -> {
                    var scope = Status.Message.Scope.object(dto.getExternalId().toString());

                    SubsoilLicence licence = findSubsoilLicence(existing, dto.getExternalId())
                            .orElseGet(SubsoilLicence::new);

                    licence.setExternalId(dto.getExternalId());
                    licence.setCode(dto.getLicenceCode());
                    EntityUtils.setFieldValue(scope.getChild(SubsoilLicenceDto.Fields.rightholderCode),
                            dto.getRightholderCode(),
                            counterpartyService::findByCode,
                            false,
                            licence::setRightHolder,
                            status,
                            messagesBundle);
                    licence.setHistoricalRightHolderCode(dto.getHistoricalRightholderCode());
                    licence.setNumber(dto.getLicenceNumber());
                    licence.setSeries(dto.getLicenceSeries());
                    EntityUtils.setFieldValue(scope.getChild(SubsoilLicenceDto.Fields.licenceTypeCode),
                            dto.getLicenceTypeCode(),
                            SubsoilLicenceType::find,
                            true,
                            licence::setTypeCode,
                            status,
                            messagesBundle);
                    licence.setTractLicenceName(dto.getTractLicenceName());
                    licence.setStartDate(dto.getStartDate());
                    licence.setEndDate(dto.getEndDate());
                    licence.setAdditionEndDate(dto.getAdditionEndDate());

                    EntityUtils.setFieldValue(scope.getChild(SubsoilLicenceDto.Fields.licenceStatusCode),
                            dto.getLicenceStatusCode(),
                            LicenceStatus::find,
                            true,
                            licence::setStatus,
                            status,
                            messagesBundle);

                    return licence;
                })
                .collect(Collectors.toList());
    }

    private Optional<SubsoilLicence> findSubsoilLicence(Collection<SubsoilLicence> existing, Integer code) {
        return existing.stream()
                .filter(sl -> sl.getExternalId().equals(code))
                .findAny();
    }
}
