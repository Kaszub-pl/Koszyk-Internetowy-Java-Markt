# JavaMarkt - Koszyk Internetowy

Moduł koszyka zakupowego z elastycznym mechanizmem promocji (Java 17+, Maven, JUnit 5).

## Uruchomienie testów

```bash
mvn test
```

## Struktura

```
src/main/java/pl/javamarkt/cart/
├── ShoppingCart.java                 koszyk (Etap II: List<Product>)
├── model/       Product, Money       produkt niemutowalny, zaokrąglanie kwot
├── sorting/     ProductComparators   komparatory (DIP: Comparator)
├── operations/  ProductOperations    ekstrema, n najtańszych/najdroższych, sumy, sortowanie
├── promotion/   Promotion (Strategy) + 4 promocje + DefaultPromotions
└── stage1/      ArrayProductOperations   Etap I (Product[])
src/test/java/...                     testy JUnit 5 (84 testy)
docs/class-diagram.md / .puml         diagram klas UML (Mermaid / PlantUML)
DECISIONS.md                          uzasadnienie wzorca, immutability, doprecyzowania reguł
```

## Przykład użycia

```java
ShoppingCart cart = new ShoppingCart();
cart.add(new Product("A", "Aparat", 200));
cart.add(new Product("B", "Bateria", 150));
cart.add(new Product("C", "Cooler", 100));

cart.addPromotions(DefaultPromotions.standard());   // 2+1, rabat 5% > 300 zł, kubek > 200 zł
cart.addPromotion(DefaultPromotions.coupon("A"));   // opcjonalny kupon 30% na produkt "A"

double total = cart.getTotal();                      // wartość po promocjach
List<Product> sorted = cart.getSortedProducts();     // cena malejąco, potem nazwa
cart.setSortOrder(ProductComparators.NAME_ASC);      // zmiana sortowania w locie
```

Nowa promocja bez modyfikacji istniejącego kodu:

```java
cart.addPromotion(products -> products.stream()
        .map(p -> p.withDiscountPrice(p.getDiscountPrice() / 2))
        .toList());
```

Zadanie dodatkowe (+3 pkt, optymalizacja kolejności promocji) nie zostało zrealizowane.
