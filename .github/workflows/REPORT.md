# Order App Testing & CI Report

Student ID: 202310825

## 1. Defects Found and Fixed in OrderService
By reviewing the business rules in OrderService.java and running the unit test suite, two defects were identified and fixed:
1. Zero Quantity Validation Defect:
   - Original Code: if (quantity < 0) allowed orders with quantity = 0, violating the rule that *quantity must be greater than zero*.
   - Fix: Updated the condition to if (quantity <= 0) so zero and negative quantities throw an IllegalArgumentException.
2. Discount Threshold Defect:
   - Original Code: if (subtotal >= 100) applied the 10% discount when subtotal was equal to 100, violating the rule that *a 10% discount applies when the subtotal is greater than 100*.
   - Fix: Updated the condition to if (subtotal > 100) so an exact subtotal of 100.0 receives no discount, while subtotals above 100.0 receive the 10% discount.

## 2. How the Unit Tests Isolate OrderService from PaymentGateway
In OrderServiceTest.java, Mockito is used with @ExtendWith(MockitoExtension.class):
- @Mock private PaymentGateway gateway; creates a mock instance of PaymentGateway instead of using SimulatedPaymentGateway.
- @InjectMocks private OrderService service; injects that mock into OrderService.
- Stubbing with when(gateway.charge(...)).thenReturn(true/false) controls payment outcomes deterministically.
- verify(gateway) ensures the payment gateway is called with the expected arguments on valid checkouts, while verifyNoInteractions(gateway) confirms no payment attempt is made when input validation fails.

## 3. Why API Tests Were Written Before UI Tests
API tests directly validate the backend contract (POST /api/orders and GET /api/orders/{id}), HTTP status codes (201, 200, 400, 404), and JSON response payloads quickly without browser overhead. Ensuring the API layer is reliable first makes UI testing faster and cleaner, as UI failures can then be isolated to frontend rendering or user interaction issues rather than backend bugs.

## 4. What Happened During the Intentional Broken Pipeline Run
To verify the CI pipeline catches regressions, an intentional breaking change was introduced in OrderController (changing the /api/orders endpoint mapping). When pushed to main:
- unit-tests passed because OrderService logic remained intact.
- api-tests failed as Playwright received 404 Not Found instead of 201 Created.
- Because ui-tests depends on api-tests (needs: api-tests), GitHub Actions automatically skipped ui-tests and marked the workflow run as failed (Red run). Reverting the breaking change restored a fully passing (Green) run.

## 5. One Improvement That Would Make the Pipeline Stronger
Adding a code coverage check (such as JaCoCo in Maven) with a minimum coverage threshold during unit-tests, or caching Playwright browser binaries across runs, would further strengthen quality enforcement and speed up CI execution.