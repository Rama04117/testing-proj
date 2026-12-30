# Software Testing Semester Project Report

## Cover Information

- **Course:** Software Testing (2010031410)
- **Milestone:** Final Cumulative Report – Milestones 1 and 2
- **Group Number:** 
- **Student Names and IDs:**
  - Rama Muath Hamad Rema – 2335629
  - Hajar Yousef Abed Al-Wahab Abu Hamdeh – 2240401
- **Repository URL:** [https://github.com/Rama04117/testing-proj](https://github.com/Rama04117/testing-proj)
- **Final Commit Hash:** `a368dba`

---

## 1. System and Test Scope

The project implements a Ticket Booking System using Java 17, Maven, JUnit 5, and Mockito. The system processes booking requests, validates their data, checks event availability, handles payment outcomes, records successful bookings, and sends confirmation notifications.

Milestone 1 focused on implementing and testing the booking workflow. The system uses dependency injection to provide payment, notification, and event repository dependencies to the `BookingManager`. Unit tests use Mockito test doubles to verify the expected behavior and interactions.

Milestone 2 extended the system by introducing a `DiscountCalculator`. The calculator determines a customer's discount based on customer type, the number of orders placed during the previous year, and newsletter subscription status. `BookingManager` applies the calculated discount before passing the final amount to the payment gateway.

The project focuses on unit testing, test-driven development, input space partitioning, pair-wise testing, parameterized testing, and interaction verification.

The scope intentionally excludes a graphical user interface, database implementation, REST API, deployment, and real external payment or notification services. These components are not required by the project specification.

## 2. Milestone 1: Design and Testability

The main component is `BookingManager`, which coordinates the booking process. It receives a `BookingRequest` and uses three dependencies:

- `IPaymentGateway`: processes payments and returns a transaction identifier.
- `INotificationService`: sends booking confirmation notifications.
- `IEventRepository`: checks event availability and records successful bookings.

The dependencies are provided through constructor dependency injection rather than being created directly inside `BookingManager`.

This design improves testability because each dependency can be replaced with a Mockito mock during unit testing. Tests can control dependency responses, simulate conditions such as sold-out events or failed payments, and verify whether specific methods were called.

It also allows the booking logic to be tested independently of real payment, notification, or storage implementations.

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

The Milestone 1 verification recorded 19 passing tests, with zero failures, zero errors, and zero skipped tests.

## 4. Limitation of Mocking

One limitation of mocking is that unit tests verify interactions with simulated dependencies rather than their real implementations. Therefore, a test may pass even if an actual payment gateway or repository has an integration problem that the mock cannot reproduce.

For this reason, mocked unit tests provide confidence in the booking logic and expected interactions, but they do not prove that real external services would work correctly.

## 5. Milestone 2: Input Space Model

Milestone 2 introduced three input characteristics for `DiscountCalculator`.

### 5.1 Characteristics and Blocks

| Characteristic          | Block   | Description         |
| ----------------------- | ------- | ------------------- |
| Customer type           | NEW     | New customer        |
| Customer type           | REGULAR | Regular customer    |
| Customer type           | PREMIUM | Premium customer    |
| Order count             | Invalid | Fewer than 0 orders |
| Order count             | Low     | 0–9 orders          |
| Order count             | High    | 10 or more orders   |
| Newsletter subscription | No      | Not subscribed      |
| Newsletter subscription | Yes     | Subscribed          |

The valid customer-type blocks are mutually exclusive and cover all supported customer types. The order-count blocks are disjoint and cover the integer input domain when the invalid block is included. The newsletter blocks cover both possible Boolean values.

Therefore, each valid input belongs to exactly one block for each characteristic.

### 5.2 Discount Rules

The calculator applies the following rules:

- Every valid customer receives a base discount of 5%.
- Newsletter subscribers receive an additional 2%.
- Customer-type bonuses are:
  - NEW: 0%
  - REGULAR: 3%
  - PREMIUM: 5%
- Customers with 10 or more orders receive an additional 5% loyalty discount.
- The final discount cannot exceed 15%.

The calculator returns the final discount as an integer percentage.

## 6. Constraints and Infeasible Combinations

The input model includes the following constraints:

1. A null customer type is invalid and must cause an `IllegalArgumentException`.
2. A negative order count is invalid and must cause an `IllegalArgumentException`.
3. A NEW customer with 10 or more previous orders is an infeasible combination and must cause an `IllegalArgumentException`.
4. The final discount must not exceed 15%.

The combination of `NEW` customer type and 10 or more orders is excluded from the valid pair-wise test set because it represents an impossible business condition according to the project requirements.

Invalid inputs and the infeasible combination are tested separately rather than being included as valid pair-wise rows.

## 7. Pair-Wise Test Set

The pair-wise test set was designed to cover every feasible pair of valid blocks across the three input characteristics while avoiding the infeasible NEW customer and 10-or-more-orders combination.

### 7.1 Final Pair-Wise Rows

| Test Case | Customer Type | Order Count | Newsletter |
| --------- | ------------- | ----------- | ---------- |
| PW1       | NEW           | 0–9         | No         |
| PW2       | NEW           | 0–9         | Yes        |
| PW3       | REGULAR       | 10+         | No         |
| PW4       | REGULAR       | 0–9         | Yes        |
| PW5       | PREMIUM       | 0–9         | No         |
| PW6       | PREMIUM       | 10+         | Yes        |

### 7.2 Coverage Justification

The six selected rows cover all feasible pairs between:

- Customer type and order-count range.
- Customer type and newsletter subscription.
- Order-count range and newsletter subscription.

The infeasible combination of NEW customers with 10 or more orders is excluded. The selected rows provide pair-wise coverage without requiring the full exhaustive Cartesian product of all input combinations.

The feasible rows are automated using a JUnit 5 parameterized test. Additional focused tests cover invalid inputs, the infeasible combination, and the maximum discount rule.

### 7.3 Booking Integration Test

A focused `BookingManager` test verifies that the calculated discounted amount is passed to `IPaymentGateway`.

For example, the test uses a REGULAR customer with no previous orders who is subscribed to the newsletter:

- Ticket quantity: 2
- Price per ticket: 1500 cents
- Subtotal: 3000 cents
- Base discount: 5%
- REGULAR customer bonus: 3%
- Newsletter bonus: 2%
- Total discount: 10%
- Final payment amount: 2700 cents

The test verifies that `processPayment(2700)` is invoked, rather than the original subtotal of 3000 cents.

### 7.4 Final Test Verification

The final recorded test results include:

| Test Class             | Tests  |
| ---------------------- | ------ |
| BookingManagerTest     | 16     |
| DiscountCalculatorTest | 10     |
| EvenNumberCheckerTest  | 4      |
| **Total**              | **30** |

The recorded successful verification reported zero failures, zero errors, and zero skipped tests.

The project uses `mvn clean test` to execute the test suite.

## 8. Limitation of Pair-Wise Testing

Pair-wise testing guarantees coverage of all selected pairs of input values, but it does not guarantee that every possible three-way or higher-order interaction will be tested.

A defect that occurs only when three specific input conditions appear together may therefore remain undetected. Focused tests for important constraints and business rules help reduce this risk.

## 9. Team Contribution Matrix

| Team Member                               | Main Responsibilities and Contributions                                                                                                                                                                              |
| ----------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Rama Muath Hamad Rema**                 | Implemented core booking functionality and supporting classes, worked on booking validation and payment handling, and contributed to the DiscountCalculator and booking discount integration.                        |
| **Hajar Yousef Abed Al-Wahab Abu Hamdeh** | Contributed to booking test design and implementation, TDD evidence and documentation, Milestone 2 discount-payment test work, input space modeling, pair-wise test documentation, and project report documentation. |

The contribution matrix summarizes the team's main areas of work. The repository history provides the detailed commit-level record of contributions.

## Appendix A: AI Use Log

Material AI assistance was used during the project and is declared in the project's AI Use Log.

The log documents the AI tool used, the purpose of the assistance, affected files or sections, and how the output was reviewed and verified.

The completed `docs/templates/AI_USE_LOG.md` should be included as this appendix.
