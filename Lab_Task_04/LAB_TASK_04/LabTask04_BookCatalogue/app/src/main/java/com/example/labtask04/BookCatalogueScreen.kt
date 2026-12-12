package com.example.labtask04

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.labtask04.ui.theme.LabTask04Theme

/* -------------------------------------------------------------------------
 * 1. DATA
 * ---------------------------------------------------------------------- */

/** Immutable model of a single book. */
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val category: String,
    val year: Int
)

/** The twelve sample books, in the exact order given in the lab sheet. */
val sampleBooks: List<Book> = listOf(
    Book(1, "Kotlin Basics", "Sara Malik", "Programming", 2021),
    Book(2, "Database Design", "Omar Farooq", "Databases", 2019),
    Book(3, "Network Fundamentals", "Hina Aslam", "Networks", 2020),
    Book(4, "Android with Compose", "Danish Ali", "Programming", 2024),
    Book(5, "SQL in Practice", "Sana Javed", "Databases", 2022),
    Book(6, "Clean Code Habits", "Kamran Shah", "Programming", 2018),
    Book(7, "Routing and Switching", "Ayesha Khan", "Networks", 2017),
    Book(8, "Data Structures", "Imran Haider", "Programming", 2020),
    Book(9, "NoSQL Databases", "Rabia Noor", "Databases", 2023),
    Book(10, "Wireless Networks", "Faisal Iqbal", "Networks", 2021),
    Book(11, "Algorithms Explained", "Nadia Rehman", "Programming", 2022),
    Book(12, "Query Optimisation", "Tariq Mehmood", "Databases", 2024)
)

/** Category chips (R3). [label] is compared with [Book.category]. */
enum class CategoryFilter(val label: String) {
    All("All"),
    Programming("Programming"),
    Databases("Databases"),
    Networks("Networks")
}

/** Sort control options (R4). */
enum class SortOrder(val label: String) {
    TitleAZ("Title A to Z"),
    NewestFirst("Newest first")
}

/* -------------------------------------------------------------------------
 * 2. PURE LOGIC (derives the visible list - never stored as state)
 * ---------------------------------------------------------------------- */

/**
 * Derives the list shown on screen from the source list and the current
 * search / category / sort state.
 *
 * R2: substring match on title OR author, ignoring case and outer spaces.
 * R3: category filter combined with the search (logical AND).
 * R4: Title A to Z (default) or Newest first; same-year books in title order.
 */
fun visibleBooks(
    books: List<Book>,
    query: String,
    category: CategoryFilter,
    sortOrder: SortOrder
): List<Book> {
    val needle = query.trim()
    val comparator: Comparator<Book> = when (sortOrder) {
        SortOrder.TitleAZ -> compareBy<Book> { it.title.lowercase() }
        SortOrder.NewestFirst -> compareByDescending<Book> { it.year }
            .thenBy { it.title.lowercase() }
    }
    return books
        .filter { book ->
            val categoryMatches =
                category == CategoryFilter.All || book.category == category.label
            val searchMatches = needle.isEmpty() ||
                book.title.contains(needle, ignoreCase = true) ||
                book.author.contains(needle, ignoreCase = true)
            categoryMatches && searchMatches
        }
        .sortedWith(comparator)
}

/** Adds the id if absent, removes it if present. */
private fun Set<Int>.toggled(id: Int): Set<Int> = if (id in this) this - id else this + id

/** Lets a Set<Int> of book ids survive rotation / process recreation. */
private val idSetSaver = listSaver<Set<Int>, Int>(
    save = { it.toList() },
    restore = { it.toSet() }
)

/* -------------------------------------------------------------------------
 * 3. SCREEN (owns and hoists all state)
 * ---------------------------------------------------------------------- */

@Composable
fun BookCatalogueScreen(
    modifier: Modifier = Modifier,
    books: List<Book> = sampleBooks
) {
    // Hoisted state - rememberSaveable keeps every value across rotation.
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(CategoryFilter.All) }
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.TitleAZ) }
    var readingList by rememberSaveable(stateSaver = idSetSaver) {
        mutableStateOf(emptySet<Int>()) // stored as book ids (R5)
    }
    var expandedIds by rememberSaveable(stateSaver = idSetSaver) {
        mutableStateOf(emptySet<Int>()) // expanded cards tracked by book id (R8)
    }

    // Derived, not stored: recomputed whenever one of its inputs changes.
    val shown = remember(books, query, category, sortOrder) {
        visibleBooks(books, query, category, sortOrder)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Book Catalogue",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search title or author") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        // R3 - category chips
        Row(
            modifier = Modifier
                .padding(top = 8.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryFilter.entries.forEach { option ->
                FilterChip(
                    selected = category == option,
                    onClick = { category = option },
                    label = { Text(option.label) }
                )
            }
        }

        // R4 - sort control
        Text(
            text = "Sort by",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(top = 8.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SortOrder.entries.forEach { option ->
                FilterChip(
                    selected = sortOrder == option,
                    onClick = { sortOrder = option },
                    label = { Text(option.label) }
                )
            }
        }

        // R6 - result line
        Text(
            text = "Showing ${shown.size} of ${books.size} \u00B7 Reading list: ${readingList.size}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        if (shown.isEmpty()) {
            // R7 - empty state; Clear filters resets ONLY search and category.
            EmptyState(
                onClearFilters = {
                    query = ""
                    category = CategoryFilter.All
                }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // R8 - every item is keyed by its book id.
                items(items = shown, key = { it.id }) { book ->
                    BookCard(
                        book = book,
                        expanded = book.id in expandedIds,
                        inReadingList = book.id in readingList,
                        onCardClick = { expandedIds = expandedIds.toggled(book.id) },
                        onReadingListToggle = { readingList = readingList.toggled(book.id) }
                    )
                }
            }
        }
    }
}

/* -------------------------------------------------------------------------
 * 4. STATELESS UI PIECES
 * ---------------------------------------------------------------------- */

/** R1 - stateless card: receives data, reports taps, owns no state. */
@Composable
fun BookCard(
    book: Book,
    expanded: Boolean,
    inReadingList: Boolean,
    onCardClick: () -> Unit,
    onReadingListToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = book.author, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = book.category,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            if (expanded) {
                Text(
                    text = "Year: ${book.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    text = "Book ID: ${book.id}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (inReadingList) "In reading list" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                // R5 - Add / Remove toggle
                if (inReadingList) {
                    OutlinedButton(onClick = onReadingListToggle) { Text("Remove") }
                } else {
                    Button(onClick = onReadingListToggle) { Text("Add") }
                }
            }
        }
    }
}

/** R7 - message plus a Clear filters button. */
@Composable
fun EmptyState(onClearFilters: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "No books match your search.",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Try a different search or category.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Button(onClick = onClearFilters) { Text("Clear filters") }
    }
}

@Preview(showBackground = true)
@Composable
private fun BookCatalogueScreenPreview() {
    LabTask04Theme { BookCatalogueScreen() }
}
