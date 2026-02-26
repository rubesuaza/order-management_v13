package com.example.Order_manager.domain.valueobject;

import com.example.Order_manager.domain.exception.CurrencyMismatchException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void defaultCurrencyIsUsdWhenNotProvided() {
        Money money = Money.of(new BigDecimal("10.00"));

        assertThat(money.getCurrency()).isEqualTo("USD");
    }

    @Test
    void addWithSameCurrencySumsAmounts() {
        Money first = Money.of(new BigDecimal("10.00"), "USD");
        Money second = Money.of(new BigDecimal("5.50"), "USD");

        Money result = first.add(second);

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("15.50"));
        assertThat(result.getCurrency()).isEqualTo("USD");
    }

    @Test
    void addWithDifferentCurrencyThrowsCurrencyMismatchException() {
        Money usd = Money.of(new BigDecimal("10.00"), "USD");
        Money eur = Money.of(new BigDecimal("5.00"), "EUR");

        assertThatThrownBy(() -> usd.add(eur))
                .isInstanceOf(CurrencyMismatchException.class);
    }

    @Test
    void subtractWithSameCurrencySubtractsAmounts() {
        Money first = Money.of(new BigDecimal("10.00"), "USD");
        Money second = Money.of(new BigDecimal("4.00"), "USD");

        Money result = first.subtract(second);

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("6.00"));
        assertThat(result.getCurrency()).isEqualTo("USD");
    }

    @Test
    void subtractWithDifferentCurrencyThrowsCurrencyMismatchException() {
        Money usd = Money.of(new BigDecimal("10.00"), "USD");
        Money eur = Money.of(new BigDecimal("5.00"), "EUR");

        assertThatThrownBy(() -> usd.subtract(eur))
                .isInstanceOf(CurrencyMismatchException.class);
    }

    @Test
    void operationsDoNotMutateOriginalInstances() {
        Money original = Money.of(new BigDecimal("10.00"), "USD");
        Money added = original.add(Money.of(new BigDecimal("5.00"), "USD"));

        assertThat(original.getAmount()).isEqualByComparingTo(new BigDecimal("10.00"));
        assertThat(added.getAmount()).isEqualByComparingTo(new BigDecimal("15.00"));
    }

    @Test
    void multiplyByScalarKeepsCurrencyAndMultipliesAmount() {
        Money original = Money.of(new BigDecimal("10.00"), "USD");

        Money multiplied = original.multiply(2);

        assertThat(multiplied.getAmount()).isEqualByComparingTo(new BigDecimal("20.00"));
        assertThat(multiplied.getCurrency()).isEqualTo("USD");
    }
}

