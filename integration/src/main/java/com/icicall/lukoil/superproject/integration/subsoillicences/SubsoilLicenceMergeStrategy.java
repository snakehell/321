package com.icicall.lukoil.superproject.integration.subsoillicences;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.subsoiltracts.SubsoilTractService;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicence;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicenceStatus;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicenceType;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ResourceBundle;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilLicenceMergeStrategy implements DtoMergeStrategy<SubsoilLicenceDto, SubsoilLicence> {
    SubsoilTractService subsoilTractService;
    CounterpartyService counterpartyService;

    ResourceBundle messagesBundle;

    @Override
    public void merge(SubsoilLicenceDto dto, SubsoilLicence entity, Status.Builder<SubsoilLicence> status) {
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());

        EntityUtils.setFieldValue(SubsoilLicenceDto.Fields.companyCode,
                dto.getCompanyCode(),
                counterpartyService::findByCode,
                true,
                entity::setCompany,
                status,
                messagesBundle);

        EntityUtils.setFieldValue(SubsoilLicenceDto.Fields.statusCode,
                dto.getStatusCode(),
                SubsoilLicenceStatus::find,
                true,
                entity::setStatus,
                status,
                messagesBundle);

        EntityUtils.setFieldValue(SubsoilLicenceDto.Fields.typeCode,
                dto.getTypeCode(),
                SubsoilLicenceType::find,
                true,
                entity::setType,
                status,
                messagesBundle);

        entity.setConclusionDate(dto.getDate());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setRemark(dto.getRemark());

        EntityUtils.setFieldValue(SubsoilLicenceDto.Fields.tractCode,
                dto.getTractCode(),
                subsoilTractService::findByCode,
                true,
                entity::setSubsoilTract,
                status,
                messagesBundle);

        entity.setSeries(dto.getSeries());
        entity.setNumber(dto.getNumber());
        entity.setKind(dto.getType());
        entity.setBlocked(dto.isBlocked());
        entity.setDocumentEndDate(dto.getBlankEndDate());
    }
}
