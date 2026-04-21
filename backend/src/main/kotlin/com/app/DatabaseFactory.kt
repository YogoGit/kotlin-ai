package com.app

import com.app.models.Expenses
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.io.File

object DatabaseFactory {
    fun init() {
        val dataDir = File("data")
        if (!dataDir.exists()) {
            dataDir.mkdirs()
        }

        Database.connect(
            url = "jdbc:sqlite:data/app.db",
            driver = "org.sqlite.JDBC"
        )

        transaction {
            SchemaUtils.createMissingTablesAndColumns(Expenses)

            val count = Expenses.selectAll().count()
            if (count == 0L) {
                val now = java.time.LocalDateTime.now().toString()
                Expenses.insert {
                    it[title] = "Grocery Shopping"
                    it[amount] = 85.50
                    it[category] = "Food"
                    it[date] = "2024-01-15"
                    it[notes] = "Weekly groceries"
                    it[createdAt] = now
                    it[updatedAt] = now
                }
                Expenses.insert {
                    it[title] = "Electric Bill"
                    it[amount] = 120.00
                    it[category] = "Utilities"
                    it[date] = "2024-01-20"
                    it[notes] = null
                    it[createdAt] = now
                    it[updatedAt] = now
                }
                Expenses.insert {
                    it[title] = "Netflix Subscription"
                    it[amount] = 15.99
                    it[category] = "Entertainment"
                    it[date] = "2024-01-05"
                    it[notes] = "Monthly subscription"
                    it[createdAt] = now
                    it[updatedAt] = now
                }
            }
        }
    }
}
