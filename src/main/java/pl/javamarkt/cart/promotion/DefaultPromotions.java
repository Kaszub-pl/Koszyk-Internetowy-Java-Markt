package pl.javamarkt.cart.promotion;

import java.util.List;

public final class DefaultPromotions {

    private DefaultPromotions() {
    }

    public static List<Promotion> standard() {
        return List.of(new CheapestFreePromotion(), new OrderValueDiscountPromotion(), new FreeGiftPromotion());
    }

    public static Promotion coupon(String productCode) {
        return new ProductCouponPromotion(productCode);
    }
}
