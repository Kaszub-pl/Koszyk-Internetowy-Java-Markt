package pl.javamarkt.cart.promotion;

import pl.javamarkt.cart.model.Money;
import pl.javamarkt.cart.model.Product;

import java.util.ArrayList;
import java.util.List;

public final class OrderValueDiscountPromotion implements Promotion {

    public static final double DEFAULT_THRESHOLD = 300.0;
    public static final double DEFAULT_PERCENT = 5.0;

    private final double threshold;
    private final double percent;

    public OrderValueDiscountPromotion() {
        this(DEFAULT_THRESHOLD, DEFAULT_PERCENT);
    }

    public OrderValueDiscountPromotion(double threshold, double percent) {
        if (threshold < 0 || Double.isNaN(threshold)) {
            throw new IllegalArgumentException("threshold musi być >= 0");
        }
        if (!(percent > 0 && percent <= 100)) {
            throw new IllegalArgumentException("percent musi być w przedziale (0, 100]");
        }
        this.threshold = threshold;
        this.percent = percent;
    }

    @Override
    public List<Product> apply(List<Product> products) {
        List<Product> result = new ArrayList<>(products.size());
        if (Money.sum(products, Product::getDiscountPrice) <= threshold) {
            result.addAll(products);
            return result;
        }
        for (Product product : products) {
            result.add(product.withDiscountPrice(Money.percentOff(product.getDiscountPrice(), percent)));
        }
        return result;
    }

    @Override
    public String name() {
        return "Rabat " + percent + "% powyżej " + threshold + " zł";
    }
}
