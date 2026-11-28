package pl.javamarkt.cart.promotion;

import pl.javamarkt.cart.model.Product;

import java.util.ArrayList;
import java.util.List;

public final class CheapestFreePromotion implements Promotion {

    public static final int DEFAULT_MIN_ITEMS = 3;

    private final int minItems;

    public CheapestFreePromotion() {
        this(DEFAULT_MIN_ITEMS);
    }

    public CheapestFreePromotion(int minItems) {
        if (minItems < 2) {
            throw new IllegalArgumentException("minItems musi być >= 2");
        }
        this.minItems = minItems;
    }

    @Override
    public List<Product> apply(List<Product> products) {
        List<Product> result = new ArrayList<>(products);
        int cheapestIndex = -1;
        int paidItems = 0;
        for (int i = 0; i < result.size(); i++) {
            double current = result.get(i).getDiscountPrice();
            if (current > 0.0) {
                paidItems++;
                if (cheapestIndex < 0 || current < result.get(cheapestIndex).getDiscountPrice()) {
                    cheapestIndex = i;
                }
            }
        }
        if (paidItems >= minItems) {
            result.set(cheapestIndex, result.get(cheapestIndex).withDiscountPrice(0.0));
        }
        return result;
    }

    @Override
    public String name() {
        return "Promocja " + (minItems - 1) + "+1";
    }
}
