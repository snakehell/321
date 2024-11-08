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
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Function;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractElementFieldsToCollection;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderHelper {
    ResourceBundle messagesBundle;
    ResourceBundle applicationBundle;

    public ExternalEncodingDictionarySearchCriteria getSearchCriteria(
            List<PlanBatchDto> planBatches, ExternalEncodingDictionaryDocumentType type) {

        Set<String> codes = new HashSet<>();

        if (type == ExternalEncodingDictionaryDocumentType.PRODUCT) {
            codes.addAll(extractElementFieldsToCollection(planBatches, PlanBatchDto::getMaterial,
                    MaterialTechnicalResourceNodeDto::getCode, HashSet::new));
        } else if (type == ExternalEncodingDictionaryDocumentType.ROUTE_NODE) {
            codes.addAll(extractElementFieldsToCollection(planBatches, PlanBatchDto::getDestinationPoint,
                    RouteNodeDto::getCode, HashSet::new));

            codes.addAll(extractElementFieldsToCollection(planBatches, PlanBatchDto::getDeparturePoint,
                    RouteNodeDto::getCode, HashSet::new));
        } else if (type == ExternalEncodingDictionaryDocumentType.COUNTERPARTY) {
            codes.addAll(extractElementFieldsToCollection(planBatches, PlanBatchDto::getConsignee,
                    CounterpartyDto::getCode, HashSet::new));

            codes.addAll(extractElementFieldsToCollection(planBatches, PlanBatchDto::getSubConsignee,
                    CounterpartyDto::getCode, HashSet::new));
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

    public void displayMatchesWarningMessages(
            Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>> matches,
            List<PlanBatchDto> planBatches) {

        if (matches.containsKey(ExternalEncodingDictionaryDocumentType.ROUTE_NODE)) {
            Function<PlanBatchDto, String> extractDestinationCode =
                    p -> extractField(p.getDestinationPoint(), RouteNodeDto::getCode);

            displayWarningMessages(matches.get(ExternalEncodingDictionaryDocumentType.ROUTE_NODE), planBatches,
                    extractDestinationCode, MessagesKey.DESTINATION_POINTS);

            Function<PlanBatchDto, String> extractDepartureCode =
                    p -> extractField(p.getDeparturePoint(), RouteNodeDto::getCode);

            displayWarningMessages(matches.get(ExternalEncodingDictionaryDocumentType.ROUTE_NODE),
                    planBatches, extractDepartureCode, MessagesKey.DEPARTURE_POINTS);
        }

        if (matches.containsKey(ExternalEncodingDictionaryDocumentType.PRODUCT)) {
            Function<PlanBatchDto, String> extractMaterialCode =
                    p -> extractField(p.getMaterial(), MaterialTechnicalResourceNodeDto::getCode);

            displayWarningMessages(matches.get(ExternalEncodingDictionaryDocumentType.PRODUCT), planBatches,
                    extractMaterialCode, MessagesKey.PRODUCTS);
        }

        if (matches.containsKey(ExternalEncodingDictionaryDocumentType.COUNTERPARTY)) {
            Function<PlanBatchDto, String> extractConsigneeCode =
                    p -> extractField(p.getConsignee(), CounterpartyDto::getCode);

            displayWarningMessages(matches.get(ExternalEncodingDictionaryDocumentType.COUNTERPARTY), planBatches,
                    extractConsigneeCode, MessagesKey.CONSIGNEE);

            Function<PlanBatchDto, String> extractSubConsigneeCode =
                    p -> extractField(p.getSubConsignee(), CounterpartyDto::getCode);

            displayWarningMessages(matches.get(ExternalEncodingDictionaryDocumentType.COUNTERPARTY), planBatches,
                    extractSubConsigneeCode, MessagesKey.CONSIGNEE);
        }
    }

    private void displayWarningMessages(Map<String, List<ExternalEncodingDictionaryDto>> matches,
                                        List<PlanBatchDto> planBatches,
                                        Function<PlanBatchDto, String> extractCode,
                                        MessagesKey messageKey) {
        WarningMessage message = getWarningMessageData(extractCode, matches, planBatches);

        if (!message.getNoMatchesFound().isBlank() && messageKey != MessagesKey.CONSIGNEE) {
            ToastAssistant.showInfo(format(messagesBundle.getString("descriptionsNotFound"),
                    applicationBundle.getString(messageKey.getKey()), message.getNoMatchesFound()));
        }

        if (!message.getTooManyMatchesFound().isBlank()) {
            ToastAssistant.showInfo(format(messagesBundle.getString("tooManyDescriptions"),
                    applicationBundle.getString(messageKey.getKey()), message.getTooManyMatchesFound()));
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

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Getter(value = AccessLevel.PRIVATE)
    private enum MessagesKey {
        DESTINATION_POINTS("destinationPointsFor"),
        DEPARTURE_POINTS("departurePointsFor"),
        PRODUCTS("productsFor"),
        CONSIGNEE("consigneesFor");

        String key;
    }
}
