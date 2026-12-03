package com.vtu.gech.library.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calculates late-return overdue days and fines according to GECH Library rules.
 * Default fine rate: Rs. 5.00 per overdue day.
 */
public final class FineCalculator {

    public static final BigDecimal DEFAULT_FINE_PER_DAY = new BigDecimal("5.00");
    public static final int STUDENT_LOAN_DAYS = 14;
    public static final int TEACHER_LOAN_DAYS = 30;

    private FineCalculator() {
    }

    /**
     * Computes the number of overdue days between dueDate and returnDate.
     *
     * @param dueDate    scheduled return date
     * @param returnDate actual return date (or today for live overdue checks)
     * @return non-negative days overdue
     */
    public static int calculateOverdueDays(LocalDate dueDate, LocalDate returnDate) {
        if (dueDate == null || returnDate == null || !returnDate.isAfter(dueDate)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(dueDate, returnDate);
    }

    /**
     * Computes fine amount in INR at Rs. 5.00 per overdue day.
     *
     * @param daysOverdue overdue day count
     * @return BigDecimal fine amount scaled to 2 decimal places
     */
    public static BigDecimal calculateFine(int daysOverdue) {
        if (daysOverdue <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return DEFAULT_FINE_PER_DAY.multiply(BigDecimal.valueOf(daysOverdue));
    }
}
