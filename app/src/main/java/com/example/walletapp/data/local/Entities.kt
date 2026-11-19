package com.example.walletapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val category: String,
    val amountCents: Long,
    val type: String,
    val timestamp: Long,
    val avatarUrl: String? = null,
    val method: String = "Wallet Balance",
    val status: String = "Completed"
) {
    companion object {
        const val TYPE_SENT = "SENT"
        const val TYPE_RECEIVED = "RECEIVED"
    }
}

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val holderName: String,
    val last4: String,
    val expiry: String,
    val network: String,
    val themeIndex: Int,
    val monthlyLimitCents: Long
)

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val email: String,
    val phone: String,
    val avatarUrl: String,
    val memberSince: String,
    val city: String
)
