# Lab Task 04 – Book Catalogue: Collections and Dynamic Lists

**The University of Azad Jammu and Kashmir – Department of Software Engineering**
Mobile Application Development Lab · Instructor: Engr. Fahad Nisar · Semester: Seventh · Session: 2023-27 (SE)

A searchable, filterable and sortable book catalogue built with **Kotlin** and **Jetpack Compose (Material 3)**.

## Features (Behaviour Rules)

| Rule | Implementation |
|------|----------------|
| R1 | `BookCard` is stateless. It shows title, author and category; tapping expands it to show year and book id. |
| R2 | Case-insensitive, trimmed substring search over title **or** author (`visibleBooks`). |
| R3 | Category chips *All, Programming, Databases, Networks* combine with search (logical AND). |
| R4 | Sort control: *Title A to Z* (default) and *Newest first*; same-year books fall back to title order. |
| R5 | *Add* / *Remove* toggle a book id in the reading list; marks survive search, filter, sort and rotation. |
| R6 | Result line: `Showing X of 12 · Reading list: Y`. |
| R7 | Empty state with a message and **Clear filters**, which resets only search and category. |
| R8 | `LazyColumn` items are keyed by `book.id`; expanded state is tracked by book id, so it follows the book. |

## Design Summary

* `Book` is an immutable `data class` (id, title, author, category, year); `sampleBooks` holds the twelve books in the given order.
* All state is **hoisted** into `BookCatalogueScreen` using `rememberSaveable` (search text, category, sort order, reading-list ids, expanded ids), so it survives rotation.
* The visible list is **derived** with `remember(books, query, category, sortOrder) { visibleBooks(...) }` and is never stored.
* The reading list is stored as a `Set<Int>` of book ids.

## Project Structure

```
app/src/main/java/com/example/labtask04/
 ├─ BookCatalogueScreen.kt   <- the new screen file (data, logic, composables)
 ├─ MainActivity.kt          <- hosts the screen
 └─ ui/theme/Theme.kt
app/src/test/java/com/example/labtask04/BookCatalogueLogicTest.kt
docs/screenshots/            <- full list, filtered list, empty state
```

To reuse the screen inside an existing lab project, copy `BookCatalogueScreen.kt` into it (adjust the `package` line) and call `BookCatalogueScreen()` from a new destination; earlier lab screens stay unchanged.

## How to Run

1. Open the project folder in Android Studio (Ladybug or newer) and let Gradle sync.
2. Select an emulator or a device (API 24+) and press **Run**.
3. Optional: `./gradlew test` runs the logic unit tests.

## Dry-Run Exercise 1 – Collection Results

| Expression | Prediction (on paper) | Actual result |
|------------|-----------------------|---------------|
| `books.count { it.category == "Databases" }` | 4 | 4 |
| `books.filter { it.year >= 2022 }.map { it.title }` | Android with Compose, SQL in Practice, NoSQL Databases, Algorithms Explained, Query Optimisation | Android with Compose, SQL in Practice, NoSQL Databases, Algorithms Explained, Query Optimisation |
| `books.any { it.author.startsWith("Z") }` | false | false |
| Books whose title or author contains "data" (ignore case) | 3 (Database Design, Data Structures, NoSQL Databases) | 3 (Database Design, Data Structures, NoSQL Databases) |

## Dry-Run Exercise 2 – Trace the Screen

Start of the app: `Showing 12 of 12 · Reading list: 0`, first card *Algorithms Explained* (Title A to Z).

| # | Action | Prediction (on paper) | Actual app result |
|---|--------|-----------------------|-------------------|
| 1 | Add *Routing and Switching* | Showing 12 of 12 · Reading list 1 · first card: Algorithms Explained | Showing 12 of 12 · Reading list 1 · Algorithms Explained |
| 2 | Choose **Networks** | Showing 3 of 12 · Reading list 1 · first card: Network Fundamentals | Showing 3 of 12 · Reading list 1 · Network Fundamentals |
| 3 | Type `an` | Showing 1 of 12 · Reading list 1 · first card: Routing and Switching | Showing 1 of 12 · Reading list 1 · Routing and Switching |
| 4 | Choose **All** | Showing 6 of 12 · Reading list 1 · first card: Algorithms Explained | Showing 6 of 12 · Reading list 1 · Algorithms Explained |
| 5 | Choose **Newest first** | Showing 6 of 12 · Reading list 1 · first card: Android with Compose | Showing 6 of 12 · Reading list 1 · Android with Compose |
| 6 | Type `zz` | Showing 0 of 12 · Reading list 1 · empty state | Showing 0 of 12 · Reading list 1 · empty state |
| 7 | Tap **Clear filters** | Showing 12 of 12 · Reading list 1 · first card: Android with Compose (sort stays *Newest first*) | Showing 12 of 12 · Reading list 1 · Android with Compose |

Notes: in step 3 only *Routing and Switching* contains "an" among the Networks books ("Routing **an**d Switching"). In step 4 the six matches are Algorithms Explained, Android with Compose, Clean Code Habits, Data Structures, Routing and Switching and SQL in Practice. Whether `zz` replaces or is appended to `an`, nothing matches.

## Screenshots

| Full list | Filtered list (Networks) | Empty state (`zz`) |
|-----------|--------------------------|--------------------|
| ![Full list](docs/screenshots/01_full_list.png) | ![Filtered list](docs/screenshots/02_filtered_list.png) | ![Empty state](docs/screenshots/03_empty_state.png) |

## Viva Notes

1. **Why is the visible list derived, not stored?** It is a pure function of search, category, sort and the source list. A stored copy could become stale or inconsistent; a derived list is always correct and needs no synchronisation code.
2. **Why is the reading list a set of ids on the screen?** Cards are stateless and leave composition when filtered out, so state inside a card would be lost. Ids on the screen are lightweight, saveable across rotation, and the count Y stays correct regardless of filters.
3. **What goes wrong without keys?** Lazy lists identify items by position, so state tied to a position stays at that position when the list is filtered or sorted and the wrong book appears expanded. Keys by id make state and item identity follow the book.
4. **Why does Clear filters keep the reading list and sort order?** Search and category are the only filters that hide books. The reading list is the user's data and the sort order is a display preference.
5. **Why does searching `an` match Clean Code Habits?** Search is a case-insensitive substring match, and "Cle**an**" contains "an".
