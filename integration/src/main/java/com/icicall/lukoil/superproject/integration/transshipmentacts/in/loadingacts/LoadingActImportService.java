package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.DtoValidationStrategy;
import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.ideal.integrator.importer.impl.Transactional;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsByExternalCodeFindQuery;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsExistedFindQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ActData;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ImportUtils;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.TransshipmentActsWrapper;
import com.icicall.lukoil.superproject.integration.utils.StatusUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.validation.Validator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.domain.main.EntityCodeType.LTSM;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingActImportService {
    DtoValidationStrategy<LoadingActDto> jsr303Validator;
    ResourceBundle messagesBundle;
    TransshipmentActsByExternalCodeFindQuery transshipmentActsByExternalCodeFindQuery;
    TransshipmentActsExistedFindQuery transshipmentActsExistedFindQuery;
    TransshipmentActMapper mapper;
    TransshipmentActService service;
    TransshipmentActs transshipmentActs;
    DtoMergeStrategy<ActDataWrapper, TransshipmentActsWrapper> mergeStrategy;
    EntitySaveStrategy<TransshipmentActsWrapper> entitySaveStrategy;
    Importer importer;

    public LoadingActImportService(Validator validator,
                                   ResourceBundle messagesBundle,
                                   TransshipmentActsByExternalCodeFindQuery transshipmentActsByExternalCodeFindQuery,
                                   TransshipmentActsExistedFindQuery transshipmentActsExistedFindQuery,
                                   TransshipmentActMapper mapper,
                                   TransshipmentActService service,
                                   TransshipmentActs transshipmentActs,
                                   DtoMergeStrategy<ActDataWrapper, TransshipmentActsWrapper> mergeStrategy,
                                   EntitySaveStrategy<TransshipmentActsWrapper> entitySaveStrategy,
                                   @Transactional Importer importer) {
        this.jsr303Validator = DtoValidation.jsr303(validator);
        this.messagesBundle = messagesBundle;
        this.transshipmentActsByExternalCodeFindQuery = transshipmentActsByExternalCodeFindQuery;
        this.transshipmentActsExistedFindQuery = transshipmentActsExistedFindQuery;
        this.mapper = mapper;
        this.service = service;
        this.transshipmentActs = transshipmentActs;
        this.mergeStrategy = mergeStrategy;
        this.entitySaveStrategy = entitySaveStrategy;
        this.importer = importer;
    }

    public Status<TransshipmentActsWrapper> importData(LoadingActDtoWrapper dto) {
        Status.Builder<TransshipmentActsWrapper> status = Status.builder();
        if (!dto.hasImportSetting()) {
            status.addInfo(messagesBundle.getString("unknownTransshipmentActIntegrationImportSettings"));
            StatusUtils.addImportSkippedMessage(status);
        } else {
            jsr303Validator.validate(dto.getLoadingAct(), status);
        }

        if (status.hasErrors()) {
            return status.build();
        } else {
            dto.getSkippedPositions()
                    .forEach(p -> status.addInfo("Skipped import position: " + p.toString()));
        }

        Collection<TransshipmentAct> existedActs = findExistedActs(dto);
        Config<ActDataWrapper, TransshipmentActsWrapper> importConfiguration = buildImportConfiguration(existedActs);
        boolean allErrors = true;

        for (Map.Entry<ActData, List<LoadingActDto.Position>> entry : dto.getActs().entrySet()) {
            val actData = new ActDataWrapper(entry.getKey(),
                    entry.getValue(),
                    dto.getShipmentCondition(),
                    dto.getTransportHub(),
                    dto.getTransshipmentPoint(),
                    dto.getLoadingAct().getExpenseInvoiceId(),
                    dto.getLoadingAct().getDestinationPortCode(),
                    dto.isDeleted());

            Status<TransshipmentActsWrapper> importResult = importer.importData(actData, importConfiguration);

            if (!importResult.hasErrors()) {
                allErrors = false;
            }

            importResult.getMessages().forEach(status::addMessage);
        }

        if (!existedActs.isEmpty() && !allErrors) {
            ImportUtils.deleteActs(existedActs, status, service, mapper, messagesBundle);
        }

        return status.build();
    }

    private Config<ActDataWrapper, TransshipmentActsWrapper> buildImportConfiguration(
            Collection<TransshipmentAct> existedActs) {
        return new Config<>((d, s) -> {},
                new LoadingActSearchStrategy(
                        transshipmentActsExistedFindQuery, transshipmentActs, messagesBundle, existedActs),
                () -> null,
                mergeStrategy,
                entitySaveStrategy);
    }

    private Collection<TransshipmentAct> findExistedActs(LoadingActDtoWrapper dto) {
        return new ArrayList<>(transshipmentActsByExternalCodeFindQuery.perform(
                dto.getLoadingAct().getExpenseInvoiceId().toString(), LTSM.name(), ActionType.DISPATCH));
    }
}
