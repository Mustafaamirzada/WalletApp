package com.example.walletapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.walletapp.data.local.CardEntity
import com.example.walletapp.data.local.ProfileEntity
import com.example.walletapp.data.local.SeedData
import com.example.walletapp.data.local.TransactionEntity
import com.example.walletapp.data.repo.WalletRepository
import com.example.walletapp.ui.components.ChartPoint
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DashboardViewModel(private val repo: WalletRepository) : ViewModel() {

    private val now = System.currentTimeMillis()
    private val dayMs = 24L * 60 * 60 * 1000

    val balance: StateFlow<Long> = combine(
        repo.observeTotalReceived(),
        repo.observeTotalSent()
    ) { received, sent -> received - sent }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val monthIncome: StateFlow<Long> = repo.observeTransactionsSince(startOfMonth())
        .map { list ->
            list.filter { it.type == TransactionEntity.TYPE_RECEIVED }
                .sumOf { it.amountCents }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val monthSpend: StateFlow<Long> = repo.observeTransactionsSince(startOfMonth())
        .map { list ->
            list.filter { it.type == TransactionEntity.TYPE_SENT }
                .sumOf { it.amountCents }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val txCount: StateFlow<Int> = repo.observeTransactionCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val transactions: StateFlow<List<TransactionEntity>> = repo.observeAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Daily spending for the last 7 days, used by the animated chart. */
    val weeklySpending: StateFlow<List<ChartPoint>> = repo.observeTransactionsSince(now - 6 * dayMs)
        .map { list ->
            val byDay = mutableListOf<ChartPoint>()
            for (i in 6 downTo 0) {
                val dayStart = startOfDay(now - i * dayMs)
                val dayEnd = dayStart + dayMs
                val spent = list.filter {
                    it.type == TransactionEntity.TYPE_SENT &&
                        it.timestamp in dayStart until dayEnd
                }.sumOf { it.amountCents }
                val label = SimpleDateFormat("EEE", Locale.US)
                    .format(java.util.Date(dayStart)).uppercase(Locale.US)
                byDay += ChartPoint(label, spent / 100f)
            }
            byDay
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Net balance trend for the big line chart (cumulative over last 7 days). */
    val netFlow: StateFlow<List<ChartPoint>> = repo.observeTransactionsSince(now - 6 * dayMs)
        .map { list ->
            val pts = mutableListOf<ChartPoint>()
            var running = 0f
            for (i in 6 downTo 0) {
                val dayStart = startOfDay(now - i * dayMs)
                val dayEnd = dayStart + dayMs
                val net = list.filter { it.timestamp in dayStart until dayEnd }
                    .sumOf {
                        if (it.type == TransactionEntity.TYPE_RECEIVED) it.amountCents
                        else -it.amountCents
                    }
                running += net / 100f
                val label = SimpleDateFormat("EEE", Locale.US)
                    .format(java.util.Date(dayStart)).uppercase(Locale.US)
                pts += ChartPoint(label, running)
            }
            // Rebase so the chart starts at 0 and shows relative movement
            val base = pts.first().value
            pts.map { ChartPoint(it.label, it.value - base) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Top spending categories this month with share-of-total. */
    val categoryBreakdown: StateFlow<List<Pair<String, Long>>> =
        repo.observeTransactionsSince(startOfMonth())
            .map { list ->
                list.filter { it.type == TransactionEntity.TYPE_SENT }
                    .groupBy { it.category }
                    .map { (cat, txs) -> cat to txs.sumOf { it.amountCents } }
                    .sortedByDescending { it.second }
                    .take(4)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val profile: StateFlow<ProfileEntity?> = repo.observeProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun startOfDay(ts: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = ts
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun startOfMonth(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}

class PaymentsViewModel(repo: WalletRepository) : ViewModel() {
    val sentTransactions: StateFlow<List<TransactionEntity>> = repo.observeSentTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalSent: StateFlow<Long> = repo.observeTotalSent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)
}

class ReceivedViewModel(repo: WalletRepository) : ViewModel() {
    val receivedTransactions: StateFlow<List<TransactionEntity>> = repo.observeReceivedTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalReceived: StateFlow<Long> = repo.observeTotalReceived()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)
}

class ProfileViewModel(repo: WalletRepository) : ViewModel() {
    val profile: StateFlow<ProfileEntity?> = repo.observeProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val balance: StateFlow<Long> = combine(
        repo.observeTotalReceived(),
        repo.observeTotalSent()
    ) { r, s -> r - s }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val txCount: StateFlow<Int> = repo.observeTransactionCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
}

class CardsViewModel(repo: WalletRepository) : ViewModel() {
    val cards: StateFlow<List<CardEntity>> = repo.observeCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val monthSpend: StateFlow<Long> = repo.observeTransactionsSince(startOfMonth())
        .map { list -> list.filter { it.type == TransactionEntity.TYPE_SENT }.sumOf { it.amountCents } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    private fun startOfMonth(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}

class SendViewModel(private val repo: WalletRepository) : ViewModel() {

    val contacts: List<String> = listOf(
        "Sarah Mitchell", "James Chen", "Priya Sharma", "Marcus Webb",
        "Elena Rodriguez", "David Kim", "Amara Okafor", "Tom Becker",
        "Lucy Nguyen", "Raj Patel"
    )

    val balance: StateFlow<Long> = combine(
        repo.observeTotalReceived(),
        repo.observeTotalSent()
    ) { r, s -> r - s }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    fun send(recipient: String, note: String, amountCents: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.sendMoney(
                recipient = recipient,
                note = note,
                amountCents = amountCents,
                avatarUrl = SeedData.avatarFor(recipient)
            )
            onDone()
        }
    }
}

class WalletVmFactory(private val repo: WalletRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        DashboardViewModel::class.java -> DashboardViewModel(repo)
        PaymentsViewModel::class.java -> PaymentsViewModel(repo)
        ReceivedViewModel::class.java -> ReceivedViewModel(repo)
        ProfileViewModel::class.java -> ProfileViewModel(repo)
        CardsViewModel::class.java -> CardsViewModel(repo)
        SendViewModel::class.java -> SendViewModel(repo)
        else -> throw IllegalArgumentException("Unknown ViewModel: $modelClass")
    } as T
}
