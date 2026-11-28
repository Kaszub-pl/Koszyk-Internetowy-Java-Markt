package pl.javamarkt.cart.sorting;

import pl.javamarkt.cart.model.Product;

import java.util.Comparator;

public final class ProductComparators {

    private static final Comparator<String> NAME_ORDER = String.CASE_INSENSITIVE_ORDER;

    public static final Comparator<Product> PRICE_DESC_THEN_NAME =
            Comparator.comparingDouble(Product::getPrice).reversed()
                    .thenComparing(Product::getName, NAME_ORDER)
                    .thenComparing(Product::getCode);

    public static final Comparator<Product> PRICE_ASC_THEN_NAME =
            Comparator.comparingDouble(Product::getPrice)
                    .thenComparing(Product::getName, NAME_ORDER)
                    .thenComparing(Product::getCode);

    public static final Comparator<Product> DISCOUNT_PRICE_DESC_THEN_NAME =
            Comparator.comparingDouble(Product::getDiscountPrice).reversed()
                    .thenComparing(Product::getName, NAME_ORDER)
                    .thenComparing(Product::getCode);

    public static final Comparator<Product> NAME_ASC =
            Comparator.comparing(Product::getName, NAME_ORDER)
                    .thenComparing(Product::getCode);

    private ProductComparators() {
    }
}
