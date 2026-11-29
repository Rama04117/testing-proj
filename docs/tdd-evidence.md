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