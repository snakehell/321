package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderCommentDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.web.plannedorders.oilproduct.PlannedOrderByOilProductReportDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilProductPrintedFormMapper.MethodNames.BUILD_COMMENTS;
import static com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilProductPrintedFormMapper.MethodNames.BUILD_PRODUCTS;
import static com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderPrintedFormMapper.MethodNames.BUILD_TRANSPORTATION_CONTRACT;
import static com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderPrintedFormMapper.MethodNames.EXTRACT_EXECUTORS;
import static com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderPrintedFormMapper.MethodNames.EXTRACT_SIGNATORY;

@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public abstract class PlannedOrderOilProductPrintedFormMapper extends PlannedOrderPrintedFormMapper {

    @Mapping(target = "outgoingNumber", source = "plannedOrder.outgoingNumber")
    @Mapping(target = "letterDate", source = "plannedOrder.letterDate")
    @Mapping(target = "changedOutgoingNumber", source = "plannedOrder.changedOutgoingNumber")
    @Mapping(target = "changedDate", source = "plannedOrder.changedDate")
    @Mapping(target = "changeNumber", source = "plannedOrder.changeNumber")
    @Mapping(target = "correction", expression = "java(!holder.getPlannedOrder().isFirstVersion())")
    @Mapping(target = "addressee", source = "plannedOrder.addressee")
    @Mapping(target = "period", source = "plannedOrder.period")
    @Mapping(target = "appendixNumber", source = "plannedOrder.appendixNumber")
    @Mapping(target = "header", source = "plannedOrder.header")
    @Mapping(target = "transportationContract", source = "plannedOrder",
            qualifiedByName = BUILD_TRANSPORTATION_CONTRACT)
    @Mapping(target = "authorityDocumentNumber", source = "plannedOrder.authorityDocument.number")
    @Mapping(target = "authorityDocumentDate", source = "plannedOrder.authorityDocument.sinceDate")
    @Mapping(target = "signatory", source = "plannedOrder.authorityDocument", qualifiedByName = EXTRACT_SIGNATORY)
    @Mapping(target = "executors", source = "plannedOrder.executors", qualifiedByName = EXTRACT_EXECUTORS)
    @Mapping(target = "products", source = "holder", qualifiedByName = BUILD_PRODUCTS)
    @Mapping(target = "comments", source = "holder", qualifiedByName = BUILD_COMMENTS)
    public abstract PlannedOrderOilProductPrintedForm mapToPrintedForm(
            PlannedOrderOilProductPrintedFormValuesHolder holder);

    @Named(BUILD_PRODUCTS)
    protected List<PlannedOrderOilProductPrintedForm.Product> buildProducts(
            PlannedOrderOilProductPrintedFormValuesHolder holder) {

        return holder.getReports()
                .stream()
                .sorted(Comparator.comparingInt(PlannedOrderByOilProductReportDto::getSortNumber))
                .map(r -> buildProduct(
                        r, holder.getStarsCountMap(), holder.getMatchingHelper(), holder.getDestinationPointsMap()))
                .collect(Collectors.toList());
    }

    private PlannedOrderOilProductPrintedForm.Product buildProduct(
            PlannedOrderByOilProductReportDto report,
            Map<PlannedOrderCommentDto, Integer> starsCountMap,
            ExternalDescriptionsMatchingHelper matchingHelper,
            Map<SalesPlaceDto, RouteNodeDto> destinationPointsMap) {

        List<PlannedOrderOilProductPrintedForm.ProducerDeparturePoint> producerDeparturePoints = report.getRows()
                .stream()
                .collect(Collectors.groupingBy(PlannedOrderByOilProductReportDto.Row::getProducerRouteNode))
                .values()
                .stream()
                .sorted(Comparator.comparing(r -> r.get(0).getProducerRouteNode().getSortNumber()))
                .map(r -> buildProducerDeparturePoint(r, starsCountMap, matchingHelper, destinationPointsMap))
                .collect(Collectors.toList());

        return PlannedOrderOilProductPrintedForm.Product.builder()
                .productName(matchingHelper.getDescription(report.getProduct(),
                                MaterialTechnicalResourceNodeDto::getCode,
                                ExternalEncodingDictionaryDocumentType.PRODUCT)
                        .orElseGet(() -> report.getProduct().getName()))
                .producerDeparturePoints(producerDeparturePoints)
                .build();
    }

    private PlannedOrderOilProductPrintedForm.ProducerDeparturePoint buildProducerDeparturePoint(
            List<PlannedOrderByOilProductReportDto.Row> rows,
            Map<PlannedOrderCommentDto, Integer> starsCountMap,
            ExternalDescriptionsMatchingHelper matchingHelper,
            Map<SalesPlaceDto, RouteNodeDto> destinationPointsMap) {

        List<PlannedOrderOilProductPrintedForm.DestinationPoint> destinationPoints = rows.stream()
                .sorted(Comparator.comparingInt(r -> r.getDestinationPoint().getSortNumber()))
                .map(r -> buildDestinationPoint(r, starsCountMap, matchingHelper, destinationPointsMap))
                .collect(Collectors.toList());

        ProducerRouteNodeDto firstRouteNode = rows.get(0).getProducerRouteNode();
        return PlannedOrderOilProductPrintedForm.ProducerDeparturePoint.builder()
                .producerName(firstRouteNode.getProducer().getName())
                .departurePointName(matchingHelper.getDescription(firstRouteNode.getDeparturePoint(),
                                RouteNodeDto::getCode,
                                ExternalEncodingDictionaryDocumentType.ROUTE_NODE)
                        .orElseGet(() -> firstRouteNode.getDeparturePoint().getName()))
                .destinationPoints(destinationPoints)
                .build();
    }

    private PlannedOrderOilProductPrintedForm.DestinationPoint buildDestinationPoint(
            PlannedOrderByOilProductReportDto.Row row,
            Map<PlannedOrderCommentDto, Integer> starsCountMap,
            ExternalDescriptionsMatchingHelper matchingHelper,
            Map<SalesPlaceDto, RouteNodeDto> destinationPointsMap) {

        RouteNodeDto destinationPoint = destinationPointsMap.get(row.getDestinationPoint().getSalesPlace());
        String destinationPointName = matchingHelper.getDescription(destinationPoint,
                        RouteNodeDto::getCode,
                        ExternalEncodingDictionaryDocumentType.ROUTE_NODE)
                .orElseGet(() -> matchingHelper.getDescription(row.getDestinationPoint().getSalesPlace(),
                                SalesPlaceDto::getCode,
                                ExternalEncodingDictionaryDocumentType.SALES_PLACE)
                        .orElseGet(() -> Optional.ofNullable(destinationPoint)
                                .map(RouteNodeDto::getName)
                                .orElseGet(() -> row.getDestinationPoint().getSalesPlace().getName())));
        int starsCount = starsCountMap.getOrDefault(row.getDestinationPoint().getComment(), 0);
        int textEndIndex = destinationPointName.length();
        int starsEndIndex = textEndIndex + (starsCount != 0
                ? starsCount + 1
                : starsCount);

        return PlannedOrderOilProductPrintedForm.DestinationPoint.builder()
                .destinationPointName(destinationPointName)
                .startOfThePeriodRemains(row.getStartOfThePeriodRemains().getAmount())
                .mobileLeftovers(row.getMobileLeftovers().getAmount())
                .acceptance(row.getAcceptanceOgl().getAmount())
                .previousAcceptance(row.getAcceptanceOgl().getPreviousItemAmount())
                .delivery(row.getDelivery().getAmount())
                .previousDelivery(row.getDelivery().getPreviousItemAmount())
                .starsCount(starsCountMap.getOrDefault(row.getDestinationPoint().getComment(), 0))
                .excelFontParameters(buildExcelFontParameters(textEndIndex, starsEndIndex, 0, textEndIndex))
                .build();
    }

    @Named(BUILD_COMMENTS)
    protected List<PlannedOrderOilProductPrintedForm.Comment> buildComments(
            PlannedOrderOilProductPrintedFormValuesHolder holder) {

        return holder.getPlannedOrder()
                .getComments()
                .stream()
                .sorted(Comparator.comparingInt(PlannedOrderCommentDto::getSortNumber))
                .map(comment -> {
                    String text = comment.getComment();
                    int starsCount = holder.getStarsCountMap().getOrDefault(comment, 0);
                    int starsEndIndex = starsCount != 0
                            ? starsCount + 1
                            : starsCount;

                    return PlannedOrderOilProductPrintedForm.Comment.builder()
                            .text(text)
                            .starsCount(starsCount)
                            .excelFontParameters(buildExcelFontParameters(
                                0, starsEndIndex, starsEndIndex, starsEndIndex + text.length()))
                            .build();
                })
                .toList();
    }

    private List<ExcelFontParameters> buildExcelFontParameters(int starsStartIndex, int starsEndIndex,
                                                               int textStartIndex, int textEndIndex) {
        List<ExcelFontParameters> excelFontParameters = new ArrayList<>();

        excelFontParameters.add(ExcelFontParameters.builder()
                .fontColor(IndexedColors.RED)
                .startIndex(starsStartIndex)
                .endIndex(starsEndIndex)
                .build());

        excelFontParameters.add(ExcelFontParameters.builder()
                .startIndex(textStartIndex)
                .endIndex(textEndIndex)
                .build());

        return excelFontParameters;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String BUILD_PRODUCTS = "buildProducts";
        static final String BUILD_COMMENTS = "buildComments";
    }
}
