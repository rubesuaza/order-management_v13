package com.example.Order_manager.domain.model;

import com.example.Order_manager.domain.exception.InvalidOrderStateException;
import com.example.Order_manager.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private OrderItem createItem(String amount) {
        return OrderItem.of(UUID.randomUUID(), 1, Money.of(new BigDecimal(amount)));
    }

    @Test
    void createOrderWithValidItemsCalculatesTotalAndSetsPendingStatus() {
        UUID customerId = UUID.randomUUID();
        OrderItem item1 = createItem("5.00");
        OrderItem item2 = createItem("7.50");

        Order order = Order.create(customerId, List.of(item1, item2));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getItems()).hasSize(2);
        assertThat(order.getTotalAmount().getAmount()).isEqualByComparingTo(new BigDecimal("12.50"));
    }

    @Test
    void cannotCreateOrderWithEmptyItems() {
        UUID customerId = UUID.randomUUID();

        assertThatThrownBy(() -> Order.create(customerId, List.of()))
                .isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void cannotMarkPaidIfTotalLessThanMinimum() {
        UUID customerId = UUID.randomUUID();
        OrderItem item = OrderItem.of(UUID.randomUUID(), 1, Money.of(new BigDecimal("5.00")));

        Order order = Order.create(customerId, List.of(item));

        assertThatThrownBy(order::markPaid)
                .isInstanceOf(InvalidOrderStateException.class);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void markPaidFromPendingWithSufficientTotalChangesStatusToPaid() {
        UUID customerId = UUID.randomUUID();
        OrderItem item = OrderItem.of(UUID.randomUUID(), 2, Money.of(new BigDecimal("5.00"))); // total 10.00

        Order order = Order.create(customerId, List.of(item));

        order.markPaid();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void cancelFromPendingOrPaidSetsStatusCancelled() {
        UUID customerId = UUID.randomUUID();
        OrderItem item = OrderItem.of(UUID.randomUUID(), 2, Money.of(new BigDecimal("5.00")));
        Order order = Order.create(customerId, List.of(item));

        order.cancel();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);

        // new order to test from PAID
        order = Order.create(customerId, List.of(item));
        order.markPaid();
        order.cancel();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cannotCancelShippedOrder() {
        UUID customerId = UUID.randomUUID();
        OrderItem item = OrderItem.of(UUID.randomUUID(), 2, Money.of(new BigDecimal("5.00")));
        Order order = Order.create(customerId, List.of(item));

        order.markPaid();
        order.ship();

        assertThatThrownBy(order::cancel)
                .isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void canShipOnlyPaidOrders() {
        UUID customerId = UUID.randomUUID();
        OrderItem item = OrderItem.of(UUID.randomUUID(), 2, Money.of(new BigDecimal("5.00")));
        Order order = Order.create(customerId, List.of(item));

        assertThatThrownBy(order::ship)
                .isInstanceOf(InvalidOrderStateException.class);

        order.markPaid();
        order.ship();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.SHIPPED);
    }
}

