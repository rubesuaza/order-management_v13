package com.example.Order_manager.domain.model;

import com.example.Order_manager.domain.exception.InvalidItemException;
import com.example.Order_manager.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderItemTest {

    @Test
    void createValidOrderItemComputesSubtotal() {
        UUID productId = UUID.randomUUID();
        Money unitPrice = Money.of(new BigDecimal("5.00"));

        OrderItem item = OrderItem.of(productId, 2, unitPrice);

        assertThat(item.getProductId()).isEqualTo(productId);
        assertThat(item.getQuantity()).isEqualTo(2);
        assertThat(item.getUnitPrice()).isEqualTo(unitPrice);
        assertThat(item.getSubTotal().getAmount()).isEqualByComparingTo(new BigDecimal("10.00"));
    }

    @Test
    void quantityMustBeGreaterThanZero() {
        UUID productId = UUID.randomUUID();
        Money unitPrice = Money.of(new BigDecimal("5.00"));

        assertThatThrownBy(() -> OrderItem.of(productId, 0, unitPrice))
                .isInstanceOf(InvalidItemException.class);
    }

    @Test
    void unitPriceCannotBeNegative() {
        UUID productId = UUID.randomUUID();
        Money negativePrice = Money.of(new BigDecimal("-1.00"));

        assertThatThrownBy(() -> OrderItem.of(productId, 1, negativePrice))
                .isInstanceOf(InvalidItemException.class);
    }
}

