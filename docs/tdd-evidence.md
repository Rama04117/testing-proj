# TDD Evidence

## Test 1: Invalid Booking Request

### RED Phase

**Date:** 2026-11-28

**Test Command:**

```bash

mvn -Dtest=BookingManagerTest#rejectsInvalidBookingRequests test

```

**Result:**

- Tests run: 4
- Failures: 4
- Errors: 0
- Skipped: 0
- Build: FAILURE

**Failure Reason:**

The test expected IllegalArgumentException, but the method threw UnsupportedOperationException because BookingManager.processBooking() was not implemented yet.

**Conclusion:**

The test failed as expected because the required invalid request handling was not implemented.

### GREEN Phase

**Date:** 2026-11-28

**Test Command:**

```bash

mvn -Dtest=BookingManagerTest#rejectsInvalidBookingRequests test
```

**Result:**

- Tests run: 4
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

**Conclusion:**

All four parameterized invalid booking request tests passed after adding request validation at the beginning of BookingManager.processBooking().

## Test 2: Failed Payment

### RED Phase

**Date:** 2026-11-28

**Test Command:**

```
mvn test
```

**Result:**

- Tests run: 11
- Failures: 1
- Errors: 0
- Skipped: 0
- Build: FAILURE

**Failure Reason:**

The test `rejectsBookingWhenPaymentFails` expected an IllegalStateException when payment failed, but no exception was thrown.

**Conclusion:**

The test failed because BookingManager did not handle failed payments before saving the booking.

### GREEN Phase

**Date:** 2026-11-28

**Test Command:**

```
mvn -Dtest=BookingManagerTest#rejectsBookingWhenPaymentFails test
```

**Result:**

- Tests run: 1
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

**Conclusion:**

The test passed after adding a check for a null or blank transaction ID. BookingManager now throws IllegalStateException before saving the booking or sending a confirmation.

## REFACTOR Phase

**Git Commit:** `3ddf6b1`

**Commit Message:** Refactor booking tests and update test documentation

**Date:** 2026-11-28

**Refactoring Description:**

Introduced a helper method `createValidRequest()` in BookingManagerTest to avoid repeating the creation of identical valid BookingRequest objects.

Replaced repeated BookingRequest construction in:

- successfulBooking()
- rejectsBookingWhenEventIsSoldOut()
- rejectsBookingWhenPaymentFails()

**Test Command:**

```bash

mvn clean test

```

**Result:**

- Tests run: 19
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

**Conclusion:**

The refactoring reduced code duplication and improved test maintainability without changing the expected behavior. All 19 tests passed after refactoring.
## Milestone 2: DiscountCalculator

### Stub (Rama)
- Commit: 1f18fa8 (feat: add DiscountCalculator stub and CustomerType enum)
- Purpose: makes the test compile. The method throws UnsupportedOperationException.
- Fix commit: 2fc7a62 (test: remove misplaced DiscountCalculatorTest from main folder). The test file was first pushed to src/main by mistake, then moved to src/test.

### Red stage (Hajar)
- Test commit (input validation and discount rules): 5792ad9 or e99ac37 (both titled "test: add failing tests for discount calculation (Red)"). [Hajar: confirm which commit added DiscountCalculatorTest.java, and explain the second commit.]
- Command: mvn clean test
- Result: 29 tests run, 3 failures, 7 errors. Every new test failed with UnsupportedOperationException from the stub.

### Green stage 1: input validation (Rama)
- Commit: bb16e3d
- Rules: null customer type and negative order count throw IllegalArgumentException.
- Result: rejectsNullCustomerType and rejectsNegativeOrderCount pass.

### Green stage 2: discount rules (Rama)
- Commit: 43b1a6d
- Rules implemented in this commit: base discount 5%, newsletter bonus 2%, customer-type bonus (REGULAR 3%, PREMIUM 5%), loyalty bonus 5% for 10 or more orders, and the 15% cap.
- Note: the commit message describes only the cap. The diff contains all four rules, because they were implemented together and committed once. They were not committed separately.
- Result: 28 of 29 tests pass before the NEW rule.

### Green stage 3: infeasible combination (Rama)
- Commit: 02e0c27
- Rule: NEW customers with 10 or more orders throw IllegalArgumentException.
- Result: 29 tests run, 0 failures, 0 errors. BUILD SUCCESS.

### Setup for discounted payment (Rama)
- Commit: a7785c8 (feat: extend BookingRequest with customer details for discount)
- Purpose: adds customerType, totalOrdersInLastYear, and subscribedToNewsletter, and keeps the four-value constructor so existing tests still compile.
- Note: this is a structure change, not a behavior change, and it came before Hajar's Red so her test could compile against it.

### Red stage: discounted payment amount (Hajar)
- Test commit: 919e589 (test: add failing integration test for discounted payment).
- Test: passesDiscountedAmountToPaymentGateway. A REGULAR customer, 2 tickets at 1500, newsletter subscriber, 2 orders. Expected processPayment(2700).
- Command: mvn clean test
- Result: 30 tests run, 1 failure. Expected processPayment(2700), but processPayment(3000) was called. [Hajar: confirm this matches your run.]

### Test update: Milestone 1 payment expectation (Hajar)
- Commit: cc35e91 (test: update Milestone 1 payment expectation for discount)
- Change: createValidRequest() now uses a NEW customer with 0 orders and no newsletter, and the expected payment changed from 3000 to 2850 in successfulBooking and rejectsBookingWhenPaymentFails.
- Reason: the Milestone 1 tests failed with "Customer type is required" once the discount was applied. A NEW customer with no newsletter gets 5%, so 3000 minus 150 equals 2850. This is the change the spec allows, since the payment amount is affected by the discount.

### Green stage 4: discounted payment amount (Rama)
- Commit: a186964 (feat: pass discounted amount to payment gateway)
- Rule: BookingManager calculates the subtotal (quantity × price), gets the discount percentage from DiscountCalculator using the customer type, order count, and newsletter status, subtracts the discount, and sends the final amount to processPayment.
- Arithmetic: discountInCents = subtotal × discountPercentage ÷ 100 (integer division), finalAmountInCents = subtotal − discountInCents.
- Test that drove this: passesDiscountedAmountToPaymentGateway (919e589).
- Result: 30 tests run, 0 failures, 0 errors. BUILD SUCCESS.
- Note: this commit changed only BookingManager.java.