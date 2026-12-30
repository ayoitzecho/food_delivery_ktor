package com.codewithfk.database.migrations

import org.jetbrains.exposed.sql.Transaction

/**
 * Moves the prices from the old DOUBLE columns in dollars to the new integer columns in cents.
 *
 * The new columns must already exist. The old column is only dropped after all rows were converted,
 * so this can safely run again if it was interrupted, and does nothing once the column is gone.
 */
fun Transaction.convertPricesToCents() {
    moveToCents(table = "menu_items", dollars = "price", cents = "price_cents")
    moveToCents(table = "orders", dollars = "total_amount", cents = "total_amount_cents")
}

private fun Transaction.moveToCents(table: String, dollars: String, cents: String) {
    val hasOldColumn = exec(
        """
        SELECT COUNT(*)
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = '$table'
        AND COLUMN_NAME = '$dollars'
        """
    ) { it.next(); it.getInt(1) > 0 } ?: false
    if (!hasOldColumn) return

    exec("UPDATE $table SET $cents = ROUND($dollars * 100)")
    exec("ALTER TABLE $table DROP COLUMN $dollars")
    println("Converted $table.$dollars to cents in $table.$cents")
}
