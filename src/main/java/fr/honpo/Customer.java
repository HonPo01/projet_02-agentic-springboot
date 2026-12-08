package fr.honpo;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public final class Customer {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "(?=.{1,254}$)(?=.{1,64}@)[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+"
                    + "(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@"
                    + "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+"
                    + "[A-Za-z]{2,63}");

    private final UUID id;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final LoyaltyTier loyaltyTier;
    private final BigDecimal totalPurchaseAmount;

    public Customer(
            UUID id,
            String firstName,
            String lastName,
            String email,
            LoyaltyTier loyaltyTier,
            BigDecimal totalPurchaseAmount) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.firstName = requireNonBlank(firstName, "firstName");
        this.lastName = requireNonBlank(lastName, "lastName");
        this.email = requireValidEmail(email);
        this.loyaltyTier = Objects.requireNonNull(loyaltyTier, "loyaltyTier must not be null");
        this.totalPurchaseAmount = requireNonNegative(
                totalPurchaseAmount, "totalPurchaseAmount");
    }

    public BigDecimal calculateDiscount(BigDecimal orderAmount) {
        requireNonNegative(orderAmount, "orderAmount");
        return orderAmount.multiply(loyaltyTier.discountRate());
    }

    public UUID getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public LoyaltyTier getLoyaltyTier() {
        return loyaltyTier;
    }

    public BigDecimal getTotalPurchaseAmount() {
        return totalPurchaseAmount;
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static String requireValidEmail(String email) {
        Objects.requireNonNull(email, "email must not be null");
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("email must be a valid email address");
        }
        return email;
    }

    private static BigDecimal requireNonNegative(BigDecimal amount, String fieldName) {
        Objects.requireNonNull(amount, fieldName + " must not be null");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
        return amount;
    }

    public enum LoyaltyTier {
        BRONZE("0"),
        SILVER("0.05"),
        GOLD("0.15");

        private final BigDecimal discountRate;

        LoyaltyTier(String discountRate) {
            this.discountRate = new BigDecimal(discountRate);
        }

        private BigDecimal discountRate() {
            return discountRate;
        }
    }
}
