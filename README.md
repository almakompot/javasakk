# Java Sakk Játék

Egy egyszerű sakkp Java nyelven, Swing grafikus felülettel.

## Projekt Szerkezete

A projekt az MVC (Model-View-Controller) tervezési mintát követi:

- **src/chess/model**: A játék logikáját és adatszerkezeteit tartalmazza
  - `Game`: Kezeli a játékállapotot, a köröket, a szabályok ellenőrzését (sakk, matt, patt)
  - `Board`: A sakktábla reprezentációja és a bábuk elhelyezkedése
  - `Piece` és alosztályai (King, Queen, Rook, Bishop, Knight, Pawn): A bábuk mozgási szabályait definiálják
- **src/chess/view**: A grafikus felhasználói felület (GUI) elemei
  - `ChessFrame`: Az alkalmazás főablaka
  - `BoardPanel`: Kirajzolja a sakktáblát és kezeli a felhasználói bevitelt (kattintások)
  - `HistoryPanel`: Megjeleníti a lépések történetét
- **src/chess/controller**:
  - `GameController`: Összeköti a modellt és a nézetet, vezérli a játékmenetet
- **src/chess/util**: Segédosztályok
  - `GameStorage`: A játékállás mentéséért és betöltéséért felelős (szerializáció)
  - `Settings`: Beállítások kezelése

## Funkciók

- **Teljes sakk szabályrendszer**:
  - Szabályos bábmozgások
  - Sakk (Check), Matt (Checkmate) és Patt (Stalemate) felismerése
  - Speciális lépések: Sáncolás (Castling) és Menet közbeni ütés (En Passant)
- **Játékmenet**:
  - Körökre osztott játék (Fehér és Fekete)
  - Lépésvalidáció (nem lehet sakkba lépni, stb.)
- **Kényelmi funkciók**:
  - **Lépéselőzmények**: A jobb oldali panelen követhető a játék menete
  - **Mentés és Betöltés**: A játékállás bármikor elmenthető és visszatölthető
  - **Automatikus mentés**: A játék végén (matt vagy patt esetén) a program automatikusan elmenti az eredményt a `games` mappába
  - **Tábla forgatása**: Beállítható, hogy a tábla automatikusan megforduljon az aktuális játékos szemszögébe ("Beállítások" menü)

## Futtatás

A forráskód lefordítása és a `GameController` futtatása szükséges.

Parancssorból (a projekt gyökérkönyvtárából):

```bash
# Fordítás
javac -encoding UTF-8 -d bin src/chess/**/*.java

# Futtatás
java -cp bin chess.controller.GameController
```

*(Megjegyzés: A parancsok környezettől függően eltérhetnek, győződj meg róla, hogy a Java JDK telepítve van.)*

## Tesztelés

A projekt átfogó *JUnit 4* teszteket tartalmaz a `src/test` könyvtárban, amelyek a játék logikáját, a szabályrendszert és a speciális eseteket ellenőrzik.

A tesztek futtatásához szükséges könyvtárak megtalálhatók a `lib` mappában:
- `junit-4.13.2.jar`
- `hamcrest-core-1.3.jar`

### Tesztek futtatása parancssorból

```bash
# 1. Fordítsuk le a teszteket (és a forráskódot, ha még nincs)
javac -encoding UTF-8 -cp "lib/junit-4.13.2.jar;src" -d bin src/test/*.java src/chess/**/*.java

# 2. Futtassuk a teszteket (pl. a ChessTests osztályt)
java -cp "lib/junit-4.13.2.jar;lib/hamcrest-core-1.3.jar;bin" org.junit.runner.JUnitCore test.ChessTests
```

### Fontosabb tesztesetek
- **ChessTests**: Általános egységtesztek (tábla, alapvető lépések)
- **CastlingTest**: Sáncolás szabályainak ellenőrzése
- **PieceMovementTest**: Egyedi bábuk mozgásának részletes tesztelése
- **SpecialRulesTest**: En Passant és egyéb speciális szabályok
- **GameFlowTest**: Játékmenet, körök váltása
## UML Diagram

![UML Diagram](uml_foto.png)