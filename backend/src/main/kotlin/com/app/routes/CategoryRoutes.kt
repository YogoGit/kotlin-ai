package com.app.routes

import com.app.models.CategoriesResponse
import com.app.models.ErrorResponse
import com.app.models.Expenses
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.categoryRoutes() {
    routing {
        get("/api/categories") {
            try {
                val categories = transaction {
                    Expenses.selectAll()
                        .map { it[Expenses.category] }
                        .distinct()
                        .sorted()
                }
                call.respond(HttpStatusCode.OK, CategoriesResponse(categories = categories))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Unexpected server error: ${e.message}"))
            }
        }
    }
}
