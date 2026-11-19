package com.example.walletapp.data.repo

import android.content.Context
import com.example.walletapp.data.local.CardEntity
import com.example.walletapp.data.local.ProfileEntity
import com.example.walletapp.data.local.SeedData
import com.example.walletapp.data.local.TransactionEntity
import com.example.walletapp.data.local.WalletDao
import com.example.walletapp.data.local.WalletDatabase
import kotlinx.coroutines.flow.Flow

class WalletRepository(private val dao: WalletDao) {

    fun observeAllTransactions(): Flow<List<TransactionEntity>> = dao.observeAllTransactions()
    fun observeSentTransactions(): Flow<List<TransactionEntity>> = dao.observeSentTransactions()
    fun observeReceivedTransactions(): Flow<List<TransactionEntity>> = dao.observeReceivedTransactions()
    fun observeTransactionsSince(since: Long): Flow<List<TransactionEntity>> =
        dao.observeTransactionsSince(since)

    fun observeTotalReceived(): Flow<Long> = dao.observeTotalReceived()
    fun observeTotalSent(): Flow<Long> = dao.observeTotalSent()
    fun observeTransactionCount(): Flow<Int> = dao.observeTransactionCount()
    fun observeCards(): Flow<List<CardEntity>> = dao.observeCards()
    fun observeProfile(): Flow<ProfileEntity?> = dao.observeProfile()

    suspend fun sendMoney(
        recipient: String,
        note: String,
        amountCents: Long,
        avatarUrl: String?
    ) {
        dao.insertTransaction(
            TransactionEntity(
                title = recipient,
                subtitle = note.ifBlank { "Sent money" },
                category = "Transfer",
                amountCents = amountCents,
                type = TransactionEntity.TYPE_SENT,
                timestamp = System.currentTimeMillis(),
                avatarUrl = avatarUrl,
                method = "Wallet Balance"
            )
        )
    }

    suspend fun ensureSeeded() {
        if (dao.transactionCount() == 0) {
            dao.insertProfile(SeedData.buildProfile())
            dao.insertCards(SeedData.buildCards())
            SeedData.buildTransactions(System.currentTimeMillis()).forEach {
                dao.insertTransaction(it)
            }
        }
    }

    companion object {
        @Volatile
        private var instance: WalletRepository? = null

        fun get(context: Context): WalletRepository =
            instance ?: synchronized(this) {
                instance ?: WalletRepository(WalletDatabase.get(context).walletDao())
                    .also { instance = it }
            }
    }
}
