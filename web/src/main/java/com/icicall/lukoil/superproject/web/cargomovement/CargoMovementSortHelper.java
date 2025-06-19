package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.LoadingOrdersReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.NominationPositionsReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.RouteTelegramNumberReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.StampDatesReportDto;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.model.SortMeta;
import org.primefaces.model.SortOrder;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import java.util.Optional;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsFirst;

@Component
@ViewScoped
@SuppressWarnings("unused")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementSortHelper {

    DataTable cargoMovementDataTable;

    @PostConstruct
    private void init() {
        FacesContext facesContext = FacesContext.getCurrentInstance();

        this.cargoMovementDataTable = (DataTable) facesContext.getViewRoot()
                .findComponent(DataTablePath.CARGO_MOVEMENT.getDataTableId());
    }

    public int sortChildDocuments(ChildDocumentsReportDto item1,
                                  ChildDocumentsReportDto item2) {
        return resolveSortOrder(ColumnInfo.CHILD_DOCUMENT.getColumnId()).isDescending()
                ? compareByField(ChildDocumentsReportDto::getMaxDocumentDate, item1, item2)
                : compareByField(ChildDocumentsReportDto::getMinDocumentDate, item1, item2);
    }

    public int sortShipmentRequests(ContractDto contract1,
                                    ContractDto contract2) {
        return comparing(ContractDto::getFullNumber, nullsFirst(naturalOrder()))
                .thenComparing(ContractDto::getAdditionalAgreementNumber, nullsFirst(naturalOrder()))
                .compare(contract1, contract2);
    }

    public int sortRouteTelegramNumbers(CargoMovementReportDto item1,
                                        CargoMovementReportDto item2) {
        val routeTelegram1 = item1.getRouteTelegramNumbers();
        val routeTelegram2 = item2.getRouteTelegramNumbers();

        if (item1.getDataType() == ReportDataType.SHIPMENT) {
            return compareByField(RouteTelegramNumberReportDto::getFullNumber, routeTelegram1, routeTelegram2);
        }

        return resolveSortOrder(ColumnInfo.ROUTE_TELEGRAM_NUMBER.getColumnId()).isDescending()
                ? compareByField(RouteTelegramNumberReportDto::getMaxNumber, routeTelegram1, routeTelegram2)
                : compareByField(RouteTelegramNumberReportDto::getMinNumber, routeTelegram1, routeTelegram2);
    }

    public int sortLoadingOrders(LoadingOrdersReportDto item1,
                                 LoadingOrdersReportDto item2) {
        return resolveSortOrder(ColumnInfo.LOADING_ORDER.getColumnId()).isDescending()
                ? compareByField(LoadingOrdersReportDto::getMaxOrderDate, item1, item2)
                : compareByField(LoadingOrdersReportDto::getMinOrderDate, item1, item2);
    }

    public int sortStampDates(StampDatesReportDto item1,
                              StampDatesReportDto item2) {
        return resolveSortOrder(ColumnInfo.STAMP_DATE.getColumnId()).isDescending()
                ? compareByField(StampDatesReportDto::getMaxStampDate, item1, item2)
                : compareByField(StampDatesReportDto::getMinStampDate, item1, item2);
    }

    public int sortNominationPositions(NominationPositionsReportDto item1,
                                       NominationPositionsReportDto item2) {
        return resolveSortOrder(ColumnInfo.NOMINATION_POSITIONS.getColumnId()).isDescending()
                ? compareByField(NominationPositionsReportDto::getMaxSinceDate, item1, item2)
                : compareByField(NominationPositionsReportDto::getMinSinceDate, item1, item2);
    }

    private <T, U extends Comparable<? super U>> int compareByField(Function<T, U> keyExtractor,
                                                                    T object1,
                                                                    T object2) {

        Function<T, U> nullSafeKeyExtractor = obj -> extractField(obj, keyExtractor);

        return comparing(nullSafeKeyExtractor, nullsFirst(naturalOrder()))
                .compare(object1, object2);
    }

    private SortOrder resolveSortOrder(String columnId) {
        val sortBy = cargoMovementDataTable.getSortByAsMap();

        return Optional.ofNullable(sortBy.get(columnId))
                .map(SortMeta::getOrder)
                .orElse(SortOrder.UNSORTED);
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Getter(value = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    private enum ColumnInfo {
        ROUTE_TELEGRAM_NUMBER(DataTablePath.CARGO_MOVEMENT.getDataTableId()
                + ":routeTelegramNumber"),
        CHILD_DOCUMENT(DataTablePath.CARGO_MOVEMENT.getDataTableId()
                + ":childDocument"),
        LOADING_ORDER(DataTablePath.CARGO_MOVEMENT.getDataTableId()
                + ":loadingOrder"),
        STAMP_DATE(DataTablePath.CARGO_MOVEMENT.getDataTableId()
                + ":stampDate"),
        NOMINATION_POSITIONS(DataTablePath.CARGO_MOVEMENT.getDataTableId() + ":nominationPositions");

        String columnId;
    }
}
