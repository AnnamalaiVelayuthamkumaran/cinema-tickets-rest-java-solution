package uk.gov.dwp.engineering.recruitment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.dwp.engineering.recruitment.domain.TicketRequest;
import uk.gov.dwp.engineering.recruitment.domain.TicketType;
import uk.gov.dwp.engineering.recruitment.exception.InvalidBookingException;
import uk.gov.dwp.engineering.recruitment.thirdparty.PaymentService;
import uk.gov.dwp.engineering.recruitment.thirdparty.SeatReservationService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CinemaTicketsServiceImplTest {

    private PaymentService paymentService;
    private SeatReservationService seatReservationService;
    private CinemaTicketsService cinemaTicketsService;

    @BeforeEach
    public void setUp() {
        paymentService = mock(PaymentService.class);
        seatReservationService = mock(SeatReservationService.class);
        cinemaTicketsService = new CinemaTicketsServiceImpl(paymentService, seatReservationService);
    }

    @Test
    public void purchaseTicketForAdult() {
        String response = cinemaTicketsService.purchaseTickets(
                1L,
                new TicketRequest(TicketType.ADULT, 1)
        );
        assertEquals("Ticket Reservation Successful", response);
        verify(paymentService).debitAccount(1L, BigDecimal.valueOf(25));
        verify(seatReservationService).reserveSeats(1L, 1L);
    }

    @Test
    public void purchaseTicketForAdultandChild() {
        String response = cinemaTicketsService.purchaseTickets(
                1L,
                new TicketRequest(TicketType.ADULT, 1),
                new TicketRequest(TicketType.CHILD, 1)
        );
        assertEquals("Ticket Reservation Successful", response);
        verify(paymentService).debitAccount(1L, BigDecimal.valueOf(40));
        verify(seatReservationService).reserveSeats(1L, 2L);
    }

    @Test
    public void purchaseTicketForAdultandChildandInfant() {
        String response = cinemaTicketsService.purchaseTickets(
                1L,
                new TicketRequest(TicketType.ADULT, 2),
                new TicketRequest(TicketType.CHILD, 2),
                new TicketRequest(TicketType.INFANT, 1)
        );

        assertEquals("Ticket Reservation Successful", response);
        verify(paymentService).debitAccount(1L, BigDecimal.valueOf(80));
        verify(seatReservationService).reserveSeats(1L, 4L);
    }

    @Test
    void purchaseMultipleTicket() {
        String response = cinemaTicketsService.purchaseTickets(
                1L,
                new TicketRequest(TicketType.ADULT, 1),
                new TicketRequest(TicketType.ADULT, 1),
                new TicketRequest(TicketType.CHILD, 1),
                new TicketRequest(TicketType.INFANT, 1)
        );

        assertEquals("Ticket Reservation Successful", response);
        verify(paymentService).debitAccount(1L, BigDecimal.valueOf(65));
        verify(seatReservationService).reserveSeats(1L, 3L);
    }

    @Test
    void purchaseTwentyFiveTickets() {
        String response = cinemaTicketsService.purchaseTickets(
                1L,
                new TicketRequest(TicketType.ADULT, 10),
                new TicketRequest(TicketType.CHILD, 10),
                new TicketRequest(TicketType.INFANT, 5)
        );

        assertEquals("Ticket Reservation Successful", response);
        verify(paymentService).debitAccount(1L, BigDecimal.valueOf(400));
        verify(seatReservationService).reserveSeats(1L, 20L);
    }

    //Validate Negative test case
    @Test
    void moreThanTwentyFiveTickets() {
        assertThrows(
                InvalidBookingException.class,
                () -> cinemaTicketsService.purchaseTickets(
                        1L,
                        new TicketRequest(TicketType.ADULT, 10),
                        new TicketRequest(TicketType.CHILD, 10),
                        new TicketRequest(TicketType.INFANT, 6)
                )
        );

        verifyNoInteractions(paymentService);
        verifyNoInteractions(seatReservationService);
    }

    @Test
    void ChildTicketWithoutAdultTicket() {
        assertThrows(
                InvalidBookingException.class,
                () -> cinemaTicketsService.purchaseTickets(
                        1L,
                        new TicketRequest(TicketType.CHILD, 1)
                )
        );
        verifyNoInteractions(paymentService);
        verifyNoInteractions(seatReservationService);
    }

    @Test
    void infantTicketWithoutAdultTicket() {
        assertThrows(
                InvalidBookingException.class,
                () -> cinemaTicketsService.purchaseTickets(
                        1L,
                        new TicketRequest(TicketType.INFANT, 1)
                )
        );

        verifyNoInteractions(paymentService);
        verifyNoInteractions(seatReservationService);
    }

    @Test
    void inValidAccountId() {
        assertThrows(
                InvalidBookingException.class,
                () -> cinemaTicketsService.purchaseTickets(
                        0L,
                        new TicketRequest(TicketType.ADULT, 1)
                )
        );
    }

    @Test
    void invalidTicketRequest() {
        assertThrows(
                InvalidBookingException.class,
                () -> cinemaTicketsService.purchaseTickets(
                        1L,
                        new TicketRequest(null, 1)
                )
        );

        verifyNoInteractions(paymentService);
        verifyNoInteractions(seatReservationService);
    }

}
