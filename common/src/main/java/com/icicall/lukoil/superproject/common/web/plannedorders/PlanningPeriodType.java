package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.SplitPeriodType;

import java.time.Period;

/**
 * Тип периода планирования.
 */
public enum PlanningPeriodType implements SplitPeriodType {
    /**
     * Месячная заявка.
     */
    MONTH() {
        @Override
        public int partitionsCount() {
            return 1;
        }

        @Override
        public Period partitionDuration() {
            return Period.ofMonths(1);
        }
    },

    /**
     * Квартальная заявка.
     */
    QUARTER() {
        @Override
        public int partitionsCount() {
            return 3;
        }

        @Override
        public Period partitionDuration() {
            return Period.ofMonths(1);
        }
    },

    /**
     * Годовая заявка.
     */
    YEAR() {
        @Override
        public int partitionsCount() {
            return 4;
        }

        @Override
        public Period partitionDuration() {
            return Period.ofMonths(3);
        }
    }
}
