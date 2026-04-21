package com.app.routes

import com.app.models.CategorySummary
import com.app.models.ErrorResponse
import com.app.models.Expenses
import com.app.models.SummaryResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.andWhere

fun Application.summaryRoutes() {
    routing {
        get("/api/summary") {
            try {
                val month = call.request.queryParameters["month"]

                if (!month.isNullOrBlank()) {
                    val monthRegex = Regex("^\\d{4}-\\d{2}$")
                    if (!monthRegex.matches(month)) {
                        return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid month format, expected YYYY-MM"))
                    }
                }

                val expenses = transaction {
                    var query = Expenses.selectAll()
                    if (!month.isNullOrBlank()) {
                        query = query.andWhere { Expenses.date like "$month%" }
                    }
                    query.map { row ->
                        Pair(row[Expenses.category], row[Expenses.amount])
                    }
                }

                val total = expenses.sumOf { it.second }

                val byCategory = expenses
                    .groupBy { it.first }
                    .map { (cat, items) -> CategorySummary(category = cat, total = items.sumOf { it.second }) }
                    .sortedByDescending { it.total }

                val period = if (month.isNullOrBlank()) "all-time" else month

                call.respond(HttpStatusCode.OK, SummaryResponse(total = total, byCategory = byCategory, period = period))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Unexpected server error: ${e.message}"))
            }
        }
    }
}
