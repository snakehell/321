package com.icicall.lukoil.superproject.application.downloadreports.productmovements;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsFlatRowDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductMovementsPrintedFormBuilder {
    ProductMovementsPrintedFormPositionsQuery query;

    /**
     * Строит отчет движения продуктов за месяц на основе танкерных номинаций и связанных с ними коносаментов.
     *
     * @param searchCriteria содержит в себе информацию об отчетном месяце и пользователе.
     * @return отчет {@link ProductMovementsPrintedForm}
     */
    public ProductMovementsPrintedForm build(@NonNull ProductMovementsSearchCriteria searchCriteria) {
        List<ProductMovementsFlatRowDto> flatRows = query.perform(searchCriteria);

        if (CollectionUtils.isEmpty(flatRows)) {
            return null;
        }

        // Группировка строк по порту; продукту; контракту + станции отгрузки.
        var groupedRows = flatRows.stream()
                .collect(Collectors.groupingBy(ProductMovementsFlatRowDto::getPort,
                        Collectors.groupingBy(ProductMovementsFlatRowDto::getProduct,
                                Collectors.groupingBy(item -> new ProductPositionGroupingKey(
                                                item.getContract(),
                                                item.getDispatchStation()),
                                        Collectors.toList()))));

        // Пул значений "Масса брутто к отгрузке, т" позиций танкерных номинаций.
        Map<UUID, BigDecimal> tankerloadPositionMonthPlansPool = buildMonthPlansPool(flatRows);

        return ProductMovementsPrintedForm.builder()
                .month(DateUtils.convertToDate(searchCriteria.getMonth().atDay(1)))
                .ports(buildPorts(groupedRows, tankerloadPositionMonthPlansPool))
                .build();
    }

    /**
     * Заполняет пул значений "Масса брутто к отгрузке, т" позиций танкерных номинаций.
     *
     * @param flatRows данные по танкерным номинациям и коносаментам.
     * @return пул значений "Плана на месяц" с ключом - значением id позиции танкерной номинации.
     */
    private Map<UUID, BigDecimal> buildMonthPlansPool(List<ProductMovementsFlatRowDto> flatRows) {
        return flatRows.stream()
                .collect(Collectors.toMap(ProductMovementsFlatRowDto::getTankerloadPositionId,
                        ProductMovementsFlatRowDto::getMonthPlan, (p1, p2) -> p2));
    }

    /**
     * Строит список объектов {@link ProductMovementsPrintedForm.Port} на основе
     * сгруппированных данных по портам.
     *
     * @param portMap сгруппированные данные по портам.
     * @param tankerloadPositionMonthPlansPool пул значений "Масса брутто к отгрузке, т" позиций танкерных номинаций.
     * @return список данных по портам.
     */
    private List<ProductMovementsPrintedForm.Port> buildPorts(
            Map<String, Map<String, Map<ProductPositionGroupingKey, List<ProductMovementsFlatRowDto>>>> portMap,
            Map<UUID, BigDecimal> tankerloadPositionMonthPlansPool) {

        List<ProductMovementsPrintedForm.Port> ports = portMap.entrySet()
                .stream()
                .map(portEntry -> new ProductMovementsPrintedForm.Port(
                        portEntry.getKey(),
                        buildProducts(portEntry.getValue())))
                .sorted(Comparator.comparing(ProductMovementsPrintedForm.Port::getName))
                .collect(Collectors.toList());

        ports.stream().flatMap(port -> port.getProducts().stream())
                .flatMap(product -> product.getPositions().stream())
                .forEach(productPosition -> productPosition.setMonthPlan(
                                calculateMonthPlan(productPosition.getRows(), tankerloadPositionMonthPlansPool)));
        return ports;
    }

    /**
     * Строит список объектов {@link ProductMovementsPrintedForm.Product} на основе
     * сгруппированных данных по продуктам.
     *
     * @param productMap сгруппированные данные по продуктам.
     * @return список данных по продуктам.
     */
    private List<ProductMovementsPrintedForm.Product> buildProducts(
            Map<String, Map<ProductPositionGroupingKey, List<ProductMovementsFlatRowDto>>> productMap) {

        return productMap.entrySet()
                .stream()
                .map(productEntry -> new ProductMovementsPrintedForm.Product(
                        productEntry.getKey(),
                        buildProductPositions(productEntry.getValue())))
                .sorted(Comparator.comparing(ProductMovementsPrintedForm.Product::getName))
                .collect(Collectors.toList());
    }

    /**
     * Строит список объектов {@link ProductMovementsPrintedForm.ProductPosition} на основе
     * сгруппированных данных по контрактам и станциям отгрузки.
     *
     * @param productPositionMap сгруппированные данные по контрактам и станциям отгрузки.
     * @return список данных по контрактам и станциям отгрузки.
     */
    private List<ProductMovementsPrintedForm.ProductPosition> buildProductPositions(
            Map<ProductPositionGroupingKey, List<ProductMovementsFlatRowDto>> productPositionMap) {

        return productPositionMap.entrySet()
                .stream()
                .map(productPositionEntry -> ProductMovementsPrintedForm.ProductPosition.builder()
                        .contract(productPositionEntry.getKey().getContract())
                        .dispatchStation(productPositionEntry.getKey().getDispatchStation())
                        .rows(buildProductPositionRows(productPositionEntry.getValue()))
                        .build())
                .sorted(Comparator.comparing(ProductMovementsPrintedForm.ProductPosition::getDispatchStation,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(ProductMovementsPrintedForm.ProductPosition::getContract,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    /**
     * Рассчитывает значение поля {@link ProductMovementsPrintedForm.ProductPosition#monthPlan "План на месяц"}
     * формы отчета.
     *
     * <p>Считает сумму оставшихся значений из пула <code>tankerloadPositionMonthPlansPool</code>,
     * соответствующих позициям танкерных номинаций. Значения достаются из пула по
     * {@link ProductMovementsPrintedForm.ProductPositionRow#tankerloadPositionId id позиций танкерных номинаций}.
     * При использовании значения удаляются, что необходимо для избежания дублирования их в отчете.
     *
     * @param rows сгруппированные для позиции продукта данные.
     * @param tankerloadPositionMonthPlansPool пул значений "Масса брутто к отгрузке, т" позиций танкерных номинаций.
     * @return Сумму значений или ноль, если значений не нашлось.
     */
    private BigDecimal calculateMonthPlan(List<ProductMovementsPrintedForm.ProductPositionRow> rows,
                                         Map<UUID, BigDecimal> tankerloadPositionMonthPlansPool) {
        return rows.stream()
                .map(ProductMovementsPrintedForm.ProductPositionRow::getTankerloadPositionId)
                .distinct()
                .map(positionId -> Objects.requireNonNullElse(
                        tankerloadPositionMonthPlansPool.remove(positionId),
                        BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Строит список строк {@link ProductMovementsPrintedForm.ProductPositionRow}
     * на основе списка из сгруппированных данных.
     *
     * @param flatRows данные, сгруппированные по порту, продукту, контракту и станции назначения.
     * @return список строк по позиции продукта.
     */
    private List<ProductMovementsPrintedForm.ProductPositionRow> buildProductPositionRows(
            List<ProductMovementsFlatRowDto> flatRows) {
        List<ProductMovementsPrintedForm.ProductPositionRow> rows = flatRows.stream()
                .map(flatRow -> ProductMovementsPrintedForm.ProductPositionRow.builder()
                        .tankerloadPositionId(flatRow.getTankerloadPositionId())
                        .shippingDateSince(flatRow.getShippingDateSince())
                        .shippingDateTill(flatRow.getShippingDateTill())
                        .actualLoadingDate(flatRow.getActualLoadingDate())
                        .tankerShipment(flatRow.getTankerShipment())
                        .tanker(flatRow.getTanker())
                        .blNumber(flatRow.getBlNumber())
                        .build())
                .sorted(Comparator.comparing(ProductMovementsPrintedForm.ProductPositionRow::getShippingDateSince,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(ProductMovementsPrintedForm.ProductPositionRow::getActualLoadingDate))
                .collect(Collectors.toList());

        // Обозначение первой строки.
        rows.stream()
                .findFirst()
                .ifPresent(firstRow -> firstRow.setFirstRow(true));
        return rows;
    }

    /**
     * Ключ для группировки позиций продукта по контракту и станции назначения.
     */
    @Value
    private static class ProductPositionGroupingKey {
        String contract;
        String dispatchStation;
    }
}
