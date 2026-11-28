package pl.javamarkt.cart.operations;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.javamarkt.cart.model.Product;
import pl.javamarkt.cart.sorting.ProductComparators;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductOperationsTest {

    private final Product p10 = new Product("A", "Alfa", 10.0);
    private final Product p20 = new Product("B", "Beta", 20.0);
    private final Product p30 = new Product("C", "Gamma", 30.0);
    private final Product p40 = new Product("D", "Delta", 40.0);

    private List<Product> sample() {
        return new ArrayList<>(List.of(p30, p10, p40, p20));
    }

    @Test
    void findsCheapestAndMostExpensive() {
        assertSame(p10, ProductOperations.findCheapest(sample()).orElseThrow());
        assertSame(p40, ProductOperations.findMostExpensive(sample()).orElseThrow());
    }

    @Test
    void extremaOfEmptyCollectionAreEmpty() {
        assertEquals(Optional.empty(), ProductOperations.findCheapest(List.of()));
        assertEquals(Optional.empty(), ProductOperations.findMostExpensive(List.of()));
    }

    @Test
    void extremaForSingleProduct() {
        assertSame(p10, ProductOperations.findCheapest(List.of(p10)).orElseThrow());
        assertSame(p10, ProductOperations.findMostExpensive(List.of(p10)).orElseThrow());
    }

    @Test
    void extremaWithTiesReturnFirstEncountered() {
        Product first = new Product("X", "X", 5);
        Product second = new Product("Y", "Y", 5);
        assertSame(first, ProductOperations.findCheapest(List.of(first, second)).orElseThrow());
        assertSame(first, ProductOperations.findMostExpensive(List.of(first, second)).orElseThrow());
    }

    @Test
    void zeroPricedProductCanBeTheCheapest() {
        Product free = new Product("Z", "Gratis", 0.0);
        assertSame(free, ProductOperations.findCheapest(List.of(p10, free, p20)).orElseThrow());
    }

    @Test
    void nCheapestReturnsAscendingOrder() {
        assertEquals(List.of(p10, p20), ProductOperations.findNCheapest(sample(), 2));
    }

    @Test
    void nMostExpensiveReturnsDescendingOrder() {
        assertEquals(List.of(p40, p30), ProductOperations.findNMostExpensive(sample(), 2));
    }

    @Test
    void nGreaterThanSizeReturnsEverything() {
        assertEquals(4, ProductOperations.findNCheapest(sample(), 100).size());
        assertEquals(4, ProductOperations.findNMostExpensive(sample(), 100).size());
    }

    @Test
    void nEqualToZeroReturnsEmptyList() {
        assertTrue(ProductOperations.findNCheapest(sample(), 0).isEmpty());
        assertTrue(ProductOperations.findNMostExpensive(sample(), 0).isEmpty());
    }

    @Test
    void negativeNIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> ProductOperations.findNCheapest(sample(), -1));
        assertThrows(IllegalArgumentException.class, () -> ProductOperations.findNMostExpensive(sample(), -1));
    }

    @Test
    void nOnEmptyCollectionReturnsEmptyList() {
        assertTrue(ProductOperations.findNCheapest(List.of(), 3).isEmpty());
        assertTrue(ProductOperations.findNMostExpensive(List.of(), 3).isEmpty());
    }

    @Test
    void nSelectionDoesNotModifyInput() {
        List<Product> input = sample();
        List<Product> copy = new ArrayList<>(input);
        ProductOperations.findNCheapest(input, 2);
        ProductOperations.findNMostExpensive(input, 2);
        assertEquals(copy, input);
    }

    @Test
    void totalPriceSumsAllProducts() {
        assertEquals(100.0, ProductOperations.totalPrice(sample()), 0.0001);
    }

    @Test
    void totalOfEmptyCollectionIsZero() {
        assertEquals(0.0, ProductOperations.totalPrice(List.of()), 0.0);
        assertEquals(0.0, ProductOperations.totalDiscountPrice(List.of()), 0.0);
    }

    @Test
    void totalIsRoundedToCents() {
        List<Product> products = List.of(new Product("1", "a", 0.1), new Product("2", "b", 0.2));
        assertEquals(0.3, ProductOperations.totalPrice(products), 0.0); // 0.1 + 0.2 == 0.3 po zaokrągleniu
    }

    @Test
    void totalDiscountPriceUsesDiscountedPrices() {
        List<Product> products = List.of(p10.withDiscountPrice(5.0), p20.withDiscountPrice(0.0));
        assertEquals(5.0, ProductOperations.totalDiscountPrice(products), 0.0001);
    }

    @Test
    void sortedUsesGivenComparatorAndKeepsInputIntact() {
        List<Product> input = sample();
        List<Product> byPriceDesc = ProductOperations.sorted(input, ProductComparators.PRICE_DESC_THEN_NAME);
        assertEquals(List.of(p40, p30, p20, p10), byPriceDesc);
        assertEquals(List.of(p30, p10, p40, p20), input);
    }

    @Test
    void sortedRejectsNullComparator() {
        assertThrows(NullPointerException.class, () -> ProductOperations.sorted(sample(), null));
    }

    // ----- wartości null -----

    @Test
    @DisplayName("null w kolekcji jest pomijany we wszystkich operacjach")
    void nullElementsAreIgnored() {
        List<Product> withNulls = Arrays.asList(null, p30, null, p10, p20, null);

        assertSame(p10, ProductOperations.findCheapest(withNulls).orElseThrow());
        assertSame(p30, ProductOperations.findMostExpensive(withNulls).orElseThrow());
        assertEquals(List.of(p10, p20), ProductOperations.findNCheapest(withNulls, 2));
        assertEquals(List.of(p30, p20), ProductOperations.findNMostExpensive(withNulls, 2));
        assertEquals(60.0, ProductOperations.totalPrice(withNulls), 0.0001);
        assertEquals(List.of(p30, p20, p10),
                ProductOperations.sorted(withNulls, ProductComparators.PRICE_DESC_THEN_NAME));
    }

    @Test
    void collectionContainingOnlyNullsBehavesLikeEmpty() {
        List<Product> onlyNulls = Arrays.asList(null, null);
        assertEquals(Optional.empty(), ProductOperations.findCheapest(onlyNulls));
        assertEquals(0.0, ProductOperations.totalPrice(onlyNulls), 0.0);
        assertTrue(ProductOperations.sorted(onlyNulls, ProductComparators.NAME_ASC).isEmpty());
    }

    @Test
    void nullCollectionIsRejected() {
        assertThrows(NullPointerException.class, () -> ProductOperations.findCheapest(null));
        assertThrows(NullPointerException.class, () -> ProductOperations.findMostExpensive(null));
        assertThrows(NullPointerException.class, () -> ProductOperations.findNCheapest(null, 1));
        assertThrows(NullPointerException.class, () -> ProductOperations.findNMostExpensive(null, 1));
        assertThrows(NullPointerException.class, () -> ProductOperations.totalPrice(null));
        assertThrows(NullPointerException.class,
                () -> ProductOperations.sorted(null, ProductComparators.NAME_ASC));
    }

    @Test
    void worksWithAnyCollectionAndWithWrappedArray() {
        assertSame(p10, ProductOperations.findCheapest(Set.of(p10, p20)).orElseThrow());
        assertSame(p10, ProductOperations.findCheapest(Arrays.asList(new Product[] {p20, p10})).orElseThrow());
        assertTrue(ProductOperations.sorted(Collections.emptySet(), ProductComparators.NAME_ASC).isEmpty());
    }
}
