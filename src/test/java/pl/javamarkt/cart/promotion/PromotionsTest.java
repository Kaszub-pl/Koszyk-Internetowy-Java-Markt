package pl.javamarkt.cart.promotion;

import org.junit.jupiter.api.Test;
import pl.javamarkt.cart.model.Product;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Testy pojedynczych strategii promocyjnych. */
class PromotionsTest {

    private static double total(List<Product> products) {
        return products.stream().mapToDouble(Product::getDiscountPrice).sum();
    }

    private static Product product(String code, double price) {
        return new Product(code, "Produkt " + code, price);
    }

    // ------------------------------------------------ rabat wartościowy

    @Test
    void orderValueDiscount_appliesFivePercentAboveThreshold() {
        List<Product> input = List.of(product("A", 200), product("B", 150)); // 350 > 300
        List<Product> result = new OrderValueDiscountPromotion().apply(input);

        assertEquals(190.0, result.get(0).getDiscountPrice(), 0.0001);
        assertEquals(142.5, result.get(1).getDiscountPrice(), 0.0001);
        assertEquals(332.5, total(result), 0.0001);
    }

    @Test
    void orderValueDiscount_doesNotApplyAtExactlyThreshold() {
        List<Product> input = List.of(product("A", 200), product("B", 100)); // dokładnie 300
        assertEquals(300.0, total(new OrderValueDiscountPromotion().apply(input)), 0.0001);
    }

    @Test
    void orderValueDiscount_appliesJustAboveThreshold() {
        List<Product> input = List.of(product("A", 300.01));
        assertEquals(285.01, total(new OrderValueDiscountPromotion().apply(input)), 0.0001);
    }

    @Test
    void orderValueDiscount_emptyListGivesEmptyList() {
        assertTrue(new OrderValueDiscountPromotion().apply(List.of()).isEmpty());
    }

    @Test
    void orderValueDiscount_doesNotMutateInput() {
        List<Product> input = List.of(product("A", 500));
        new OrderValueDiscountPromotion().apply(input);
        assertEquals(500.0, input.get(0).getDiscountPrice(), 0.0);
    }

    @Test
    void orderValueDiscount_zeroPricedProductsStayFree() {
        List<Product> input = List.of(product("A", 400), product("Z", 0));
        List<Product> result = new OrderValueDiscountPromotion().apply(input);
        assertEquals(0.0, result.get(1).getDiscountPrice(), 0.0);
    }

    @Test
    void orderValueDiscount_customParameters() {
        List<Product> result = new OrderValueDiscountPromotion(100, 10).apply(List.of(product("A", 150)));
        assertEquals(135.0, result.get(0).getDiscountPrice(), 0.0001);
    }

