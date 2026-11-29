# Software Testing Semester Project Report

## Cover Information

- Course:
- Milestone: one 
- Group number: 
- Student names and IDs: 
- Repository URL:
- Final commit hash:

## 1. System and Test Scope

Briefly describe the implemented scope and what is intentionally excluded.

## 2. Milestone 1: Design and Testability

Briefly describe the design and explain how constructor dependency injection supports testing.

## 3. Milestone 1: TDD Evidence

Test-Driven Development (TDD) was demonstrated through two booking behaviors: invalid booking request validation and payment failure handling. In both cases, tests were written before the corresponding implementation, followed by implementation and refactoring.

### Behavior 1: Invalid Booking Request

- **Red commit:** `25bb270`
- **Green commit:** `342f932`
- **Refactor commit:** `3ddf6b1`

**Explanation:**

During the Red stage, tests were added for invalid booking requests, including invalid ticket quantities and prices. The tests failed because the booking validation behavior had not yet been implemented.

During the Green stage, validation was added at the beginning of `processBooking()`, causing invalid requests to be rejected with an `IllegalArgumentException` before interacting with dependencies.

During the Refactor stage, the test code was improved by introducing a reusable `createValidRequest()` helper method and organizing the parameterized validation tests.

### Behavior 2: Failed Payment

- **Red commit:** `25bb270`
- **Green commit:** `011f79f`
- **Refactor commit:** `3ddf6b1`

**Explanation:**

During the Red stage, a test was added to verify that a failed payment prevents a booking from being saved or a confirmation notification from being sent. The test initially failed because the payment failure was not handled.

During the Green stage, `BookingManager` was updated to check whether the payment gateway returned a null or blank transaction ID. If payment fails, an `IllegalStateException` is thrown before saving the booking or sending a notification.

During the Refactor stage, the test code was improved by reusing the `createValidRequest()` helper method and cleaning up the test structure.

**Final Verification:** The project was verified using `mvn clean test`. All 19 tests passed with zero failures, zero errors, and zero skipped tests.

## 4. Limitation of Mocking

Provide one concise, technically accurate limitation or risk.

## 5. Milestone 2: Input Space Model

Identify the characteristics, blocks, and boundaries. Show that the blocks are disjoint and complete.

## 6. Constraints and Infeasible Combinations

Document the required constraints and explain how invalid inputs are handled.

## 7. Pair-Wise Test Set

Present the final feasible rows and briefly justify pair coverage and removed redundancy.

## 8. Limitation of Pair-Wise Testing

Provide one concise, technically accurate limitation.

## 9. Team Contribution Matrix

Insert or copy the completed contribution matrix.

## Appendix A: AI Use Log

Include this appendix only when material AI use is declared. Use the provided AI log template.
