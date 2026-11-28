# DECISIONS.md - decyzje projektowe (JavaMarkt, koszyk internetowy)

## 1. Wybór wzorca: Strategy (a nie Command)

**Wybrany wzorzec: Strategy** - interfejs `Promotion`, a każda reguła to osobna klasa
(`OrderValueDiscountPromotion`, `CheapestFreePromotion`, `FreeGiftPromotion`, `ProductCouponPromotion`).

Uzasadnienie:

* Promocje wpływają na **sposób wyliczania końcowej ceny koszyka** i mają być **wymienne w czasie działania programu** -
  to dokładnie opis wzorca Strategy podany w treści zadania.
* `ShoppingCart` zna wyłącznie interfejs `Promotion` (DIP). Nowy rodzaj rabatu to nowa klasa (albo nawet lambda,
  bo `Promotion` jest interfejsem funkcyjnym) - **żadna istniejąca klasa nie jest modyfikowana** (OCP).
  Test `newPromotionCanBeAddedWithoutModifyingExistingCode` to pokazuje.
* Każda promocja ma jedną odpowiedzialność (SRP), więc można ją testować osobno (`PromotionsTest`).

**Dlaczego nie Command?** Command ma sens, gdy potrzebne jest cofanie (undo) lub kolejkowanie operacji. Wymaganie
"promocje mogą być wycofywane" zostało rozwiązane prościej: koszyk trzyma **oryginalne produkty + listę aktywnych
promocji**, a ceny promocyjne zawsze wylicza od zera (`getEffectiveProducts()`). Dzięki temu `removePromotion(...)`
daje poprawny wynik bez przechowywania historii zmian i bez obiektów poleceń. Gdyby w przyszłości pojawił się
wymóg "cofnij ostatnią operację na koszyku" lub kolejka operacji, Command można dołożyć jako warstwę nad
`ShoppingCart`, nie zmieniając strategii.

## 2. Product: klasa niemutowalna (immutable)

* Wszystkie pola są `final`, brak setterów; "zmiana" ceny promocyjnej to `withDiscountPrice(...)`, które zwraca nowy obiekt.
* Powody: (a) obiekt można bezpiecznie współdzielić między koszykiem, promocjami i wynikami zapytań bez kopii
  obronnych; (b) promocje nie mają skutków ubocznych - nie psują danych wejściowych, więc można je przeliczać wielokrotnie
  i w różnej kolejności; (c) bezpieczne użycie jako element kolekcji i w wielu wątkach; (d) inwarianty (`price >= 0`,
  `discountPrice <= price`, kod/nazwa niepuste) są sprawdzane raz, w konstruktorze, i nie da się ich później złamać.
* Koszt: tworzenie nowych obiektów przy każdej promocji - w tej skali pomijalny.
* `equals/hashCode` opierają się wyłącznie na unikalnym `code`.
* `Comparable<Product>` (cena malejąco, potem nazwa) jest **niespójne z equals** - to świadomy, opisany w Javadoc kompromis
  (inne porządki dostarczają komparatory).

## 3. Sortowanie i DIP

* Naturalne uporządkowanie (`Comparable`): cena malejąco, potem nazwa alfabetycznie (bez rozróżniania wielkości liter).
* `ShoppingCart` zależy od abstrakcji `Comparator<Product>`, nie od konkretnego kryterium. Kryterium zmienia się w
  trakcie działania metodą `setSortOrder(...)` (gotowe komparatory w `ProductComparators`, albo własna lambda).

## 4. Etap I -> Etap II (Product[] -> List<Product>)

* Etap I zachowany w `stage1/ArrayProductOperations` (tablice, ręczne pętle). Etap II to `ProductOperations` i `ShoppingCart`.
* Co zmieniła refaktoryzacja:
  * **Sygnatury oparte o interfejs `Collection<Product>`** - ten sam kod działa dla `List`, `Set` i tablicy opakowanej w
    `Arrays.asList(...)`. Zależność od konkretnej struktury danych została tylko w jednym miejscu (`ShoppingCart.items`).
  * Znika ręczne kopiowanie tablic przy dodawaniu/usuwaniu, a wyszukiwanie ekstremów zwraca `Optional<Product>` zamiast `null`.
  * Zmiana wewnętrznej struktury danych **nie wpływa** na kod korzystający z `ProductOperations` i `ShoppingCart`
    (to właśnie "Program to an interface" oraz OCP): wewnątrz koszyka można podmienić `ArrayList` na `LinkedList`
    bez zmian poza jedną linią.
  * Zamiast klasy-zbioru funkcji statycznych dla tablic mamy koszyk z zachowaniem (promocje, sortowanie).

## 5. Reguły szczegółowe promocji (doprecyzowania treści zadania)

| Kwestia | Decyzja |
|---|---|
| Próg "przekracza 300 zł / 200 zł" | Ostra nierówność (`>`): dokładnie 300,00 zł **nie** daje rabatu, 300,01 zł daje. |
| Od czego liczone są progi | Od **aktualnej** wartości koszyka (suma `discountPrice` po wcześniejszych promocjach w łańcuchu). |
| Kolejność promocji | Promocje stosowane są w kolejności rejestracji. Kolejność ma wpływ na wynik (test `promotionOrderMatters_...`). Domyślny zestaw: 2+1 -> rabat wartościowy -> gratis. Znalezienie najlepszej kolejności to zadanie dodatkowe (+3 pkt) i **nie zostało zrealizowane**. |
| 2+1 | Do progu "co najmniej 3 produkty" liczą się tylko produkty o cenie > 0 (gratis nie zużywa promocji). Gratis dostaje 1 produkt (najtańszy; przy remisie pierwszy na liście). |
| Gratis rzeczowy | Kubek `GIFT-MUG` za 0 zł; dodawany co najwyżej raz (idempotencja); nie trafia do pustego koszyka. |
| Kupon 30% | "Jednorazowy" = obniża cenę jednej sztuki (pierwszej o wskazanym kodzie). Brak produktu o tym kodzie = brak efektu. |
| Rabat 5% | Naliczany na każdy produkt osobno i zaokrąglany do groszy (może dać różnicę rzędu 1 grosza względem 5% sumy). |
| Zaokrąglanie | Jedno miejsce: `Money.round` (HALF_UP, 2 miejsca). `double` zgodnie z treścią zadania - w produkcji `BigDecimal` / grosze w `long`. |

## 6. Sytuacje brzegowe

* **Pusty koszyk**: suma 0.0; `findCheapest/findMostExpensive` zwracają `Optional.empty()`; `findN...` pustą listę;
  promocje nie robią nic (i nie dodają gratisu).
* **Cena 0.0**: dozwolona; produkt może być najtańszy; nie liczy się do progu 2+1; rabaty procentowe zostawiają 0.0.
* **`null` w kolekcji**: operacje w `ProductOperations` / `ArrayProductOperations` **pomijają** elementy `null`.
  `ShoppingCart` jest bardziej rygorystyczny - **odrzuca** `null` (`NullPointerException`), więc do promocji nigdy nie
  trafia `null` (`addAll` jest atomowe: przy `null` w środku nie dodaje nic). Przekazanie `null` zamiast kolekcji
  to błąd programisty -> `NullPointerException`.
* **`n` w "n najtańszych/najdroższych"**: `n < 0` -> `IllegalArgumentException`; `n = 0` -> pusta lista;
  `n > rozmiar` -> wszystkie produkty.
* Błędnie napisana promocja (zwraca `null` lub `null` w liście) jest wykrywana przez koszyk.
