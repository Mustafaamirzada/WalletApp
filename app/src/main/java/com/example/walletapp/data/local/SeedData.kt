package com.example.walletapp.data.local

import kotlin.random.Random

object SeedData {

    private data class Merchant(
        val name: String,
        val category: String,
        val note: String,
        val minCents: Long,
        val maxCents: Long,
        val weight: Int
    )

    private val merchants = listOf(
        Merchant("Starbucks", "Food & Drinks", "Iced Caramel Macchiato", 450, 950, 9),
        Merchant("Chipotle", "Food & Drinks", "Lunch order", 850, 1800, 6),
        Merchant("DoorDash", "Food & Drinks", "Dinner delivery", 1450, 3800, 5),
        Merchant("Blue Bottle Coffee", "Food & Drinks", "Cold brew + croissant", 560, 1150, 3),
        Merchant("Uber", "Transport", "Ride to downtown", 720, 2900, 6),
        Merchant("Shell", "Transport", "Fuel - Station #224", 2800, 6500, 3),
        Merchant("Lyft", "Transport", "Airport ride", 2400, 5200, 2),
        Merchant("Amazon", "Shopping", "Order #8291-441", 1299, 8900, 6),
        Merchant("Target", "Shopping", "Weekly essentials", 2300, 7400, 4),
        Merchant("Nike", "Shopping", "Air Zoom Pegasus", 11000, 14000, 1),
        Merchant("Apple Store", "Electronics", "AirPods Pro 3", 24900, 24900, 1),
        Merchant("Best Buy", "Electronics", "USB-C hub + cables", 3999, 7900, 1),
        Merchant("Netflix", "Entertainment", "Premium plan", 2299, 2299, 2),
        Merchant("Spotify", "Entertainment", "Family plan", 1999, 1999, 2),
        Merchant("Cinemark", "Entertainment", "Movie tickets x2", 2600, 3400, 2),
        Merchant("Steam", "Entertainment", "Game purchase", 999, 5999, 2),
        Merchant("Whole Foods", "Groceries", "Weekly groceries", 4200, 11500, 4),
        Merchant("Trader Joe's", "Groceries", "Grocery run", 3100, 6800, 3),
        Merchant("CVS Pharmacy", "Health", "Vitamins + first aid", 1200, 4800, 2),
        Merchant("Equinox", "Health", "Gym membership", 21500, 21500, 1),
        Merchant("AT&T", "Bills", "Mobile plan", 6500, 6500, 1),
        Merchant("Con Edison", "Bills", "Electricity bill", 5400, 9800, 1),
        Merchant("Airbnb", "Travel", "Weekend cabin", 18500, 42000, 1),
        Merchant("Delta Airlines", "Travel", "Flight to Austin", 28000, 41000, 1),
        Merchant("Figma", "Work", "Professional seat", 1500, 1500, 1),
        Merchant("Notion", "Work", "Annual plan prorated", 800, 2000, 1)
    )

    private val payers = listOf(
        "Sarah Mitchell", "James Chen", "Priya Sharma", "Marcus Webb",
        "Elena Rodriguez", "David Kim", "Amara Okafor", "Tom Becker",
        "Lucy Nguyen", "Raj Patel"
    )

    private val payerNotes = listOf(
        "Dinner split", "Rent share", "Movie tickets", "Uber fare",
        "Birthday gift", "Concert tickets", "Concert split", "Coffee run",
        "Concert tickets", "Groceries split"
    )

    private val sendersNames = listOf(
        "Sarah Mitchell", "James Chen", "Priya Sharma", "Noah Bennett"
    )

