package com.icicall.lukoil.superproject.web.externalencodingdictionaries;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderHelper {
    ResourceBundle messagesBundle;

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
            displayDestinationPointsWarningMessages(
                    matches.get(ExternalEncodingDictionaryDocumentType.ROUTE_NODE), planBatches);

            displayDeparturePointsWarningMessages(
                    matches.get(ExternalEncodingDictionaryDocumentType.ROUTE_NODE), planBatches);
        }

        if (matches.containsKey(ExternalEncodingDictionaryDocumentType.PRODUCT)) {
            getMaterialsWarningMessages(matches.get(ExternalEncodingDictionaryDocumentType.PRODUCT), planBatches);
        }
    }

    public void getMaterialsWarningMessages(Map<String, List<ExternalEncodingDictionaryDto>> matches,
                                            List<PlanBatchDto> planBatches) {
        Function<PlanBatchDto, String> extractMaterialCode =
                p -> extractField(p.getMaterial(), MaterialTechnicalResourceNodeDto::getCode);

        WarningMessage message = getWarningMessageData(extractMaterialCode, matches, planBatches);

        if (!message.getNoMatchesFound().isBlank()) {
            Toasts.showInfo(format(messagesBundle.getString("productsDescriptionsNotFound"),
                    message.getNoMatchesFound()), Duration.ofSeconds(10));
        }

        if (!message.getTooManyMatchesFound().isBlank()) {
            Toasts.showInfo(format(messagesBundle.getString("productsTooManyDescriptions"),
                    message.getTooManyMatchesFound()), Duration.ofSeconds(10));
        }
    }

    private void displayDeparturePointsWarningMessages(Map<String, List<ExternalEncodingDictionaryDto>> matches,
                                                       List<PlanBatchDto> planBatches) {
        Function<PlanBatchDto, String> extractDepartureCode =
                p -> extractField(p.getDeparturePoint(), RouteNodeDto::getCode);

        WarningMessage message = getWarningMessageData(extractDepartureCode, matches, planBatches);

        if (!message.getNoMatchesFound().isBlank()) {
            Toasts.showInfo(format(
                    messagesBundle.getString("departurePointsDescriptionsNotFound"),
                    message.getNoMatchesFound()), Duration.ofSeconds(10));
        }

        if (!message.getTooManyMatchesFound().isBlank()) {
            Toasts.showInfo(format(messagesBundle.getString("departurePointsTooManyDescriptions"),
                    message.getTooManyMatchesFound()), Duration.ofSeconds(10));
        }
    }

    private void displayDestinationPointsWarningMessages(Map<String, List<ExternalEncodingDictionaryDto>> matches,
                                                         List<PlanBatchDto> planBatches) {
        Function<PlanBatchDto, String> extractDestinationCode =
                p -> extractField(p.getDestinationPoint(), RouteNodeDto::getCode);

        WarningMessage message = getWarningMessageData(extractDestinationCode, matches, planBatches);

        if (!message.getNoMatchesFound().isBlank()) {
            Toasts.showInfo(format(
                    messagesBundle.getString("destinationPointsDescriptionsNotFound"),
                    message.getNoMatchesFound()), Duration.ofSeconds(10));
        }

        if (!message.getTooManyMatchesFound().isBlank()) {
            Toasts.showInfo(format(messagesBundle.getString("destinationPointsTooManyDescriptions"),
                    message.getTooManyMatchesFound()), Duration.ofSeconds(10));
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

    @Getter
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class WarningMessage {
        String noMatchesFound;
        String tooManyMatchesFound;
    }
}
