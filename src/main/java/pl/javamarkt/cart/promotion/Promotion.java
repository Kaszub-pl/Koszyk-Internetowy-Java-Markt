package pl.javamarkt.cart.promotion;

import pl.javamarkt.cart.model.Product;

import java.util.List;

@FunctionalInterface
public interface Promotion {

    List<Product> apply(List<Product> products);

    /** Czytelna nazwa promocji (domyślnie nazwa klasy). */
    default String name() {
        return getClass().getSimpleName();
    }
}
