package edu.course.booking;


public class DiscountCalculator {
    private static final int BASE_DISCOUNT = 5;
    private static final int NEWSLETTER_BONUS = 2;
    private static final int LOYALTY_BONUS = 5;
    private static final int MAX_DISCOUNT = 15;
    public int calculateDiscount(CustomerType customerType,
                                 int totalOrdersInLastYear,
                                 boolean subscribedToNewsletter) {
        if (customerType == null) {
            throw new IllegalArgumentException("Customer type is required");
        }
        if (totalOrdersInLastYear < 0) {
            throw new IllegalArgumentException("Order count cannot be negative");
        }
        if (customerType == CustomerType.NEW && totalOrdersInLastYear >= 10) {
            throw new IllegalArgumentException("NEW customers cannot have 10 or more orders");
        }
        int discount = BASE_DISCOUNT + customerTypeBonus(customerType);
        if (subscribedToNewsletter) {
            discount += NEWSLETTER_BONUS;
        }
        if (totalOrdersInLastYear >= 10) {
            discount += LOYALTY_BONUS;
        }
            return Math.min(discount, MAX_DISCOUNT);
    }

    private int customerTypeBonus(CustomerType customerType) {
        switch (customerType) {
            case REGULAR:
                return 3;
            case PREMIUM:
                return 5;
            case NEW:
            default:
                return 0;
        }
    }
}