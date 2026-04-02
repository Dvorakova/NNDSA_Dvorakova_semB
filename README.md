# Parkovací dům - Správa obsazenosti (Treap)

Tento projekt je desktopová aplikace v Javě pro evidenci obsazených parkovacích míst v parkovacím domě. Projekt vznikl jako semestrální práce do předmětu Datové struktury a algoritmy.

Hlavním technickým prvkem tohoto projektu je kompletně vlastní implementace datové struktury Treap (kombinace binárního vyhledávacího stromu a haldy) , nad kterou je vytvořena aplikační vrstva pro správu parkovacích podlaží.

## Hlavní funkce

* **Vlastní datová struktura Treap:** Plnohodnotná implementace Treapu s automatickým vyvažováním pomocí levých a pravých rotací při vkládání a mazání uzlů.
* **Evidence parkovacích míst:** Aplikace umožňuje obsazení konkrétního místa (s uložením informací o vozidle, např. SPZ) a jeho uvolnění.
* **Inteligentní hledání volného místa:** Algoritmus pro nalezení nejbližšího volného stání k požadovanému číslu. Využívá operace *předchůdce* a *následníka* v Treapu k nalezení souvislého bloku obsazených míst a určení nejbližší alternativy.
* **Grafické uživatelské rozhraní (GUI):** Interaktivní rozhraní postavené na Java Swing. Poskytuje přehlednou barevnou vizualizaci zvoleného podlaží (volná vs. obsazená místa) a logování operací.
* **Import dat:** Možnost počátečního načtení testovacích dat a stavu parkovacího domu ze souboru.

## Použité technologie

* **Jazyk:** Java
* * **UI Framework:** Java Swing
* **Architektura:** Objektově orientovaný návrh striktně oddělující datovou strukturu (Treap) od aplikační logiky (Parkovací dům / Podlaží).
