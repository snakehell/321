package com.icicall.lukoil.superproject.web.externalencodingdictionaries;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderHelper {
    ResourceBundle messagesBundle;
    ResourceBundle applicationBundle;

    private Set<String> getRouteNodesCodes(List<PlanBatchDto> planBatches) {
        Set<String> dictionaryCodes = new HashSet<>();

        for (PlanBatchDto planBatch : planBatches) {
            if (planBatch.getDestinationPoint() != null) {
                dictionaryCodes.add(planBatch.getDestinationPoint().getCode());
            }

            if (planBatch.getDeparturePoint() != null) {
                dictionaryCodes.add(planBatch.getDeparturePoint().getCode());
            }
        }

        return dictionaryCodes;
    }

    private Set<String> getMaterialsCodes(List<PlanBatchDto> planBatches) {
        return planBatches.stream()
                .map(PlanBatchDto::getMaterial)
                .filter(Objects::nonNull)
                .map(MaterialTechnicalResourceNodeDto::getCode)
                .collect(Collectors.toSet());
    }

    public ExternalEncodingDictionarySearchCriteria getSearchCriteria(
            List<PlanBatchDto> planBatches, ExternalEncodingDictionaryDocumentType type) {
        Set<String> codes = new HashSet<>();
        if (type == ExternalEncodingDictionaryDocumentType.PRODUCT) {
            codes = getMaterialsCodes(planBatches);
        } else if (type == ExternalEncodingDictionaryDocumentType.ROUTE_NODE) {
            codes = getRouteNodesCodes(planBatches);
        } else if (type == ExternalEncodingDictionaryDocumentType.COUNTERPARTY) {
            codes = getConsigneeCodes(planBatches);
        }

        if (codes.isEmpty()) {
            return null;
        }

        return ExternalEncodingDictionarySearchCriteria.builder()
                .dictionaryCodes(codes)
                .belonging(ExternalEncodingDictionaryBelonging.TN)
                .documentType(type)
                .build();
    }

    private Set<String> getConsigneeCodes(List<PlanBatchDto> planBatches) {
        return planBatches.stream()
                .map(PlanBatchDto::getConsignee)
                .filter(Objects::nonNull)
                .map(CounterpartyDto::getCode)
                .collect(Collectors.toSet());
    }

    public void displayMatchesWarningMessages(
            Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>> matches,
            List<PlanBatchDto> planBatches) {

        if (matches.containsKey(ExternalEncodingDictionaryDocumentType.ROUTE_NODE)) {
            Function<PlanBatchDto, String> extractDestinationCode =
                    p -> extractField(p.getDestinationPoint(), RouteNodeDto::getCode);

            displayWarningMessages(matches.get(ExternalEncodingDictionaryDocumentType.ROUTE_NODE), planBatches,
                    extractDestinationCode, MessagesKeys.DESTINATION_POINT_FOR);

            Function<PlanBatchDto, String> extractDepartureCode =
                    p -> extractField(p.getDeparturePoint(), RouteNodeDto::getCode);

            displayWarningMessages(matches.get(ExternalEncodingDictionaryDocumentType.ROUTE_NODE),
                    planBatches, extractDepartureCode, MessagesKeys.DEPARTURE_POINT_FOR);
        }

        if (matches.containsKey(ExternalEncodingDictionaryDocumentType.PRODUCT)) {
            Function<PlanBatchDto, String> extractMaterialCode =
                    p -> extractField(p.getMaterial(), MaterialTechnicalResourceNodeDto::getCode);

            displayWarningMessages(matches.get(ExternalEncodingDictionaryDocumentType.PRODUCT), planBatches,
                    extractMaterialCode, MessagesKeys.PRODUCT_FOR);
        }

        if (matches.containsKey(ExternalEncodingDictionaryDocumentType.COUNTERPARTY)) {
            Function<PlanBatchDto, String> extractConsigneeCode =
                    p -> extractField(p.getConsignee(), CounterpartyDto::getCode);

            displayWarningMessages(matches.get(ExternalEncodingDictionaryDocumentType.COUNTERPARTY), planBatches,
                    extractConsigneeCode, MessagesKeys.CONSIGNEE_FOR);
        }
    }

    private void displayWarningMessages(Map<String, List<ExternalEncodingDictionaryDto>> matches,
                                        List<PlanBatchDto> planBatches,
                                        Function<PlanBatchDto, String> extractCode,
                                        String key) {
        WarningMessage message = getWarningMessageData(extractCode, matches, planBatches);

        if (!message.getNoMatchesFound().isBlank() && !key.equals(MessagesKeys.CONSIGNEE_FOR)) {
            ToastAssistant.showInfo(format(messagesBundle.getString("descriptionsNotFound"),
                    applicationBundle.getString(key), message.getNoMatchesFound()));
        }

        if (!message.getTooManyMatchesFound().isBlank()) {
            ToastAssistant.showInfo(format(messagesBundle.getString("tooManyDescriptions"),
                    applicationBundle.getString(key), message.getTooManyMatchesFound()));
        }
    }

    private WarningMessage getWarningMessageData(Function<PlanBatchDto, String> mapFunction,
                                                 Map<String, List<ExternalEncodingDictionaryDto>> matches,
                                                 List<PlanBatchDto> planBatches) {
        StringJoiner noMatchesFound = new StringJoiner(", ");
        StringJoiner tooManyMatchesFound = new StringJoiner(", ");

        for (PlanBatchDto p : planBatches) {
            String code = mapFunction.apply(p);
            if (code == null) {
                continue;
            }

            if (matches.containsKey(code)) {
                List<ExternalEncodingDictionaryDto> desc = matches.get(code);
                if (desc.size() > 1) {
                    tooManyMatchesFound.add(String.format("№ %s", p.getId()));
                }
            } else {
                noMatchesFound.add(String.format("№ %s", p.getId()));
            }
        }

        return new WarningMessage(noMatchesFound.toString(), tooManyMatchesFound.toString());
    }

    public boolean isAllExecutiveDataFilled(@NonNull ResponsiblePersonDto executive) {
        return Stream.of(executive.getEmail(),
                        executive.getName(),
                        executive.getMiddleName(),
                        executive.getLastName(),
                        executive.getPhone())
                .noneMatch(StringUtils::isBlank);
    }

    @Getter
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class WarningMessage {
        String noMatchesFound;
        String tooManyMatchesFound;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static final class MessagesKeys {
        static final String DESTINATION_POINT_FOR = "destinationPointFor";
        static final String DEPARTURE_POINT_FOR = "departurePointFor";
        static final String PRODUCT_FOR = "productFor";
        static final String CONSIGNEE_FOR = "consigneeFor";
    }
}
