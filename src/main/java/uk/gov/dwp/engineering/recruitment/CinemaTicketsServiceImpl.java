package uk.gov.dwp.engineering.recruitment;

import org.springframework.stereotype.Service;
import uk.gov.dwp.engineering.recruitment.domain.TicketRequest;
import uk.gov.dwp.engineering.recruitment.domain.TicketType;
import uk.gov.dwp.engineering.recruitment.exception.InvalidBookingException;
import uk.gov.dwp.engineering.recruitment.thirdparty.PaymentService;
import uk.gov.dwp.engineering.recruitment.thirdparty.SeatReservationService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CinemaTicketsServiceImpl implements CinemaTicketsService {

  private final PaymentService paymentService;

  private final SeatReservationService seatReservationService;

  private static final int ADULT_TICKET_COST = 25;
  private static final int CHILD_TICKET_COST = 15;

  public CinemaTicketsServiceImpl(PaymentService paymentService,
                                  SeatReservationService seatReservationService) {
    this.paymentService = paymentService;
    this.seatReservationService = seatReservationService;
  }

  @Override
  public String purchaseTickets(final Long accountId, final TicketRequest... ticketRequests)
          throws InvalidBookingException {

    //Checking if accountId is valid
    if(accountId == null || accountId <= 0) {
      throw new InvalidBookingException("Invalid Ticket Purchase Request, Invalid Account");
    }
    //Check ticketrequest is not empty
    validateTicketRequest(ticketRequests);

    Map<TicketType, Integer> groupedTicketRequest = groupByTicketRequestType(ticketRequests);
    int totalTicketsRequested = totalTicketRequested(groupedTicketRequest);

    //Checking maximum ticket requested rule
    if(totalTicketsRequested > 25) {
      throw new InvalidBookingException("Maximum 25 tickets allowed");
    }
    //checking minimum one adult ticket rule
    if(!groupedTicketRequest.containsKey(TicketType.ADULT) || groupedTicketRequest.get(TicketType.ADULT) <= 0) {
      throw new InvalidBookingException("At least one adult needed");
    }

    int arr[] = findCostAndTicketsNeeded(groupedTicketRequest);

    //Calling external service for payment and seat confirmation
    paymentService.debitAccount(accountId, BigDecimal.valueOf(arr[0]));
    seatReservationService.reserveSeats(accountId, (long) arr[1]);
    //if anyone of above failed, we need to revert the transactions, for example payment failed we should not reserve seat
    //like wise if reserve seat failed, we need to issue refund

    System.out.println("cost: " + arr[0] + ":" +arr[1]);
    return "Ticket Reservation Successful";
  }

  /**
   * This Method will help us validated input ticket request input is valid,
   * we can avoid this when implementing controller with annotation based validation on DTO
   * @param ticketRequests
   */
  private void validateTicketRequest(final TicketRequest... ticketRequests) {
    if(ticketRequests == null || ticketRequests.length ==0 ) {
      throw new InvalidBookingException("Invalid Ticket Purchase Request");
    }
    for(TicketRequest ticketRequest: ticketRequests) {
      if(ticketRequest == null || ticketRequest.type() == null
              || ticketRequest.ticketCount() <= 0) {
        throw new InvalidBookingException("Invalid Ticket Purchase Request");
      }
    }
  }

  /**
   * This Method will group by total count of tickets by Ticket type (Adult, Infant, Child)
   * @param ticketRequests
   * @return
   */
  private Map<TicketType, Integer> groupByTicketRequestType(final TicketRequest... ticketRequests) {
    return Arrays.stream(ticketRequests)
            .collect(Collectors.groupingBy(TicketRequest::type, Collectors.summingInt(TicketRequest::ticketCount)));
  }

  /**
   * This method will find total tickets requested
   * @param groupedTicketRequest
   * @return
   */
  private int totalTicketRequested(Map<TicketType, Integer> groupedTicketRequest) {
    return groupedTicketRequest.values().stream().mapToInt(Integer::intValue).sum();
  }

  /**
   * This Method will total number of tickets and its associated cost
   * @param groupedTicketRequest
   * @return
   */
  private int[] findCostAndTicketsNeeded(Map<TicketType, Integer> groupedTicketRequest) {
    int adult = groupedTicketRequest.getOrDefault(TicketType.ADULT, 0);
    int child = groupedTicketRequest.getOrDefault(TicketType.CHILD, 0);

    int totalSeatsToReserve = adult + child ;
    int costOfTicket = adult * ADULT_TICKET_COST + child * CHILD_TICKET_COST;
    return new int[]{costOfTicket, totalSeatsToReserve};
  }
}
