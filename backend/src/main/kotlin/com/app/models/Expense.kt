package com.app.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.dao.id.IntIdTable

object Expenses : IntIdTable("expenses") {
    val title = varchar("title", 1024)
    val amount = double("amount")
    val category = varchar("category", 512)
    val date = varchar("date", 64)
    val notes = varchar("notes", 2048).nullable()
    val createdAt = varchar("created_at", 64)
    val updatedAt = varchar("updated_at", 64)
}

@Serializable
data class Expense(
    val id: Int,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String,
    val notes: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String
)

@Serializable
data class CreateExpense(
    val title: String,
    val amount: Double,
    val category: String,
    val date: String,
    val notes: String? = null
)

@Serializable
data class UpdateExpense(
    val title: String? = null,
    val amount: Double? = null,
    val category: String? = null,
    val date: String? = null,
    val notes: String? = null
)

@Serializable
data class ExpenseListResponse(
    val expenses: List<Expense>,
    val total: Double
)

@Serializable
data class CategorySummary(
    val category: String,
    val total: Double
)

@Serializable
data class SummaryResponse(
    val total: Double,
    @SerialName("by_category") val byCategory: List<CategorySummary>,
    val period: String
)

@Serializable
data class CategoriesResponse(
    val categories: List<String>
)

@Serializable
data class ErrorResponse(
    val error: String
)
