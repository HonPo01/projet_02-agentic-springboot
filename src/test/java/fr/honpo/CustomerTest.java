package fr.honpo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CustomerTest {
    private static final UUID ID = UUID.randomUUID();
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    @Test
    void constructorStoresAllValidValues() {
        BigDecimal totalPurchases = new BigDecimal("125.50");
        Customer customer = customer(
                ID,
                "Jane",
                "Doe",
                "jane.doe+orders@example.co.uk",
                Customer.LoyaltyTier.SILVER,
                totalPurchases);

        assertEquals(ID, customer.getId());
        assertEquals("Jane", customer.getFirstName());
        assertEquals("Doe", customer.getLastName());
        assertEquals("jane.doe+orders@example.co.uk", customer.getEmail());
        assertEquals(Customer.LoyaltyTier.SILVER, customer.getLoyaltyTier());
        assertEquals(totalPurchases, customer.getTotalPurchaseAmount());
    }

    @Test
    void constructorRejectsNullRequiredValues() {
        assertThrows(NullPointerException.class, () -> customer(
                null, "Jane", "Doe", "jane@example.com",
                Customer.LoyaltyTier.BRONZE, ZERO));
        assertThrows(NullPointerException.class, () -> customer(
                ID, null, "Doe", "jane@example.com",
                Customer.LoyaltyTier.BRONZE, ZERO));
        assertThrows(NullPointerException.class, () -> customer(
                ID, "Jane", null, "jane@example.com",
                Customer.LoyaltyTier.BRONZE, ZERO));
        assertThrows(NullPointerException.class, () -> customer(
                ID, "Jane", "Doe", null,
                Customer.LoyaltyTier.BRONZE, ZERO));
        assertThrows(NullPointerException.class, () -> customer(
                ID, "Jane", "Doe", "jane@example.com", null, ZERO));
        assertThrows(NullPointerException.class, () -> customer(
                ID, "Jane", "Doe", "jane@example.com",
                Customer.LoyaltyTier.BRONZE, null));
    }

    @Test
    void constructorRejectsBlankNames() {
        for (String name : new String[] {"", " ", "\t", "\u2003"}) {
            assertThrows(IllegalArgumentException.class, () -> customer(
                    ID, name, "Doe", "jane@example.com",
                    Customer.LoyaltyTier.BRONZE, ZERO), "firstName: " + name);
            assertThrows(IllegalArgumentException.class, () -> customer(
                    ID, "Jane", name, "jane@example.com",
                    Customer.LoyaltyTier.BRONZE, ZERO), "lastName: " + name);
        }
    }

    @Test
    void constructorAcceptsSupportedEmailFormatsAndLengthBoundaries() {
        String longestAllowedEmail = "a".repeat(64)
                + "@"
                + "a".repeat(63) + "."
                + "b".repeat(61) + "."
                + "c".repeat(63);
        assertEquals(254, longestAllowedEmail.length());

        for (String email : new String[] {
                "jane@example.com",
                "jane.doe@example.co.uk",
                "jane+orders@example.com",
                "a!#$%&'*+/=?^_`{|}~-@example.com",
                longestAllowedEmail
        }) {
            customer(ID, "Jane", "Doe", email, Customer.LoyaltyTier.BRONZE, ZERO);
        }
    }

    @Test
    void constructorRejectsMalformedOrUnsupportedEmailFormats() {
        String tooLongEmail = "a".repeat(64)
                + "@"
                + "a".repeat(63) + "."
                + "b".repeat(63) + "."
                + "c".repeat(62);
        assertEquals(255, tooLongEmail.length());

        for (String email : new String[] {
                "",
                "plainaddress",
                "@example.com",
                "jane..doe@example.com",
                ".jane@example.com",
                "jane.@example.com",
                "jane@example..com",
                "jane@-example.com",
                "jane@example-.com",
                "jane@example.c",
                "jane@@example.com",
                "jane@example.com ",
                "jane@example.com\n",
                "a".repeat(65) + "@example.com",
                "jane@" + "a".repeat(64) + ".com",
                tooLongEmail
        }) {
            assertThrows(IllegalArgumentException.class, () -> customer(
                    ID, "Jane", "Doe", email, Customer.LoyaltyTier.BRONZE, ZERO), email);
        }
    }

    @Test
    void constructorRejectsNegativeLifetimePurchases() {
        assertThrows(IllegalArgumentException.class, () -> customer(
                ID, "Jane", "Doe", "jane@example.com",
                Customer.LoyaltyTier.BRONZE, new BigDecimal("-0.01")));
    }

    @Test
    void constructorAcceptsZeroAndPreservesAmountScale() {
        BigDecimal zeroWithScale = new BigDecimal("-0.00");
        Customer customer = customer(
                ID, "Jane", "Doe", "jane@example.com",
                Customer.LoyaltyTier.BRONZE, zeroWithScale);

        assertEquals(zeroWithScale, customer.getTotalPurchaseAmount());
    }

    @Test
    void calculateDiscountReturnsExpectedAmountForEachTier() {
        BigDecimal orderAmount = new BigDecimal("10.00");

        assertNumericEquals("0.00", customerWithTier(Customer.LoyaltyTier.BRONZE)
                .calculateDiscount(orderAmount));
        assertNumericEquals("0.5000", customerWithTier(Customer.LoyaltyTier.SILVER)
                .calculateDiscount(orderAmount));
        assertNumericEquals("1.5000", customerWithTier(Customer.LoyaltyTier.GOLD)
                .calculateDiscount(orderAmount));
    }

    @Test
    void calculateDiscountPreservesExactFractionalResultWithoutRounding() {
        BigDecimal discount = customerWithTier(Customer.LoyaltyTier.GOLD)
                .calculateDiscount(new BigDecimal("10.01"));

        assertNumericEquals("1.5015", discount);
    }

    @Test
    void calculateDiscountReturnsZeroForZeroOrderAmount() {
        BigDecimal discount = customerWithTier(Customer.LoyaltyTier.GOLD)
                .calculateDiscount(ZERO);

        assertNumericEquals("0", discount);
    }

    @Test
    void calculateDiscountRejectsNullAndNegativeOrderAmounts() {
        Customer customer = customerWithTier(Customer.LoyaltyTier.GOLD);

        assertThrows(NullPointerException.class, () -> customer.calculateDiscount(null));
        assertThrows(IllegalArgumentException.class,
                () -> customer.calculateDiscount(new BigDecimal("-0.01")));
    }

    private static Customer customerWithTier(Customer.LoyaltyTier tier) {
        return customer(ID, "Jane", "Doe", "jane@example.com", tier, ZERO);
    }

    private static Customer customer(
            UUID id,
            String firstName,
            String lastName,
            String email,
            Customer.LoyaltyTier tier,
            BigDecimal totalPurchaseAmount) {
        return new Customer(id, firstName, lastName, email, tier, totalPurchaseAmount);
    }

    private static void assertNumericEquals(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
