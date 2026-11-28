package pl.javamarkt.cart.stage1;

import org.junit.jupiter.api.Test;
import pl.javamarkt.cart.model.Product;
import pl.javamarkt.cart.sorting.ProductComparators;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Testy wersji z Etapu I (tablica Product[]). */
class ArrayProductOperationsTest {

    private final Product p10 = new Product("A", "Alfa", 10.0);
    private final Product p20 = new Product("B", "Beta", 20.0);
    private final Product p30 = new Product("C", "Gamma", 30.0);

    private Product[] sample() {
        return new Product[] {p20, p30, p10};
    }

    @Test
    void findsExtrema() {
        assertSame(p10, ArrayProductOperations.findCheapest(sample()));
        assertSame(p30, ArrayProductOperations.findMostExpensive(sample()));
    }

    @Test
    void extremaOfEmptyArrayAreNull() {
        assertNull(ArrayProductOperations.findCheapest(new Product[0]));
        assertNull(ArrayProductOperations.findMostExpensive(new Product[0]));
    }

    @Test
    void findsNCheapestAndNMostExpensive() {
        assertArrayEquals(new Product[] {p10, p20}, ArrayProductOperations.findNCheapest(sample(), 2));
        assertArrayEquals(new Product[] {p30, p20}, ArrayProductOperations.findNMostExpensive(sample(), 2));
        assertEquals(3, ArrayProductOperations.findNCheapest(sample(), 10).length);
        assertEquals(0, ArrayProductOperations.findNCheapest(sample(), 0).length);
        assertThrows(IllegalArgumentException.class, () -> ArrayProductOperations.findNCheapest(sample(), -1));
    }

    @Test
    void totalAndSorting() {
        Product[] input = sample();
        assertEquals(60.0, ArrayProductOperations.totalPrice(input), 0.0001);
        assertArrayEquals(new Product[] {p30, p20, p10},
                ArrayProductOperations.sorted(input, ProductComparators.PRICE_DESC_THEN_NAME));
        assertArrayEquals(new Product[] {p20, p30, p10}, input); // oryginał bez zmian
    }

    @Test
    void emptyArray() {
        Product[] empty = new Product[0];
        assertEquals(0.0, ArrayProductOperations.totalPrice(empty), 0.0);
        assertEquals(0, ArrayProductOperations.sorted(empty, ProductComparators.NAME_ASC).length);
        assertEquals(0, ArrayProductOperations.findNMostExpensive(empty, 3).length);
    }

    @Test
    void nullElementsAreIgnoredAndNullArrayRejected() {
        Product[] withNulls = {null, p20, null, p10};
        assertSame(p10, ArrayProductOperations.findCheapest(withNulls));
        assertSame(p20, ArrayProductOperations.findMostExpensive(withNulls));
        assertEquals(30.0, ArrayProductOperations.totalPrice(withNulls), 0.0001);
        assertArrayEquals(new Product[] {p20, p10},
                ArrayProductOperations.sorted(withNulls, ProductComparators.PRICE_DESC_THEN_NAME));
        assertThrows(NullPointerException.class, () -> ArrayProductOperations.findCheapest(null));
    }
}
