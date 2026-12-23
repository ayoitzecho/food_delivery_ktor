package com.codewithfk.services

import com.codewithfk.database.RevokedTokensTable
import com.codewithfk.database.UsersTable
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.SqlExpressionBuilder.less
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertIgnore
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.update
import java.util.*

object TokenService {
    /** Stops the server from accepting the token with this [jti], even though it hasn't expired. */
    suspend fun signOut(userId: UUID, jti: String, expiresAt: Date) = newSuspendedTransaction(Dispatchers.IO) {
        // Expired tokens are rejected anyway, so they don't need to stay in the table
        RevokedTokensTable.deleteWhere { RevokedTokensTable.expiresAt less System.currentTimeMillis() }
        RevokedTokensTable.insertIgnore {
            it[RevokedTokensTable.jti] = jti
            it[RevokedTokensTable.expiresAt] = expiresAt.time
        }
        // Stop push notifications for the account
        UsersTable.update({ UsersTable.id eq userId }) { it[fcmToken] = null }
        Unit
    }

    suspend fun isRevoked(jti: String): Boolean = newSuspendedTransaction(Dispatchers.IO) {
        !RevokedTokensTable.select { RevokedTokensTable.jti eq jti }.empty()
    }
}
