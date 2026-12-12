package com.example.labtask04

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Local unit tests for the pure filtering / sorting logic (run with ./gradlew test). */
class BookCatalogueLogicTest {

    private fun titles(
        query: String = "",
        category: CategoryFilter = CategoryFilter.All,
        sort: SortOrder = SortOrder.TitleAZ
    ) = visibleBooks(sampleBooks, query, category, sort).map { it.title }

    @Test
    fun sampleData_hasTwelveBooksInGivenOrder() {
        assertEquals(12, sampleBooks.size)
        assertEquals((1..12).toList(), sampleBooks.map { it.id })
    }

    @Test
    fun dryRun1_collectionResults() {
        assertEquals(4, sampleBooks.count { it.category == "Databases" })
        assertEquals(
            listOf(
                "Android with Compose", "SQL in Practice", "NoSQL Databases",
                "Algorithms Explained", "Query Optimisation"
            ),
            sampleBooks.filter { it.year >= 2022 }.map { it.title }
        )
        assertFalse(sampleBooks.any { it.author.startsWith("Z") })
        assertEquals(
            3,
            sampleBooks.count {
                it.title.contains("data", ignoreCase = true) ||
                    it.author.contains("data", ignoreCase = true)
            }
        )
    }

    @Test
    fun search_ignoresCaseAndOuterSpaces() {
        assertEquals(listOf("Kotlin Basics"), titles(query = "  KOTLIN "))
        assertEquals(listOf("Database Design"), titles(query = "omar"))
    }

    @Test
    fun search_an_matchesCleanCodeHabits() {
        assertTrue("Clean Code Habits" in titles(query = "an"))
    }

    @Test
    fun category_combinesWithSearch() {
        assertEquals(
            listOf("Routing and Switching"),
            titles(query = "an", category = CategoryFilter.Networks)
        )
    }

    @Test
    fun newestFirst_usesTitleOrderForSameYear() {
        val result = titles(sort = SortOrder.NewestFirst)
        assertEquals("Android with Compose", result[0]) // 2024
        assertEquals("Query Optimisation", result[1])   // 2024
    }

    @Test
    fun noMatch_returnsEmptyList() {
        assertTrue(titles(query = "zz").isEmpty())
    }
}
