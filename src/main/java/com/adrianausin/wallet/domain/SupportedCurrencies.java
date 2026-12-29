package com.adrianausin.wallet.domain;

import java.util.Currency;
import java.util.Set;

public final class SupportedCurrencies {
    private static final Set<String> CODES =
            Set.of("EUR", "USD", "XAF");

    public static void check(Currency currency) {
        if (!CODES.contains(currency.getCurrencyCode())) {
            throw new IllegalArgumentException(
                "Devise refusée : " + currency.getCurrencyCode());
        }
    }
}