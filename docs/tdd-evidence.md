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

# TDD Evidence – Milestone 2

## Milestone 2: DiscountCalculator

### Stub (Rama)
- Commit: `1f18fa8` (feat: add DiscountCalculator stub and CustomerType enum).
- Purpose: Makes the test compile. The method throws `UnsupportedOperationException`.
- Fix commit: `2fc7a62` (test: remove misplaced DiscountCalculatorTest from main folder).
- Note: The test file was first pushed to `src/main` by mistake and then moved to `src/test`.

### Red stage (Hajar)
- Test commits: `5792ad9` and `e99ac37`, both titled "test: add failing tests for discount calculation (Red)".
- Difference between the two commits: [HAJAR RUN: `git show --stat 5792ad9` and `git show --stat e99ac37`. Describe what each one adds or changes.]
- Command: `mvn clean test`.
- Result: 29 tests run, 3 failures, 7 errors. New tests failed with `UnsupportedOperationException` because the implementation was still a stub.

### Green stage 1: Input validation (Rama)
- Commit: `bb16e3d` (feat: add base discount and input validation (Green for null type and negative orders)).
- Rules: A null customer type and a negative order count throw `IllegalArgumentException`.
- Result: `rejectsNullCustomerType` and `rejectsNegativeOrderCount` pass.

### Green stage 2: Discount rules and maximum cap (Rama)
- Commit: `43b1a6d` (feat: cap total discount at 15% (Green for cap test and row 6)).
- Rules implemented:
  - Base discount: 5%.
  - Newsletter subscription bonus: 2%.
  - REGULAR customer bonus: 3%.
  - PREMIUM customer bonus: 5%.
  - Loyalty bonus: 5% for 10 or more previous orders.
  - Maximum total discount: 15%.
- Note: The commit message mentions only the cap, but the diff contains all of the rules above. They were implemented and committed together in one commit, not separately.
- Result: 28 of 29 tests passed before the NEW customer restriction was added.

### Green stage 3: Infeasible combination (Rama)
- Commit: `02e0c27` (feat: reject NEW customers with 10 or more orders (Green for infeasible combination)).
- Rule: NEW customers with 10 or more previous orders throw `IllegalArgumentException`.
- Result: 29 tests run, 0 failures, 0 errors. BUILD SUCCESS.

### Setup for discounted payment (Rama)
- Commit: `a7785c8` (feat: extend BookingRequest with customer details for discount).
- Purpose: Adds `customerType`, `totalOrdersInLastYear`, and `subscribedToNewsletter` to `BookingRequest`.
- The four-argument constructor is kept, so earlier tests still compile.
- Note: This is a structural change, not a behavior change. It came before Hajar's integration Red test so that the test could use the new customer details.

### Red stage: Discounted payment amount (Hajar)
- Test commit: `919e589` (test: add failing integration test for discounted payment).
- Test: `passesDiscountedAmountToPaymentGateway`.
- Input: A REGULAR customer, 2 tickets at 1500 cents each, 2 previous orders, and newsletter subscription enabled. [HAJAR RUN: `git show 919e589 -- src/test/java/edu/course/booking/BookingManagerTest.java`. Confirm the input values.]
- Calculation: 5% base + 3% REGULAR + 2% newsletter = 10%. Subtotal 3000 cents, discounted amount 2700 cents. The loyalty bonus does not apply, since 2 previous orders is below 10.
- Expected payment: `processPayment(2700)`.
- Command: `mvn clean test`.
- Result: 30 tests run, 1 failure. Expected `processPayment(2700)`, but `processPayment(3000)` was called.

### Test update: Milestone 1 payment expectation (Hajar)
- Commit: `cc35e91` (test: update Milestone 1 payment expectation for discount).
- Change: `createValidRequest()` now uses a NEW customer with 0 previous orders and no newsletter. The expected payment in `successfulBooking` and `rejectsBookingWhenPaymentFails` changed from 3000 to 2850 cents.
- Reason: A NEW customer with no newsletter gets the 5% base discount, so 3000 − 150 = 2850 cents. Without this change, the Milestone 1 tests fail with "Customer type is required" once the discount is applied.

### Green stage 4: Discounted payment amount (Rama)
- Commit: `a186964` (feat: pass discounted amount to payment gateway (Green for discount payment test)).
- Implementation: `BookingManager` calculates the subtotal (ticket quantity × price per ticket), gets the discount percentage from `DiscountCalculator`, subtracts the discount, and passes the final amount to `processPayment`.
- Arithmetic: `discountInCents = subtotalInCents × discountPercentage ÷ 100` (integer division), and `finalAmountInCents = subtotalInCents − discountInCents`.
- Test that drove this change: `passesDiscountedAmountToPaymentGateway` (`919e589`).
- Result: 30 tests run, 0 failures, 0 errors. BUILD SUCCESS.
- Note: This commit changed only `BookingManager.java`.

### Formatting commit (Hajar)
- Commit: `c0dbcbc` (titled "feat: apply discounts when processing bookings").
- Note: The title says "feat", but the change is formatting only. It added blank lines, split a long line, and moved a closing parenthesis. The discount logic, checks, and payment call are unchanged.
- Verification: Historical Maven test output from Hajar's run before c0dbcbc was not preserved. The currently available Surefire reports are from a later run and are not used as evidence for this entry.

### Design documentation (Hajar)
- Commit: `3408bb2` (docs: add input space model and pairwise test documentation).
- Files: `docs/input-space-model.md` and `docs/pairwise-test-set.md`, which contain the blocks, the constraints, and the pairwise table.
- Follow-up: `a368dba` (docs: document invalid inputs in pairwise test set) updated `docs/pairwise-test-set.md` to add the invalid-inputs section.
- Note: `3408bb2` also changed `docs/templates/SUBMISSION_CHECKLIST.md`, a submission template. 

### Final verification (Rama)
- Command: `mvn clean test`.
- Date and time: 2026-12-30, 15:50:48 (from the "Finished at" line).
- Result:
  - BookingManagerTest: 16 tests, 0 failures, 0 errors.
  - DiscountCalculatorTest: 10 tests, 0 failures, 0 errors.
  - EvenNumberCheckerTest: 4 tests, 0 failures, 0 errors.
  - Total: 30 tests run, 0 failures, 0 errors, 0 skipped. BUILD SUCCESS.