
package edu.course.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingManagerTest {

    @Mock
    private IPaymentGateway paymentGateway;

    @Mock
    private INotificationService notificationService;

    @Mock
    private IEventRepository eventRepository;

    private BookingManager bookingManager;

    @BeforeEach
    void setUp() {
        bookingManager = new BookingManager(
                paymentGateway,
                notificationService,
                eventRepository
        );
    }

    private BookingRequest createValidRequest() {
        return new BookingRequest(
                "C001",
                "E001",
                2,
                1500,
               CustomerType.NEW,
               0,
               false

        );
    }

    @Test
    void successfulBooking() {

        BookingRequest request = createValidRequest();

        when(eventRepository.isSoldOut("E001"))
                .thenReturn(false);

        when(paymentGateway.processPayment(2850))
                .thenReturn("TXN123");

        String transactionId = bookingManager.processBooking(request);

        assertEquals("TXN123", transactionId);

        verify(eventRepository, times(1))
                .isSoldOut("E001");

        verify(paymentGateway, times(1))
                .processPayment(2850);

        verify(eventRepository, times(1))
                .saveBooking(any(Booking.class));

        verify(notificationService, times(1))
                .sendConfirmation("C001", "TXN123");
    }

    @ParameterizedTest
    @CsvSource({
            "0, 1500",
            "6, 1500",
            "2, 0",
            "2, -100"
    })
    void rejectsInvalidBookingRequests(int quantity, int price) {

        BookingRequest request = new BookingRequest(
                "C001",
                "E001",
                quantity,
                price
        );

        assertFalse(request.isValid());

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingManager.processBooking(request)
        );

        verifyNoInteractions(
                eventRepository,
                paymentGateway,
                notificationService
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void rejectsInvalidCustomerId(String customerId) {

        BookingRequest request = new BookingRequest(
                customerId,
                "E001",
                2,
                1500
        );

        assertFalse(request.isValid());

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingManager.processBooking(request)
        );

        verifyNoInteractions(
                eventRepository,
                paymentGateway,
                notificationService
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void rejectsInvalidEventId(String eventId) {

        BookingRequest request = new BookingRequest(
                "C001",
                eventId,
                2,
                1500
        );

        assertFalse(request.isValid());

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingManager.processBooking(request)
        );

        verifyNoInteractions(
                eventRepository,
                paymentGateway,
                notificationService
        );
    }

    @Test
    void rejectsBookingWhenEventIsSoldOut() {

        BookingRequest request = createValidRequest();

        when(eventRepository.isSoldOut("E001"))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> bookingManager.processBooking(request)
        );

        verify(eventRepository, times(1))
                .isSoldOut("E001");

        verifyNoInteractions(
                paymentGateway,
                notificationService
        );

        verify(eventRepository, never())
                .saveBooking(any(Booking.class));
    }

    @Test
    void rejectsBookingWhenPaymentFails() {

        BookingRequest request = createValidRequest();

        when(eventRepository.isSoldOut("E001"))
                .thenReturn(false);

        when(paymentGateway.processPayment(2850))
                .thenReturn(null);

        assertThrows(
                IllegalStateException.class,
                () -> bookingManager.processBooking(request)
        );

        verify(eventRepository, times(1))
                .isSoldOut("E001");

        verify(paymentGateway, times(1))
                .processPayment(2850);

        verify(eventRepository, never())
                .saveBooking(any(Booking.class));

        verifyNoInteractions(notificationService);
    } 
    
       @Test
    void passesDiscountedAmountToPaymentGateway() {
        BookingRequest request = new BookingRequest(
                "C001",
                "E001",
                2,
                1500,
                CustomerType.REGULAR,
                0,
                true
        );

        when(eventRepository.isSoldOut("E001"))
                .thenReturn(false);

        when(paymentGateway.processPayment(anyInt()))
                .thenReturn("TXN2700");

        String transactionId = bookingManager.processBooking(request);

        assertEquals("TXN2700", transactionId);

        verify(paymentGateway, times(1))
                .processPayment(2700);
    }
}
