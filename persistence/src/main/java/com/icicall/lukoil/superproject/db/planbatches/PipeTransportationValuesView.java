package com.icicall.lukoil.superproject.db.planbatches;

import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.math.BigDecimal;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.utils.Constants.HUNDRED;
import static com.icicall.lukoil.superproject.db.Tables.ORDER_SERVICES;
import static com.icicall.lukoil.superproject.db.Tables.SERVICE_PAYMENTS;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.firstValue;
import static org.jooq.impl.DSL.lastValue;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.partitionBy;
import static org.jooq.impl.DSL.round;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.when;

public class PipeTransportationValuesView {
    public static final Field<BigDecimal> HEAD_VALUE = field("head_value", BigDecimal.class);
    public static final Field<BigDecimal> TAIL_VALUE = field("tail_value", BigDecimal.class);
    public static final Field<BigDecimal> LOSS_COEFFICIENT = field("loss_coefficient", BigDecimal.class);

    //TODO: move to DB
    public static Select<? extends Record> buildPipeTransportationValues(Field<UUID> shippingDocumentId) {
        val transportationOrderValuesGroup = name("shippingDocumentValuesGroup")
                .as(partitionBy(ORDER_SERVICES.SHIPPING_DOCUMENT_ID)
                        .orderBy(ORDER_SERVICES.PROVIDER_SERIAL_NUMBER,
                                ORDER_SERVICES.SERVICE_SERIAL_NUMBER,
                                SERVICE_PAYMENTS.QUANTITY_OUT.desc())
                        .rangeBetweenUnboundedPreceding()
                        .andUnboundedFollowing());

        val headValue = firstValue(SERVICE_PAYMENTS.QUANTITY_IN)
                .over(transportationOrderValuesGroup);
        val tailValue = lastValue(SERVICE_PAYMENTS.QUANTITY_OUT)
                .over(transportationOrderValuesGroup);
        val lossCoefficient = calculateLossCoefficient(headValue, tailValue);

        return select(headValue.as(HEAD_VALUE),
                tailValue.as(TAIL_VALUE),
                lossCoefficient.as(LOSS_COEFFICIENT))
                .from(ORDER_SERVICES)
                .join(SERVICE_PAYMENTS).on(ORDER_SERVICES.ID.eq(SERVICE_PAYMENTS.ORDER_SERVICE_ID))
                .where(ORDER_SERVICES.SHIPPING_DOCUMENT_ID.eq(shippingDocumentId)
                        .andNot(SERVICE_PAYMENTS.DELETED)
                        .and(SERVICE_PAYMENTS.RELATED_SERVICE_PAYMENT_ID.isNull()))
                .window(transportationOrderValuesGroup)
                .limit(1);
    }

    /**
     * Метод считает коэффициент потерь, используя объемы на "голове" и "хвосте".
     * Аналогично методу getLossCoefficient() в PipeTransportation.
     * @param  headValue Объем на "голове"
     * @param  tailValue Объем на "хвосте"
     * @return Коэффициент потерь
     */
    private static Field<BigDecimal> calculateLossCoefficient(Field<BigDecimal> headValue,
                                                              Field<BigDecimal> tailValue) {
        return when(tailValue.eq(BigDecimal.ZERO), HUNDRED)
                .otherwise(cast(HUNDRED, BigDecimal.class)
                        .subtract(round(tailValue.divide(headValue), 6).multiply(100)));
    }

    /**
     * Метод считает ожидаемое значение объема на "хвосте".
     * Формула: Объем позиции * (100 - Коэффициент потерь) / 100
     * @param headValue        Объем на голове
     * @param lossCoefficient  Коэффициент потерь
     * @return Ожидаемое значение объема на "хвосте"
     */
    public static Field<BigDecimal> calculateExpectedTailVolume(Field<BigDecimal> headValue,
                                                                Field<BigDecimal> lossCoefficient) {

        return round(headValue.multiply(
                        (cast(HUNDRED, BigDecimal.class).subtract(lossCoefficient)))
                .divide(100), 3);
    }

    /**
     * Перегруженный метод для случая, когда коэффициент потерь представлен как BigDecimal.
     *
     * @param headValue        Объем на голове
     * @param lossCoefficient  Коэффициент потерь
     * @return Ожидаемое значение объема на "хвосте"
     */
    public static Field<BigDecimal> calculateExpectedTailVolume(Field<BigDecimal> headValue,
                                                                BigDecimal lossCoefficient) {

        return calculateExpectedTailVolume(headValue, cast(lossCoefficient, BigDecimal.class));
    }
}
