package pl.javamarkt.cart.operations;

import pl.javamarkt.cart.model.Money;
import pl.javamarkt.cart.model.Product;
import pl.javamarkt.cart.sorting.ProductComparators;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ProductOperations {

    private ProductOperations() {
    }

    public static Optional<Product> findCheapest(Collection<Product> products) {
        requireCollection(products);
        return products.stream().filter(Objects::nonNull)
                .min(Comparator.comparingDouble(Product::getPrice));
    }

    public static Optional<Product> findMostExpensive(Collection<Product> products) {
        requireCollection(products);
        return products.stream().filter(Objects::nonNull)
                .max(Comparator.comparingDouble(Product::getPrice));
    }

    public static List<Product> findNCheapest(Collection<Product> products, int n) {
        return firstN(products, n, ProductComparators.PRICE_ASC_THEN_NAME);
    }

    public static List<Product> findNMostExpensive(Collection<Product> products, int n) {
        return firstN(products, n, ProductComparators.PRICE_DESC_THEN_NAME);
    }

    public static double totalPrice(Collection<Product> products) {
        return Money.sum(products, Product::getPrice);
    }

    public static double totalDiscountPrice(Collection<Product> products) {
        return Money.sum(products, Product::getDiscountPrice);
    }

    public static List<Product> sorted(Collection<Product> products, Comparator<? super Product> comparator) {
        requireCollection(products);
        Objects.requireNonNull(comparator, "comparator");
        List<Product> result = withoutNulls(products);
        result.sort(comparator);
        return result;
    }

    private static List<Product> firstN(Collection<Product> products, int n, Comparator<Product> order) {
        requireCollection(products);
        if (n < 0) {
            throw new IllegalArgumentException("n nie może być ujemne: " + n);
        }
        List<Product> result = withoutNulls(products);
        result.sort(order);
        return new ArrayList<>(result.subList(0, Math.min(n, result.size())));
    }

    private static List<Product> withoutNulls(Collection<Product> products) {
        List<Product> result = new ArrayList<>(products.size());
        for (Product product : products) {
            if (product != null) {
                result.add(product);
            }
        }
        return result;
    }

    private static void requireCollection(Collection<Product> products) {
        Objects.requireNonNull(products, "products");
    }
}
