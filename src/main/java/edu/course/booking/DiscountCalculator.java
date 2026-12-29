package edu.course.booking;
public class DiscountCalculator {
    
    private static final int BASE_DISCOUNT = 5;

    public int calculateDiscount(CustomerType customerType,int totalOrdersInLastYear, boolean subscribedToNewsletter) {
        if (customerType == null) {
            throw new IllegalArgumentException("Customer type is required");
        }
        if (totalOrdersInLastYear < 0) {
            throw new IllegalArgumentException("Order count cannot be negative");
        }
        return BASE_DISCOUNT;
    }
    
}