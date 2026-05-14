# Cinema Tickets Code Test

#Approach

1. Check the account id is valid.
2. Check ticket requests are provided.
3. Check each ticket request has a valid ticket type and ticket count.
4. Group the tickets by type.
5. Count the total number of tickets.
6. Check the total is not more than 25.
7. Check at least one adult ticket is included.
8. Calculate the total cost and number of seats needed.
10. Call the payment service.
11. Call the seat reservation service.
12. Return a success message.

#Test Case Coverd for

1. Purchase for Adult Ticket.
2. Purchase for Adult and Child Ticket.
3. Purchase for Adult, Child and Infant Ticket.
4. Purchase Mulitple Tickets.
5. Edge case, buy 25 Tickets and more than 25 Tickets.
6. Child and Infant without Adult.
7. Invalid Account id and ticket request.

#Assumption
1. For rule validation 25 tickets maximum, i assumed it is on single request
2. Invalid Ticket Purchase Request (Account number is negative or zero, empty or null input for ticketrequest)