    @Test
    void orderValueDiscount_rejectsInvalidParameters() {
        assertThrows(IllegalArgumentException.class, () -> new OrderValueDiscountPromotion(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> new OrderValueDiscountPromotion(100, 0));
        assertThrows(IllegalArgumentException.class, () -> new OrderValueDiscountPromotion(100, 101));
    }

    // ------------------------------------------------ 2+1

    @Test
    void cheapestFree_makesCheapestOfThreeFree() {
        List<Product> input = List.of(product("A", 50), product("B", 30), product("C", 20));
        List<Product> result = new CheapestFreePromotion().apply(input);

        assertEquals(50.0, result.get(0).getDiscountPrice(), 0.0);
        assertEquals(30.0, result.get(1).getDiscountPrice(), 0.0);
        assertEquals(0.0, result.get(2).getDiscountPrice(), 0.0);
        assertEquals(80.0, total(result), 0.0001);
    }

    @Test
    void cheapestFree_onlyOneProductIsFreeEvenWithManyItems() {
        List<Product> input = List.of(product("A", 50), product("B", 30), product("C", 20),
                product("D", 25), product("E", 10), product("F", 10));
        List<Product> result = new CheapestFreePromotion().apply(input);
        long free = result.stream().filter(p -> p.getDiscountPrice() == 0.0).count();

        assertEquals(1, free);
        assertEquals(0.0, result.get(4).getDiscountPrice(), 0.0); // pierwszy z dwóch najtańszych (10)
        assertEquals(10.0, result.get(5).getDiscountPrice(), 0.0);
    }

    @Test
    void cheapestFree_notAppliedForFewerThanThreeProducts() {
        List<Product> input = List.of(product("A", 50), product("B", 30));
        assertEquals(80.0, total(new CheapestFreePromotion().apply(input)), 0.0001);
    }

    @Test
    void cheapestFree_emptyListGivesEmptyList() {
        assertTrue(new CheapestFreePromotion().apply(List.of()).isEmpty());
    }

    @Test
    void cheapestFree_zeroPricedItemsDoNotCountTowardsThreshold() {
        // 2 płatne + gratis => promocja nie działa i nie "marnuje się" na produkt za 0 zł
        List<Product> input = List.of(product("A", 50), product("B", 30), product("Z", 0));
        assertEquals(80.0, total(new CheapestFreePromotion().apply(input)), 0.0001);
    }

    @Test
    void cheapestFree_skipsZeroPricedItemWhenChoosingCheapest() {
        List<Product> input = List.of(product("Z", 0), product("A", 50), product("B", 30), product("C", 20));
        List<Product> result = new CheapestFreePromotion().apply(input);
        assertEquals(80.0, total(result), 0.0001); // za darmo jest C (20), a nie Z
    }

    @Test
    void cheapestFree_rejectsInvalidMinItems() {
        assertThrows(IllegalArgumentException.class, () -> new CheapestFreePromotion(1));
    }

    // ------------------------------------------------ gratis rzeczowy

    @Test
    void freeGift_addsMugAboveThreshold() {
        List<Product> result = new FreeGiftPromotion().apply(List.of(product("A", 200.01)));

        assertEquals(2, result.size());
        Product gift = result.get(1);
        assertEquals(FreeGiftPromotion.DEFAULT_GIFT.getCode(), gift.getCode());
        assertEquals(0.0, gift.getPrice(), 0.0);
    }

    @Test
    void freeGift_notAddedAtExactlyThreshold() {
        assertEquals(1, new FreeGiftPromotion().apply(List.of(product("A", 200))).size());
    }

    @Test
    void freeGift_notAddedForEmptyList() {
        assertTrue(new FreeGiftPromotion().apply(List.of()).isEmpty());
    }

    @Test
    void freeGift_isIdempotent() {
        Promotion gift = new FreeGiftPromotion();
        List<Product> once = gift.apply(List.of(product("A", 500)));
        List<Product> twice = gift.apply(once);
        assertEquals(2, twice.size());
    }

    @Test
    void freeGift_rejectsPricedGift() {
        assertThrows(IllegalArgumentException.class, () -> new FreeGiftPromotion(100, product("G", 1)));
        assertThrows(NullPointerException.class, () -> new FreeGiftPromotion(100, null));
    }

    // ------------------------------------------------ kupon

    @Test
    void coupon_takesThirtyPercentOffChosenProduct() {
        List<Product> input = List.of(product("A", 100), product("B", 50));
        List<Product> result = new ProductCouponPromotion("A").apply(input);

        assertEquals(70.0, result.get(0).getDiscountPrice(), 0.0001);
        assertEquals(50.0, result.get(1).getDiscountPrice(), 0.0001);
    }

    @Test
    void coupon_isSingleUse_onlyFirstMatchingItemIsDiscounted() {
        List<Product> input = List.of(product("A", 100), product("A", 100));
        List<Product> result = new ProductCouponPromotion("A").apply(input);

        assertEquals(70.0, result.get(0).getDiscountPrice(), 0.0001);
        assertEquals(100.0, result.get(1).getDiscountPrice(), 0.0001);
    }

    @Test
    void coupon_doesNothingWhenProductIsMissingOrListEmpty() {
        assertEquals(100.0, total(new ProductCouponPromotion("X").apply(List.of(product("A", 100)))), 0.0001);
        assertTrue(new ProductCouponPromotion("X").apply(new ArrayList<>()).isEmpty());
    }

    @Test
    void coupon_onZeroPricedProductStaysZero() {
        List<Product> result = new ProductCouponPromotion("Z").apply(List.of(product("Z", 0)));
        assertEquals(0.0, result.get(0).getDiscountPrice(), 0.0);
    }

    @Test
    void coupon_rejectsInvalidParameters() {
        assertThrows(NullPointerException.class, () -> new ProductCouponPromotion(null));
        assertThrows(IllegalArgumentException.class, () -> new ProductCouponPromotion("A", 0));
        assertThrows(IllegalArgumentException.class, () -> new ProductCouponPromotion("A", 150));
    }

    // ------------------------------------------------ nazwy

    @Test
    void promotionsHaveReadableNames() {
        assertTrue(new CheapestFreePromotion().name().contains("2+1"));
        assertTrue(new OrderValueDiscountPromotion().name().contains("300"));
        assertTrue(new FreeGiftPromotion().name().contains("Kubek"));
        assertTrue(new ProductCouponPromotion("A").name().contains("A"));
    }
}
