package pl.javamarkt.cart.model;

import pl.javamarkt.cart.sorting.ProductComparators;

import java.util.Objects;

public final class Product implements Comparable<Product> {

    private final String code;
    private final String name;
    private final double price;
    private final double discountPrice;

    public Product(String code, String name, double price) {
        this(code, name, price, price);
    }

    public Product(String code, String name, double price, double discountPrice) {
        this.code = requireText(code, "code");
        this.name = requireText(name, "name");
        this.price = requireAmount(price, "price");
        this.discountPrice = requireAmount(discountPrice, "discountPrice");
        if (discountPrice > price) {
            throw new IllegalArgumentException(
                    "discountPrice (" + discountPrice + ") nie może być większa niż price (" + price + ")");
        }
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public double getDiscountPrice() {
        return discountPrice;
    }

    public Product withDiscountPrice(double newDiscountPrice) {
        return new Product(code, name, price, newDiscountPrice);
    }

    public Product withoutDiscount() {
        return new Product(code, name, price, price);
    }

    @Override
    public int compareTo(Product other) {
        return ProductComparators.PRICE_DESC_THEN_NAME.compare(this, other);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Product)) {
            return false;
        }
        return code.equals(((Product) o).code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return String.format("Product{code='%s', name='%s', price=%.2f, discountPrice=%.2f}",
                code, name, price, discountPrice);
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " nie może być null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " nie może być puste");
        }
        return value;
    }

    private static double requireAmount(double value, String field) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0) {
            throw new IllegalArgumentException(field + " musi być skończoną liczbą >= 0, a jest: " + value);
        }
        return value;
    }
}
