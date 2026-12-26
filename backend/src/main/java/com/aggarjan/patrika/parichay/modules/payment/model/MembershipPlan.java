package com.aggarjan.patrika.parichay.modules.payment.model;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

/** The plans on sale. Keep prices in step with the memberships page. */
public enum MembershipPlan {
    MONTHLY(300, 30),
    YEARLY(1200, 365);

    private final BigDecimal price;
    private final int days;

    MembershipPlan(int price, int days) {
        this.price = BigDecimal.valueOf(price);
        this.days = days;
    }

    public int days() {
        return days;
    }

    public static Optional<MembershipPlan> forAmount(BigDecimal amount) {
        return Arrays.stream(values()).filter(plan -> plan.price.compareTo(amount) == 0).findFirst();
    }
}
