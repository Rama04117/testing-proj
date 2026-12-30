
package edu.course.booking;

public class BookingManager {
    private final IPaymentGateway paymentGateway;
    private final INotificationService notificationService;
    private final IEventRepository eventRepository;
    private final DiscountCalculator discountCalculator = new DiscountCalculator();

    public BookingManager(IPaymentGateway paymentGateway,
                          INotificationService notificationService,
                          IEventRepository eventRepository) {
        this.paymentGateway = paymentGateway;
        this.notificationService = notificationService;
        this.eventRepository = eventRepository;
    }

    public String processBooking(BookingRequest request) {
        if (request == null || !request.isValid()) {
            throw new IllegalArgumentException("Invalid booking request");
        }

        boolean soldOut = eventRepository.isSoldOut(request.getEventId());
        if (soldOut) {
            throw new IllegalStateException("Event is sold out");
        }

        int subtotalInCents = request.getTicketQuantity()
                * request.getPricePerTicketInCents();

        int discountPercentage = discountCalculator.calculateDiscount(
                request.getCustomerType(),
                request.getTotalOrdersInLastYear(),
                request.isSubscribedToNewsletter()
        );

        int discountInCents = subtotalInCents * discountPercentage / 100;
        int finalAmountInCents = subtotalInCents - discountInCents;

        String transactionId = paymentGateway.processPayment(finalAmountInCents);

        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalStateException("Payment Failed");
        }

        eventRepository.saveBooking(new Booking(request, transactionId));
        notificationService.sendConfirmation(request.getCustomerId(), transactionId);

        return transactionId;
    }
}
