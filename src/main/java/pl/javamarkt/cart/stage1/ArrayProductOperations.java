package pl.javamarkt.cart.stage1;

import pl.javamarkt.cart.model.Money;
import pl.javamarkt.cart.model.Product;
import pl.javamarkt.cart.sorting.ProductComparators;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

public final class ArrayProductOperations {

    private ArrayProductOperations() {
    }

    public static Product findCheapest(Product[] products) {
        requireArray(products);
        Product best = null;
        for (Product product : products) {
            if (product != null && (best == null || product.getPrice() < best.getPrice())) {
                best = product;
            }
        }
        return best;
    }

    public static Product findMostExpensive(Product[] products) {
        requireArray(products);
        Product best = null;
        for (Product product : products) {
            if (product != null && (best == null || product.getPrice() > best.getPrice())) {
                best = product;
            }
        }
        return best;
    }

    public static Product[] findNCheapest(Product[] products, int n) {
        return firstN(products, n, ProductComparators.PRICE_ASC_THEN_NAME);
    }

    public static Product[] findNMostExpensive(Product[] products, int n) {
        return firstN(products, n, ProductComparators.PRICE_DESC_THEN_NAME);
    }

    public static double totalPrice(Product[] products) {
        requireArray(products);
        double total = 0.0;
        for (Product product : products) {
            if (product != null) {
                total += product.getPrice();
            }
        }
        return Money.round(total);
    }

    public static Product[] sorted(Product[] products, Comparator<? super Product> comparator) {
        requireArray(products);
        Objects.requireNonNull(comparator, "comparator");
        Product[] copy = copyWithoutNulls(products);
        Arrays.sort(copy, comparator);
        return copy;
    }

    private static Product[] firstN(Product[] products, int n, Comparator<Product> order) {
        if (n < 0) {
            throw new IllegalArgumentException("n nie może być ujemne: " + n);
        }
        Product[] copy = sorted(products, order);
        return Arrays.copyOf(copy, Math.min(n, copy.length));
    }

    private static Product[] copyWithoutNulls(Product[] products) {
        Product[] buffer = new Product[products.length];
        int size = 0;
        for (Product product : products) {
            if (product != null) {
                buffer[size++] = product;
            }
        }
        return Arrays.copyOf(buffer, size);
    }

    private static void requireArray(Product[] products) {
        Objects.requireNonNull(products, "products");
    }
}
