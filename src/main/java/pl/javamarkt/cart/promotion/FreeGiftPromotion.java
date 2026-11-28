package pl.javamarkt.cart.promotion;

import pl.javamarkt.cart.model.Money;
import pl.javamarkt.cart.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class FreeGiftPromotion implements Promotion {

    public static final double DEFAULT_THRESHOLD = 200.0;
    public static final Product DEFAULT_GIFT = new Product("GIFT-MUG", "Kubek firmowy JavaMarkt", 0.0);

    private final double threshold;
    private final Product gift;

    public FreeGiftPromotion() {
        this(DEFAULT_THRESHOLD, DEFAULT_GIFT);
    }

    public FreeGiftPromotion(double threshold, Product gift) {
        if (threshold < 0 || Double.isNaN(threshold)) {
            throw new IllegalArgumentException("threshold musi być >= 0");
        }
        this.gift = Objects.requireNonNull(gift, "gift");
        if (gift.getPrice() != 0.0) {
            throw new IllegalArgumentException("gratis musi mieć cenę 0 zł");
        }
        this.threshold = threshold;
    }

    @Override
    public List<Product> apply(List<Product> products) {
        List<Product> result = new ArrayList<>(products);
        boolean alreadyPresent = result.contains(gift);
        if (!alreadyPresent && Money.sum(products, Product::getDiscountPrice) > threshold) {
            result.add(gift);
        }
        return result;
    }

    @Override
    public String name() {
        return "Gratis \"" + gift.getName() + "\" powyżej " + threshold + " zł";
    }
}
