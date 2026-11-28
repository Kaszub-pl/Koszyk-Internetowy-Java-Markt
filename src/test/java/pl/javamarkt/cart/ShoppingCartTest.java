package pl.javamarkt.cart;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.javamarkt.cart.model.Product;
import pl.javamarkt.cart.promotion.CheapestFreePromotion;
import pl.javamarkt.cart.promotion.DefaultPromotions;
import pl.javamarkt.cart.promotion.FreeGiftPromotion;
import pl.javamarkt.cart.promotion.OrderValueDiscountPromotion;
import pl.javamarkt.cart.promotion.Promotion;
import pl.javamarkt.cart.sorting.ProductComparators;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShoppingCartTest {

    private ShoppingCart cart;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();
    }

    private static Product product(String code, String name, double price) {
        return new Product(code, name, price);
    }

    // ------------------------------------------------ podstawy

    @Test
    void totalIsSumOfPrices() {
        cart.add(product("1", "Mysz", 10.50));
        cart.add(product("2", "Klawiatura", 20.25));

        assertEquals(30.75, cart.getBaseTotal(), 0.0001);
        assertEquals(30.75, cart.getTotal(), 0.0001);
        assertEquals(0.0, cart.getSavings(), 0.0001);
        assertEquals(2, cart.size());
    }

    @Test
    void addAllAndRemove() {
        Product a = product("1", "A", 1);
        Product b = product("2", "B", 2);
        cart.addAll(List.of(a, b));
        assertTrue(cart.remove(a));
        assertFalse(cart.remove(a));
        assertEquals(List.of(b), cart.getItems());
        cart.clear();
        assertTrue(cart.isEmpty());
    }

    @Test
    void itemsViewIsUnmodifiableAndCartIsDefensivelyCopied() {
        List<Product> source = new ArrayList<>(List.of(product("1", "A", 1)));
        ShoppingCart created = new ShoppingCart(source);
        source.add(product("2", "B", 2));

        assertEquals(1, created.size());
        assertThrows(UnsupportedOperationException.class, () -> created.getItems().add(product("3", "C", 3)));
    }

    @Test
    void searchingDelegatesToOperations() {
        cart.addAll(List.of(product("1", "A", 30), product("2", "B", 10), product("3", "C", 20)));

        assertEquals("2", cart.findCheapest().orElseThrow().getCode());
        assertEquals("1", cart.findMostExpensive().orElseThrow().getCode());
        assertEquals(2, cart.findNCheapest(2).size());
        assertEquals("1", cart.findNMostExpensive(1).get(0).getCode());
    }

    // ------------------------------------------------ pusty koszyk i wartości brzegowe

    @Test
    void emptyCartBehavesSanely() {
        assertTrue(cart.isEmpty());
        assertEquals(0.0, cart.getBaseTotal(), 0.0);
        assertEquals(0.0, cart.getTotal(), 0.0);
        assertTrue(cart.findCheapest().isEmpty());
        assertTrue(cart.findMostExpensive().isEmpty());
        assertTrue(cart.findNCheapest(3).isEmpty());
        assertTrue(cart.findNMostExpensive(3).isEmpty());
        assertTrue(cart.getSortedProducts().isEmpty());
        assertTrue(cart.getEffectiveProducts().isEmpty());
    }

    @Test
    void applyingPromotionsToEmptyCartIsHarmless() {
        cart.addPromotions(DefaultPromotions.standard());
        cart.addPromotion(DefaultPromotions.coupon("X"));

        assertEquals(0.0, cart.getTotal(), 0.0);
        assertTrue(cart.getEffectiveProducts().isEmpty()); // brak gratisu w pustym koszyku
    }

    @Test
    void zeroPricedProductsAreHandled() {
        cart.add(product("Z", "Gratis", 0.0));
        cart.addPromotions(DefaultPromotions.standard());

        assertEquals(0.0, cart.getTotal(), 0.0);
        assertEquals("Z", cart.findCheapest().orElseThrow().getCode());
        assertEquals(1, cart.getEffectiveProducts().size());
    }

    @Test
    void nullsAreRejectedByCart() {
        assertThrows(NullPointerException.class, () -> cart.add(null));
        assertThrows(NullPointerException.class, () -> cart.addAll(null));
        assertThrows(NullPointerException.class, () -> cart.addAll(Arrays.asList(product("1", "A", 1), null)));
        assertTrue(cart.isEmpty(), "addAll jest atomowe - nic nie zostało dodane");
        assertThrows(NullPointerException.class, () -> cart.addPromotion(null));
        assertThrows(NullPointerException.class, () -> cart.setSortOrder(null));
        assertThrows(NullPointerException.class, () -> new ShoppingCart(Arrays.asList((Product) null)));
    }

    // ------------------------------------------------ sortowanie

    @Test
    void defaultSortingIsPriceDescendingThenName() {
        Product banana = product("1", "Banan", 5);
        Product apple = product("2", "Arbuz", 5);
        Product lemon = product("3", "Cytryna", 10);
        cart.addAll(List.of(banana, apple, lemon));

        assertEquals(List.of(lemon, apple, banana), cart.getSortedProducts());
    }

    @Test
    void sortingCriterionCanBeChangedAtRuntime() {
        Product banana = product("1", "Banan", 5);
        Product apple = product("2", "Arbuz", 5);
        Product lemon = product("3", "Cytryna", 10);
        cart.addAll(List.of(lemon, banana, apple));

        cart.setSortOrder(ProductComparators.NAME_ASC);
        assertEquals(List.of(apple, banana, lemon), cart.getSortedProducts());

        cart.setSortOrder(ProductComparators.PRICE_ASC_THEN_NAME);
        assertEquals(List.of(apple, banana, lemon), cart.getSortedProducts());

        cart.setSortOrder((x, y) -> y.getName().compareTo(x.getName())); // lambda - dowolny Comparator
        assertEquals(List.of(lemon, banana, apple), cart.getSortedProducts());

        cart.resetSortOrder();
        assertEquals(ProductComparators.PRICE_DESC_THEN_NAME, cart.getSortOrder());
        assertEquals(List.of(lemon, apple, banana), cart.getSortedProducts());
    }

    @Test
    void sortingDoesNotChangeStoredItemsOrder() {
        Product a = product("1", "A", 1);
        Product b = product("2", "B", 2);
        cart.addAll(List.of(a, b));
        cart.getSortedProducts();
        assertEquals(List.of(a, b), cart.getItems());
    }

    // ------------------------------------------------ promocje w koszyku

    @Test
    void standardPromotionsCombine() {
        // 200 + 150 + 100 = 450; 2+1: 100 gratis -> 350; 350 > 300 -> -5% -> 332.50; 332.5 > 200 -> kubek
        cart.addAll(List.of(product("A", "Aparat", 200), product("B", "Bateria", 150), product("C", "Cooler", 100)));
        cart.addPromotions(DefaultPromotions.standard());

        assertEquals(450.0, cart.getBaseTotal(), 0.0001);
        assertEquals(332.5, cart.getTotal(), 0.0001);
        assertEquals(117.5, cart.getSavings(), 0.0001);
        assertEquals(4, cart.getEffectiveProducts().size());
        assertEquals(3, cart.size(), "gratis nie trafia do produktów dodanych przez klienta");
    }

    @Test
    void couponIsAppliedThroughCart() {
        cart.add(product("A", "Aparat", 100));
        cart.addPromotion(DefaultPromotions.coupon("A"));
        assertEquals(70.0, cart.getTotal(), 0.0001);
    }

    @Test
    void promotionsCanBeWithdrawnDynamically() {
        cart.addAll(List.of(product("A", "A", 50), product("B", "B", 30), product("C", "C", 20)));
        Promotion cheapestFree = new CheapestFreePromotion();

        assertTrue(cart.addPromotion(cheapestFree));
        assertEquals(80.0, cart.getTotal(), 0.0001);

        assertTrue(cart.removePromotion(cheapestFree));
        assertEquals(100.0, cart.getTotal(), 0.0001);
        assertFalse(cart.removePromotion(cheapestFree));
    }

    @Test
    void samePromotionInstanceIsNotRegisteredTwice() {
        Promotion p = new CheapestFreePromotion();
        assertTrue(cart.addPromotion(p));
        assertFalse(cart.addPromotion(p));
        assertEquals(1, cart.getPromotions().size());
    }

    @Test
    void totalIsRecalculatedAfterAddingAndRemovingProducts() {
        cart.addAll(List.of(product("A", "A", 400)));
        cart.addPromotion(new OrderValueDiscountPromotion());
        assertEquals(380.0, cart.getTotal(), 0.0001);

        Product small = product("B", "B", 50);
        cart.remove(cart.getItems().get(0));
        cart.add(small);
        assertEquals(50.0, cart.getTotal(), 0.0001); // próg 300 już nie jest przekroczony
    }

    @Test
    void recalculationDoesNotAccumulateAcrossCalls() {
        cart.add(product("A", "A", 400));
        cart.addPromotion(new OrderValueDiscountPromotion());
        assertEquals(380.0, cart.getTotal(), 0.0001);
        assertEquals(380.0, cart.getTotal(), 0.0001);
    }

    @Test
    void promotionOrderMatters_becauseThresholdsUseCurrentValue() {
        List<Product> items = List.of(product("A", "A", 120), product("B", "B", 100), product("C", "C", 90));

        ShoppingCart freeFirst = new ShoppingCart(items);
        freeFirst.addPromotion(new CheapestFreePromotion());
        freeFirst.addPromotion(new OrderValueDiscountPromotion());
        // 310 -> (90 gratis) 220 -> 220 <= 300, brak rabatu
        assertEquals(220.0, freeFirst.getTotal(), 0.0001);

        ShoppingCart discountFirst = new ShoppingCart(items);
        discountFirst.addPromotion(new OrderValueDiscountPromotion());
        discountFirst.addPromotion(new CheapestFreePromotion());
        // 310 > 300 -> 114 + 95 + 85.5 = 294.5 -> najtańszy (85.5) gratis -> 114 + 95 = 209
        assertEquals(209.0, discountFirst.getTotal(), 0.0001);
    }

    @Test
    void giftDoesNotConsumeCheapestFreePromotion() {
        // gratis dodany przed 2+1 (nietypowa kolejność) nie może zabrać darmowego produktu
        cart.addAll(List.of(product("A", "A", 100), product("B", "B", 90), product("C", "C", 80)));
        cart.addPromotion(new FreeGiftPromotion());
        cart.addPromotion(new CheapestFreePromotion());

        assertEquals(190.0, cart.getTotal(), 0.0001);
    }

    @Test
    void sortedProductsContainGiftAndRespectDiscountComparator() {
        cart.addAll(List.of(product("A", "A", 150), product("B", "B", 120)));
        cart.addPromotion(new FreeGiftPromotion());
        cart.setSortOrder(ProductComparators.DISCOUNT_PRICE_DESC_THEN_NAME);

        List<Product> sorted = cart.getSortedProducts();
        assertEquals(3, sorted.size());
        assertEquals("GIFT-MUG", sorted.get(2).getCode());
    }

    // ------------------------------------------------ rozszerzalność (OCP)

    @Test
    void newPromotionCanBeAddedWithoutModifyingExistingCode() {
        // nowa reguła "Black Friday -50%" zapisana jako lambda
        Promotion blackFriday = products -> {
            List<Product> result = new ArrayList<>();
            for (Product p : products) {
                result.add(p.withDiscountPrice(p.getDiscountPrice() / 2));
            }
            return result;
        };
        assertNotNull(blackFriday.name());

        cart.add(product("A", "A", 100));
        cart.addPromotion(blackFriday);
        assertEquals(50.0, cart.getTotal(), 0.0001);
    }

    @Test
    void misbehavingPromotionIsDetected() {
        cart.add(product("A", "A", 100));
        cart.addPromotion(products -> null);
        assertThrows(NullPointerException.class, () -> cart.getTotal());

        ShoppingCart other = new ShoppingCart(List.of(product("A", "A", 100)));
        other.addPromotion(products -> Arrays.asList((Product) null));
        assertThrows(IllegalStateException.class, other::getTotal);
    }
}
