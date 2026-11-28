package pl.javamarkt.cart;

import pl.javamarkt.cart.model.Money;
import pl.javamarkt.cart.model.Product;
import pl.javamarkt.cart.operations.ProductOperations;
import pl.javamarkt.cart.promotion.Promotion;
import pl.javamarkt.cart.sorting.ProductComparators;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ShoppingCart {

    private final List<Product> items = new ArrayList<>();
    private final List<Promotion> promotions = new ArrayList<>();
    private Comparator<Product> sortOrder = ProductComparators.PRICE_DESC_THEN_NAME;

    public ShoppingCart() {
    }

    public ShoppingCart(Collection<Product> initialProducts) {
        addAll(initialProducts);
    }


    public void add(Product product) {
        items.add(Objects.requireNonNull(product, "product"));
    }

    public void addAll(Collection<Product> products) {
        Objects.requireNonNull(products, "products");
        List<Product> checked = new ArrayList<>(products.size());
        for (Product product : products) {
            checked.add(Objects.requireNonNull(product, "koszyk nie przyjmuje produktów null"));
        }
        items.addAll(checked);
    }

    public boolean remove(Product product) {
        return items.remove(product);
    }

    public void clear() {
        items.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    public List<Product> getItems() {
        return Collections.unmodifiableList(items);
    }


    public boolean addPromotion(Promotion promotion) {
        Objects.requireNonNull(promotion, "promotion");
        if (promotions.contains(promotion)) {
            return false;
        }
        return promotions.add(promotion);
    }

    public void addPromotions(Collection<? extends Promotion> toAdd) {
        Objects.requireNonNull(toAdd, "promotions");
        toAdd.forEach(this::addPromotion);
    }

    public boolean removePromotion(Promotion promotion) {
        return promotions.remove(promotion);
    }

    public List<Promotion> getPromotions() {
        return Collections.unmodifiableList(promotions);
    }


    public List<Product> getEffectiveProducts() {
        List<Product> current = new ArrayList<>(items.size());
        for (Product product : items) {
            current.add(product.withoutDiscount());
        }
        if (current.isEmpty()) {
            return current;
        }
        for (Promotion promotion : promotions) {
            List<Product> result = promotion.apply(Collections.unmodifiableList(current));
            current = new ArrayList<>(Objects.requireNonNull(result,
                    () -> "promocja " + promotion.name() + " zwróciła null"));
            if (current.contains(null)) {
                throw new IllegalStateException("promocja " + promotion.name() + " zwróciła null w liście");
            }
        }
        return current;
    }

    public List<Product> getSortedProducts() {
        return ProductOperations.sorted(getEffectiveProducts(), sortOrder);
    }


    public double getBaseTotal() {
        return ProductOperations.totalPrice(items);
    }

    public double getTotal() {
        return ProductOperations.totalDiscountPrice(getEffectiveProducts());
    }

    public double getSavings() {
        return Money.round(getBaseTotal() - getTotal());
    }


    public Optional<Product> findCheapest() {
        return ProductOperations.findCheapest(items);
    }

    public Optional<Product> findMostExpensive() {
        return ProductOperations.findMostExpensive(items);
    }

    public List<Product> findNCheapest(int n) {
        return ProductOperations.findNCheapest(items, n);
    }

    public List<Product> findNMostExpensive(int n) {
        return ProductOperations.findNMostExpensive(items, n);
    }


    public void setSortOrder(Comparator<Product> sortOrder) {
        this.sortOrder = Objects.requireNonNull(sortOrder, "sortOrder");
    }

    public void resetSortOrder() {
        this.sortOrder = ProductComparators.PRICE_DESC_THEN_NAME;
    }

    public Comparator<Product> getSortOrder() {
        return sortOrder;
    }
}
