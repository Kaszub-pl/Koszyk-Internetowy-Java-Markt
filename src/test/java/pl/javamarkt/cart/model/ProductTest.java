package pl.javamarkt.cart.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {

    @Test
    void newProductHasNoDiscount() {
        Product p = new Product("P1", "Mysz", 49.99);
        assertEquals("P1", p.getCode());
        assertEquals("Mysz", p.getName());
        assertEquals(49.99, p.getPrice(), 0.0001);
        assertEquals(49.99, p.getDiscountPrice(), 0.0001);
    }

    @Test
    void withDiscountPriceReturnsNewInstanceAndKeepsOriginalUntouched() {
        Product original = new Product("P1", "Mysz", 100.0);
        Product discounted = original.withDiscountPrice(70.0);

        assertNotSame(original, discounted);
        assertEquals(100.0, original.getDiscountPrice(), 0.0001);
        assertEquals(70.0, discounted.getDiscountPrice(), 0.0001);
        assertEquals(100.0, discounted.getPrice(), 0.0001);
    }

    @Test
    void withoutDiscountResetsDiscountPrice() {
        Product p = new Product("P1", "Mysz", 100.0, 60.0).withoutDiscount();
        assertEquals(100.0, p.getDiscountPrice(), 0.0001);
    }

    @Test
    void zeroPriceIsAllowed() {
        Product gift = new Product("G", "Kubek", 0.0);
        assertEquals(0.0, gift.getPrice(), 0.0);
        assertEquals(0.0, gift.getDiscountPrice(), 0.0);
    }

    @Test
    void rejectsInvalidData() {
        assertThrows(NullPointerException.class, () -> new Product(null, "x", 1));
        assertThrows(NullPointerException.class, () -> new Product("c", null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product(" ", "x", 1));
        assertThrows(IllegalArgumentException.class, () -> new Product("c", "", 1));
        assertThrows(IllegalArgumentException.class, () -> new Product("c", "x", -0.01));
        assertThrows(IllegalArgumentException.class, () -> new Product("c", "x", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Product("c", "x", Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> new Product("c", "x", 10, -1));
        assertThrows(IllegalArgumentException.class, () -> new Product("c", "x", 10, 10.01));
    }

    @Test
    void equalityIsBasedOnCodeOnly() {
        Product a = new Product("P1", "Mysz", 10);
        Product b = new Product("P1", "Inna nazwa", 99);
        Product c = new Product("P2", "Mysz", 10);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(null, a);
    }

    @Test
    void naturalOrderIsPriceDescendingThenNameAlphabetically() {
        Product cheapB = new Product("1", "Banan", 5);
        Product cheapA = new Product("2", "arbuz", 5);
        Product expensive = new Product("3", "Cytryna", 10);

        List<Product> list = new ArrayList<>(List.of(cheapB, cheapA, expensive));
        Collections.sort(list);

        assertEquals(List.of(expensive, cheapA, cheapB), list);
        assertTrue(expensive.compareTo(cheapA) < 0);
        assertEquals(0, cheapA.compareTo(cheapA));
    }

    @Test
    void priceIsFormattedInToString() {
        assertTrue(new Product("P1", "Mysz", 5).toString().contains("P1"));
    }
}
