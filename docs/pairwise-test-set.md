# Pairwise Test Set – DiscountCalculator

## 1. Objective

The purpose of pairwise testing is to cover every feasible pair of values across the three input characteristics using a small and efficient set of test cases.

The characteristics are:

- Customer Type: NEW, REGULAR, PREMIUM.
- Total Orders: 0–9, 10 or more.
- Newsletter Subscription: false, true.

### Blocks




Each characteristic is split into disjoint and complete blocks:

- **Customer Type:** NEW, REGULAR, PREMIUM (valid); null (invalid).
- **Total Orders:** less than 0 (invalid); 0–9 (valid); 10 or more (valid).
- **Newsletter Subscription:** false, true (both valid).

The blocks do not overlap, and together they cover every possible input.

## 2. Pairwise Test Cases

| Test Case | Customer Type | Total Orders | Newsletter |
| --------- | ------------- | ------------ | ---------- |
| PW1       | NEW           | 0–9          | false      |
| PW2       | NEW           | 0–9          | true       |
| PW3       | REGULAR       | 10 or more   | false      |
| PW4       | REGULAR       | 0–9          | true       |
| PW5       | PREMIUM       | 0–9          | false      |
| PW6       | PREMIUM       | 10 or more   | true       |

## 3. Invalid Inputs

The invalid blocks (null customer type and total orders less than 0) are not included in the pairwise test table because they do not represent valid input combinations. They are tested separately using focused tests:

- `rejectsNullCustomerType`
- `rejectsNegativeOrderCount`

The infeasible combination (NEW customer with 10 or more previous orders) is also excluded from the pairwise table and tested separately:

- `rejectsNewCustomerWithTenOrMoreOrders`

These tests verify that invalid inputs and infeasible combinations are rejected with `IllegalArgumentException` rather than being treated as valid discount scenarios.

## 4. Coverage Justification

The six test cases cover all feasible pairs:

**Customer Type × Total Orders**

- NEW with 0–9.
- REGULAR with 0–9 and 10 or more.
- PREMIUM with 0–9 and 10 or more.

**Customer Type × Newsletter**

- Every customer type is tested with both newsletter values.

**Total Orders × Newsletter**

- 0–9 with false and true.
- 10 or more with false and true.

Therefore, all feasible pairs across the three characteristics are covered.

## 5. Excluded Combinations

The combination of NEW customers with 10 or more orders is excluded from the pairwise test set because it violates the system constraint. It is tested separately as an infeasible combination.

## 6. Pairwise Testing Limitations

Pairwise testing covers interactions between every two characteristics, but it does not guarantee that all three-way interactions or every possible input combination are tested.

It may also miss defects that occur only when three specific input values appear together. Therefore, focused tests are added for invalid inputs, infeasible combinations, and the maximum discount cap.