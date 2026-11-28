package pl.javamarkt.cart.promotion;

import pl.javamarkt.cart.model.Money;
import pl.javamarkt.cart.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ProductCouponPromotion implements Promotion {

    public static final double DEFAULT_PERCENT = 30.0;

    private final String productCode;
    private final double percent;

    public ProductCouponPromotion(String productCode) {
        this(productCode, DEFAULT_PERCENT);
    }

    public ProductCouponPromotion(String productCode, double percent) {
        this.productCode = Objects.requireNonNull(productCode, "productCode");
        if (!(percent > 0 && percent <= 100)) {
            throw new IllegalArgumentException("percent musi być w przedziale (0, 100]");
        }
        this.percent = percent;
    }

    @Override
    public List<Product> apply(List<Product> products) {
        List<Product> result = new ArrayList<>(products);
        for (int i = 0; i < result.size(); i++) {
            Product product = result.get(i);
            if (product.getCode().equals(productCode)) {
                result.set(i, product.withDiscountPrice(Money.percentOff(product.getDiscountPrice(), percent)));
                break;
            }
        }
        return result;
    }

    @Override
    public String name() {
        return "Kupon " + percent + "% na produkt " + productCode;
    }
}
