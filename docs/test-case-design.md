| Test Case          | isSoldOut | processPayment | saveBooking | sendConfirmation | Expected Result                            |
| ------------------ | --------- | -------------- | ----------- | ---------------- | ------------------------------------------ |
| Successful Booking | 1         | 1              | 1           | 1                | Booking successful                         |
| Invalid Request    | 0         | 0              | 0           | 0                | Request rejected                           |
| Sold Out           | 1         | 0              | 0           | 0                | Booking rejected because event is sold out |
| Failed Payment     | 1         | 1              | 0           | 0                | Booking rejected because payment failed    |

## Test Case Inputs and Expected Results

### TC-01: Successful Booking

- customerId: C001
- eventId: E001
- ticketQuantity: 2
- pricePerTicketInCents: 1500
- Expected Payment Amount: 3000 cents.
- Expected Result: Booking successful.
- Expected Transaction ID: A valid transaction ID.

### TC-02: Invalid Request

The test uses the following invalid input combinations:

| customerId | eventId | ticketQuantity | pricePerTicketInCents | Reason |
|---|---|---:|---:|---|
| C001 | E001 | 0 | 1500 | Quantity below minimum |
| C001 | E001 | 6 | 1500 | Quantity above maximum |
| C001 | E001 | 2 | 0 | Price is zero |
| C001 | E001 | 2 | -100 | Negative price |



| customerId | eventId | ticketQuantity | pricePerTicketInCents | Reason                           |
| ---------- | ------- | -------------- | --------------------- | -------------------------------- |
| C001       | E001    | 0              | 1500                  | Quantity below minimum           |
| C001       | E001    | 6              | 1500                  | Quantity above maximum           |
| C001       | E001    | 2              | 0                     | Price is zero                    |
| C001       | E001    | 2              | -100                  | Negative price                   |
| null       | E001    | 2              | 1500                  | Customer ID is null              |
| ""         | E001    | 2              | 1500                  | Customer ID is empty             |
| " "        | E001    | 2              | 1500                  | Customer ID contains only spaces |
| C001       | null    | 2              | 1500                  | Event ID is null                 |
| C001       | ""      | 2              | 1500                  | Event ID is empty                |
| C001       | " "     | 2              | 1500                  | Event ID contains only spaces    |

- Expected Result: Request rejected.
- Expected Exception: IllegalArgumentException.
- Expected External Calls: No dependency methods should be called.

### TC-03: Sold Out

- customerId: C001
- eventId: E001
- ticketQuantity: 2
- pricePerTicketInCents: 1500
- Event Status: Sold Out
- Expected Result: Booking rejected because the event is sold out.
- Expected Exception: IllegalStateException.
- Expected External Calls:
  - isSoldOut(): 1
  - processPayment(): 0
  - saveBooking(): 0
  - sendConfirmation(): 0

### TC-04: Failed Payment

- customerId: C001
- eventId: E001
- ticketQuantity: 2
- pricePerTicketInCents: 1500
- Event Status: Not Sold Out
- Payment Status: Failed
- Expected Result: Booking rejected because payment failed.
- Expected Exception: IllegalStateException.
- Expected External Calls:
  - isSoldOut(): 1
  - processPayment(): 1
  - saveBooking(): 0
  - sendConfirmation(): 0