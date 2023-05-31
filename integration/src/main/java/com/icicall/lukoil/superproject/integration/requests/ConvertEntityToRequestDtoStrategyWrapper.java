package com.icicall.lukoil.superproject.integration.requests;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ConvertEntityToRequestDtoStrategyWrapper<E, R> implements
        ConvertEntityToRequestDtoStrategy<E, TransferDto<R>> {

    IntegrationRequest integrationRequest;
    IntegrationRequestService integrationRequestService;
    ObjectMapper objectMapper;
    ConvertEntityToRequestDtoStrategy<E, R> wrappedExportStrategy;

    @Override
    public TransferDto<R> convert(E entity, ExportResult.Builder exportResult) {
        R exportObject = wrappedExportStrategy.convert(entity, exportResult);
        TransferDto<R> transferDto = buildTransferDto(exportObject, integrationRequest);

        try {
            IntegrationRequestBody integrationRequestBody =
                    buildRequestBody(integrationRequest, transferDto.getExportObject());
            integrationRequestService.save(integrationRequestBody);
        } catch (JsonProcessingException e) {
            log.error("Exception while building integration request body", e);
        }
        return transferDto;
    }

    private <R> TransferDto<R> buildTransferDto(R exportObject, IntegrationRequest integrationRequest) {
        return TransferDto.<R>builder()
                .systemReceivers(integrationRequest.getSystemReceivers())
                .systemSender(integrationRequest.getSystemSender())
                .messageGuid(integrationRequest.getMessageGuid())
                .messageTimestamp(integrationRequest.getMessageTimestamp())
                .exportObject(exportObject)
                .build();
    }

    private  <T> IntegrationRequestBody buildRequestBody(IntegrationRequest integrationRequest, T object)
            throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setIntegrationRequestId(integrationRequest.getId());
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(object));
        return integrationRequestBody;
    }
}
