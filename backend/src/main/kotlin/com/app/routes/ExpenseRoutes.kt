package com.app.routes

import com.app.models.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

fun Application.expenseRoutes() {
    routing {
        route("/api/expenses") {

            get {
                try {
                    val month = call.request.queryParameters["month"]
                    val category = call.request.queryParameters["category"]

                    val expenses = transaction {
                        var query = Expenses.selectAll()

                        if (!month.isNullOrBlank()) {
                            query = query.andWhere { Expenses.date like "$month%" }
                        }
                        if (!category.isNullOrBlank()) {
                            query = query.andWhere { Expenses.category eq category }
                        }

                        query.map { row ->
                            Expense(
                                id = row[Expenses.id].value,
                                title = row[Expenses.title],
                                amount = row[Expenses.amount],
                                category = row[Expenses.category],
                                date = row[Expenses.date],
                                notes = row[Expenses.notes],
                                createdAt = row[Expenses.createdAt],
                                updatedAt = row[Expenses.updatedAt]
                            )
                        }
                    }

                    val total = expenses.sumOf { it.amount }
                    call.respond(HttpStatusCode.OK, ExpenseListResponse(expenses = expenses, total = total))
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Unexpected server error: ${e.message}"))
                }
            }

            get("/{id}") {
                try {
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid id"))

                    val expense = transaction {
                        Expenses.selectAll().where { Expenses.id eq id }.map { row ->
                            Expense(
                                id = row[Expenses.id].value,
                                title = row[Expenses.title],
                                amount = row[Expenses.amount],
                                category = row[Expenses.category],
                                date = row[Expenses.date],
                                notes = row[Expenses.notes],
                                createdAt = row[Expenses.createdAt],
                                updatedAt = row[Expenses.updatedAt]
                            )
                        }.singleOrNull()
                    }

                    if (expense == null) {
                        call.respond(HttpStatusCode.NotFound, ErrorResponse("Expense not found"))
                    } else {
                        call.respond(HttpStatusCode.OK, expense)
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Unexpected server error: ${e.message}"))
                }
            }

            post {
                try {
                    val body = try {
                        call.receive<CreateExpense>()
                    } catch (e: Exception) {
                        return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid request body"))
                    }

                    if (body.title.isBlank()) {
                        return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("title is required"))
                    }
                    if (body.amount < 0) {
                        return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("amount must be positive"))
                    }
                    if (body.category.isBlank()) {
                        return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("category is required"))
                    }
                    if (body.date.isBlank()) {
                        return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("date is required"))
                    }

                    val now = LocalDateTime.now().toString()
                    val expense = transaction {
                        val stmt = Expenses.insert {
                            it[title] = body.title
                            it[amount] = body.amount
                            it[category] = body.category
                            it[date] = body.date
                            it[notes] = body.notes
                            it[createdAt] = now
                            it[updatedAt] = now
                        }
                        Expense(
                            id = stmt[Expenses.id].value,
                            title = body.title,
                            amount = body.amount,
                            category = body.category,
                            date = body.date,
                            notes = body.notes,
                            createdAt = now,
                            updatedAt = now
                        )
                    }

                    call.respond(HttpStatusCode.Created, expense)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Unexpected server error: ${e.message}"))
                }
            }

            put("/{id}") {
                try {
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid id"))

                    val body = try {
                        call.receive<UpdateExpense>()
                    } catch (e: Exception) {
                        return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid request body"))
                    }

                    if (body.title == null && body.amount == null && body.category == null && body.date == null && body.notes == null) {
                        return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("At least one field must be provided"))
                    }

                    if (body.amount != null && body.amount <= 0) {
                        return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("amount must be positive"))
                    }

                    val now = LocalDateTime.now().toString()
                    val expense = transaction {
                        val existing = Expenses.selectAll().where { Expenses.id eq id }.singleOrNull()
                            ?: return@transaction null

                        Expenses.update({ Expenses.id eq id }) {
                            if (body.title != null) it[title] = body.title
                            if (body.amount != null) it[amount] = body.amount
                            if (body.category != null) it[category] = body.category
                            if (body.date != null) it[date] = body.date
                            if (body.notes != null) it[notes] = body.notes
                            it[updatedAt] = now
                        }

                        Expenses.selectAll().where { Expenses.id eq id }.map { row ->
                            Expense(
                                id = row[Expenses.id].value,
                                title = row[Expenses.title],
                                amount = row[Expenses.amount],
                                category = row[Expenses.category],
                                date = row[Expenses.date],
                                notes = row[Expenses.notes],
                                createdAt = row[Expenses.createdAt],
                                updatedAt = row[Expenses.updatedAt]
                            )
                        }.singleOrNull()
                    }

                    if (expense == null) {
                        call.respond(HttpStatusCode.NotFound, ErrorResponse("Expense not found"))
                    } else {
                        call.respond(HttpStatusCode.OK, expense)
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Unexpected server error: ${e.message}"))
                }
            }

            delete("/{id}") {
                try {
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid id"))

                    val deleted = transaction {
                        val existing = Expenses.selectAll().where { Expenses.id eq id }.singleOrNull()
                        if (existing == null) return@transaction false
                        Expenses.deleteWhere { Expenses.id eq id }
                        true
                    }

                    if (!deleted) {
                        call.respond(HttpStatusCode.NotFound, ErrorResponse("Expense not found"))
                    } else {
                        call.respond(HttpStatusCode.NoContent)
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Unexpected server error: ${e.message}"))
                }
            }
        }
    }
}