    fun buildTransactions(now: Long): List<TransactionEntity> {
        val random = Random(42017)
        val dayMs = 24L * 60 * 60 * 1000
        val list = mutableListOf<TransactionEntity>()

        // Salary received twice a month for the last 4 months
        var monthCursor = now
        repeat(4) {
            val salary = 375_000L + random.nextLong(-8_000, 12_000)
            list += TransactionEntity(
                title = "Vertex Labs Inc.",
                subtitle = "Monthly salary",
                category = "Salary",
                amountCents = salary,
                type = TransactionEntity.TYPE_RECEIVED,
                timestamp = monthCursor - dayMs * (5 + random.nextLong(0, 4)),
                method = "Direct Deposit"
            )
            monthCursor -= 30 * dayMs
        }

        // Freelance income sprinkled in
        repeat(5) {
            list += TransactionEntity(
                title = "Freelance client",
                subtitle = payerNotes[random.nextInt(payerNotes.size)].replaceFirstChar { it.uppercase() },
                category = "Salary",
                amountCents = 45_000 + random.nextLong(0, 160_000),
                type = TransactionEntity.TYPE_RECEIVED,
                timestamp = now - random.nextLong(1, 110) * dayMs - random.nextLong(0, dayMs),
                method = "Wallet Balance"
            )
        }

        // Peer-to-peer received
        val receivedNotes = listOf(
            "Dinner split", "Rent share", "Movie tickets", "Uber fare",
            "Birthday gift", "Concert tickets", "Coffee run", "Groceries split"
        )
        repeat(26) {
            val payer = payers[random.nextInt(payers.size)]
            list += TransactionEntity(
                title = payer,
                subtitle = receivedNotes[random.nextInt(receivedNotes.size)],
                category = "Transfer",
                amountCents = 1_200 + random.nextLong(0, 48_000),
                type = TransactionEntity.TYPE_RECEIVED,
                timestamp = now - random.nextLong(0, 112) * dayMs - random.nextLong(0, dayMs),
                avatarUrl = avatarFor(payer),
                method = "Instant Transfer"
            )
        }

        // Everyday spending, weighted random merchants across ~4 months
        val weightedPool = merchants.flatMap { m -> List(m.weight) { m } }
        repeat(150) {
            val m = weightedPool[random.nextInt(weightedPool.size)]
            val amount = m.minCents + random.nextLong(0, m.maxCents - m.minCents + 1)
            val dayOffset = random.nextLong(0, 118)
            list += TransactionEntity(
                title = m.name,
                subtitle = m.note,
                category = m.category,
                amountCents = amount,
                type = TransactionEntity.TYPE_SENT,
                timestamp = now - dayOffset * dayMs - random.nextLong(0, dayMs),
                method = if (random.nextInt(5) == 0) "Debit Card *1234" else "Wallet Balance"
            )
        }

        // A couple of refunds and a pending transaction for realism
        list += TransactionEntity(
            title = "Amazon",
            subtitle = "Refund - returned item",
            category = "Refund",
            amountCents = 5_499,
            type = TransactionEntity.TYPE_RECEIVED,
            timestamp = now - 9 * dayMs,
            method = "Original payment method"
        )
        list += TransactionEntity(
            title = "DoorDash",
            subtitle = "Dinner delivery",
            category = "Food & Drinks",
            amountCents = 2_845,
            type = TransactionEntity.TYPE_SENT,
            timestamp = now - 3 * 60 * 60 * 1000,
            method = "Wallet Balance",
            status = "Pending"
        )

        return list.sortedByDescending { it.timestamp }
    }

    fun avatarFor(name: String): String {
        val index = (name.hashCode().let { if (it < 0) -it else it } % 70) + 1
        return "https://i.pravatar.cc/150?img=$index"
    }

    fun buildCards(): List<CardEntity> = listOf(
        CardEntity(
            holderName = "ALEX MORGAN",
            last4 = "4821",
            expiry = "09/28",
            network = "VISA",
            themeIndex = 0,
            monthlyLimitCents = 500_000
        ),
        CardEntity(
            holderName = "ALEX MORGAN",
            last4 = "7093",
            expiry = "02/27",
            network = "MASTERCARD",
            themeIndex = 1,
            monthlyLimitCents = 250_000
        ),
        CardEntity(
            holderName = "ALEX MORGAN",
            last4 = "1157",
            expiry = "11/26",
            network = "VISA",
            themeIndex = 2,
            monthlyLimitCents = 150_000
        ),
        CardEntity(
            holderName = "ALEX MORGAN",
            last4 = "8804",
            expiry = "05/29",
            network = "MASTERCARD",
            themeIndex = 3,
            monthlyLimitCents = 750_000
        )
    )

    fun buildProfile(): ProfileEntity = ProfileEntity(
        id = 1,
        name = "Alex Morgan",
        email = "alex.morgan@gmail.com",
        phone = "+1 (415) 555-0132",
        avatarUrl = "https://i.pravatar.cc/300?img=13",
        memberSince = "March 2022",
        city = "San Francisco, CA"
    )
}
