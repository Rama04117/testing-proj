 Input Space Model – DiscountCalculator

## 1. Overview

The Input Space Model identifies the input characteristics that affect the discount calculation in the Ticket Booking System. Each characteristic is divided into disjoint and complete blocks to support systematic test design.

## 2. Input Characteristics and Blocks

### Characteristic 1: Customer Type

**Description:** The customer's classification.

| Block | Input Values                  | Classification |
| ----- | ----------------------------- | -------------- |
| CT1   | NEW                           | Valid          |
| CT2   | REGULAR                       | Valid          |
| CT3   | PREMIUM                       | Valid          |
| CT4   | null or any unsupported value | Invalid        |

The valid blocks are mutually exclusive and collectively cover all supported customer types.

### Characteristic 2: Total Orders in Last Year

**Description:** The number of orders placed by the customer during the last year.

| Block | Input Values | Classification |
| ----- | ------------ | -------------- |
| O1    | Less than 0  | Invalid        |
| O2    | 0–9          | Valid          |
| O3    | 10 or more   | Valid          |

These three blocks are disjoint and complete for integer order counts.

### Characteristic 3: Newsletter Subscription

**Description:** Whether the customer is subscribed to the newsletter.

| Block | Input Values | Classification |
| ----- | ------------ | -------------- |
| N1    | false        | Valid          |
| N2    | true         | Valid          |

The two blocks are disjoint and complete for Boolean values.

## 3. Constraints and Infeasible Combinations

The following constraint applies to the input characteristics:

- A customer classified as NEW cannot have 10 or more orders in the last year.

Therefore, the combination CT1 (NEW) with O3 (10 or more orders) is infeasible and must be rejected with an `IllegalArgumentException`.

Other invalid inputs include:

- A null customer type.
- An unsupported customer type.
- A negative order count.

These invalid inputs are tested separately from the valid pairwise combinations.

## 4. Valid Input Space

The valid input space consists of combinations of:

- Customer type: NEW, REGULAR, PREMIUM.
- Order count: 0–9 or 10 or more, subject to the feasibility constraint.
- Newsletter subscription: false or true.

The feasible combinations will be used to construct the pairwise test set in the next design stage.