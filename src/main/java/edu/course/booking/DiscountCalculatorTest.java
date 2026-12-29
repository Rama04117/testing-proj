package edu.course.booking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class DiscountCalculatorTest {

    private final DiscountCalculator calculator =
            new DiscountCalculator();

    // Pairwise test cases for all feasible valid combinations
    @ParameterizedTest
    @CsvSource({
            "NEW, 0, false, 5",
            "NEW, 0, true, 7",
            "REGULAR, 10, false, 13",
            "REGULAR, 0, true, 10",
            "PREMIUM, 0, false, 10",
            "PREMIUM, 10, true, 15"
    })
    void calculatesDiscountForPairwiseCombinations(
            CustomerType customerType,
            int totalOrdersInLastYear,
            boolean subscribedToNewsletter,
            int expectedDiscount) {

        int actualDiscount = calculator.calculateDiscount(
                customerType,
                totalOrdersInLastYear,
                subscribedToNewsletter
        );

        assertEquals(expectedDiscount, actualDiscount);
    }

    // Invalid input tests

    @Test
    void rejectsNullCustomerType() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateDiscount(null, 0, false)
        );
    }

    @Test
    void rejectsNegativeOrderCount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        CustomerType.REGULAR, -1, false)
        );
    }

    @Test
    void rejectsNewCustomerWithTenOrMoreOrders() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        CustomerType.NEW, 10, false)
        );
    }

    // Maximum discount cap test

    @Test
    void doesNotExceedMaximumDiscountOf15Percent() {

        int discount = calculator.calculateDiscount(
                CustomerType.PREMIUM,
                10,
                true
        );

        assertEquals(15, discount);
    }
}