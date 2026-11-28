package pl.javamarkt.cart.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Objects;
import java.util.function.ToDoubleFunction;

public final class Money {

    private Money() {
    }

    public static double round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static double percentOff(double price, double percent) {
        // min(): zaokrąglenie nigdy nie może podnieść ceny ponad wartość wyjściową
        return Math.min(price, round(price * (100.0 - percent) / 100.0));
    }

    public static double sum(Collection<Product> products, ToDoubleFunction<Product> amount) {
        Objects.requireNonNull(products, "products");
        double total = 0.0;
        for (Product product : products) {
            if (product != null) {
                total += amount.applyAsDouble(product);
            }
        }
        return round(total);
    }
}
