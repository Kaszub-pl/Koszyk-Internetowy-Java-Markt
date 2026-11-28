# Diagram klas UML (Mermaid)

Ten sam diagram w formacie PlantUML: `class-diagram.puml`. Diagram Mermaid renderuje się m.in. w GitHubie, GitLabie i VS Code.

```mermaid
classDiagram
    direction LR

    class Product {
        <<immutable>>
        -String code
        -String name
        -double price
        -double discountPrice
        +Product(code, name, price)
        +Product(code, name, price, discountPrice)
        +getCode() String
        +getName() String
        +getPrice() double
        +getDiscountPrice() double
        +withDiscountPrice(double) Product
        +withoutDiscount() Product
        +compareTo(Product) int
        +equals(Object) boolean
        +hashCode() int
    }

    class Comparable~Product~ {
        <<interface>>
        +compareTo(Product) int
    }

    class Comparator~Product~ {
        <<interface>>
        +compare(Product, Product) int
    }

    class ProductComparators {
        <<utility>>
        +PRICE_DESC_THEN_NAME$ Comparator
        +PRICE_ASC_THEN_NAME$ Comparator
        +DISCOUNT_PRICE_DESC_THEN_NAME$ Comparator
        +NAME_ASC$ Comparator
    }

    class Money {
        <<utility>>
        +round(double)$ double
        +percentOff(double, double)$ double
        +sum(Collection, ToDoubleFunction)$ double
    }

    class ProductOperations {
        <<utility>>
        +findCheapest(Collection)$ Optional
        +findMostExpensive(Collection)$ Optional
        +findNCheapest(Collection, int)$ List
        +findNMostExpensive(Collection, int)$ List
        +totalPrice(Collection)$ double
        +totalDiscountPrice(Collection)$ double
        +sorted(Collection, Comparator)$ List
    }

    class ArrayProductOperations {
        <<utility, Etap I>>
        +findCheapest(Product[])$ Product
        +findMostExpensive(Product[])$ Product
        +findNCheapest(Product[], int)$ Product[]
        +findNMostExpensive(Product[], int)$ Product[]
        +totalPrice(Product[])$ double
        +sorted(Product[], Comparator)$ Product[]
    }

    class ShoppingCart {
        -List~Product~ items
        -List~Promotion~ promotions
        -Comparator~Product~ sortOrder
        +add(Product)
        +addAll(Collection)
        +remove(Product) boolean
        +addPromotion(Promotion) boolean
        +removePromotion(Promotion) boolean
        +getEffectiveProducts() List
        +getSortedProducts() List
        +getBaseTotal() double
        +getTotal() double
        +getSavings() double
        +findCheapest() Optional
        +findNCheapest(int) List
        +setSortOrder(Comparator)
        +resetSortOrder()
    }

    class Promotion {
        <<interface, Strategy>>
        +apply(List~Product~) List~Product~
        +name() String
    }

    class OrderValueDiscountPromotion {
        -double threshold
        -double percent
    }
    class CheapestFreePromotion {
        -int minItems
    }
    class FreeGiftPromotion {
        -double threshold
        -Product gift
    }
    class ProductCouponPromotion {
        -String productCode
        -double percent
    }
    class DefaultPromotions {
        <<factory>>
        +standard()$ List~Promotion~
        +coupon(String)$ Promotion
    }

    Product ..|> Comparable~Product~
    ProductComparators ..> Comparator~Product~ : tworzy
    Product ..> ProductComparators : compareTo
    ShoppingCart o-- "*" Product : items
    ShoppingCart o-- "*" Promotion : promotions
    ShoppingCart --> Comparator~Product~ : sortOrder (DIP)
    ShoppingCart ..> ProductOperations : deleguje
    ShoppingCart ..> ProductComparators : domyślny porządek
    ProductOperations ..> Money
    ProductOperations ..> ProductComparators
    ArrayProductOperations ..> ProductComparators
    Promotion ..> Product : zwraca nowe
    OrderValueDiscountPromotion ..|> Promotion
    CheapestFreePromotion ..|> Promotion
    FreeGiftPromotion ..|> Promotion
    ProductCouponPromotion ..|> Promotion
    FreeGiftPromotion --> Product : gift
    DefaultPromotions ..> OrderValueDiscountPromotion
    DefaultPromotions ..> CheapestFreePromotion
    DefaultPromotions ..> FreeGiftPromotion
    DefaultPromotions ..> ProductCouponPromotion
    OrderValueDiscountPromotion ..> Money
    ProductCouponPromotion ..> Money
```

Nową promocję dodaje się przez implementację `Promotion` (może to być lambda) - bez zmian w `ShoppingCart` i pozostałych promocjach.
