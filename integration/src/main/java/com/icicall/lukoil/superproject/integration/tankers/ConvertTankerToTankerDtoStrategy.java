package com.icicall.lukoil.superproject.integration.tankers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerName;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerType;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Slf4j
public class ConvertTankerToTankerDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<Tanker>, Collection<TankerDto>> {
    @Override
    public Collection<TankerDto> convert(Collection<Tanker> tankers, ExportResult.Builder exportResult) {
        return tankers.stream()
                .map(t -> {
                    TankerDto dto = new TankerDto();
                    dto.setCode(t.getId().toString());
                    dto.setDeleted(t.isDeleted());

                    dto.setImo(extractField(t.getImo(), Object::toString));
                    dto.setMmsi(extractField(t.getMmsi(), Object::toString));
                    dto.setType(extractField(t.getType(), TankerType::getName));
                    dto.setOwner(t.getOwner());
                    dto.setLength(t.getLoa());
                    dto.setWidth(t.getBeam());
                    dto.setMaxCapacity(t.getDwt());
                    dto.setMaxDraught(t.getDraught());
                    dto.setFlag(t.getFlag());

                    Collection<TankerNameDto> tankerNames = t.getTankerNames()
                            .stream()
                            .map(this::convertToTankerNameDto)
                            .collect(Collectors.toList());

                    dto.setTankerNames(tankerNames);

                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Collection<IntegrationRequestBody> convert(Collection<Tanker> entity,
                                                      Collection<TankerDto> requestDto,
                                                      ObjectMapper objectMapper) throws JsonProcessingException {
        Collection<IntegrationRequestBody> bodies = new ArrayList<>(entity.size());

        for (Tanker tanker : entity) {
            Optional<TankerDto> dto = find(tanker, requestDto);
            if (dto.isPresent()) {
                bodies.add(convert(tanker, dto.get(), objectMapper));
            } else {
                log.error("Integration tanker DTO {} not found", tanker.getId());
            }
        }

        return bodies;
    }

    private IntegrationRequestBody convert(Tanker tanker,
                                           TankerDto dto,
                                           ObjectMapper objectMapper) throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setEntityId(tanker.getId().toString());
        integrationRequestBody.setEntityIntegrationVersion(tanker.getLastChangeTimestamp());
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(dto));

        return integrationRequestBody;
    }

    private TankerNameDto convertToTankerNameDto(TankerName tn) {
        TankerNameDto dto = new TankerNameDto();

        dto.setId(tn.getId().toString());
        dto.setNameRu(tn.getName());
        dto.setNameEn(tn.getEnglishName());
        dto.setSinceDate(tn.getSinceDate());
        dto.setTillDate(tn.getTillDate());

        return dto;
    }

    private Optional<TankerDto> find(Tanker entity, Collection<TankerDto> requestDto) {
        val entityId = entity.getId().toString();

        return requestDto.stream()
                .filter(d -> entityId.equals(d.getCode()))
                .findFirst();
    }
}
