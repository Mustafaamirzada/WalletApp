package com.example.walletapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.walletapp.ui.theme.Amber
import com.example.walletapp.ui.theme.Coral
import com.example.walletapp.ui.theme.MintGreen
import com.example.walletapp.ui.theme.SkyBlue
import com.example.walletapp.ui.theme.Violet

data class CategoryStyle(val icon: ImageVector, val color: Color)

object Categories {

    fun styleOf(category: String): CategoryStyle = when (category) {
        "Food & Drinks" -> CategoryStyle(Icons.Rounded.Fastfood, Amber)
        "Groceries" -> CategoryStyle(Icons.Rounded.LocalGroceryStore, MintGreen)
        "Transport" -> CategoryStyle(Icons.Rounded.DirectionsCar, SkyBlue)
        "Travel" -> CategoryStyle(Icons.Rounded.Flight, Violet)
        "Shopping" -> CategoryStyle(Icons.Rounded.ShoppingBag, Coral)
        "Electronics" -> CategoryStyle(Icons.Rounded.Bolt, SkyBlue)
        "Entertainment" -> CategoryStyle(Icons.Rounded.LocalMovies, Violet)
        "Health" -> CategoryStyle(Icons.Rounded.MonitorHeart, MintGreen)
        "Bills" -> CategoryStyle(Icons.Rounded.Receipt, Coral)
        "Salary" -> CategoryStyle(Icons.Rounded.Work, MintGreen)
        "Transfer" -> CategoryStyle(Icons.Rounded.SwapHoriz, Violet)
        "Refund" -> CategoryStyle(Icons.Rounded.Redeem, MintGreen)
        "Bank" -> CategoryStyle(Icons.Rounded.AccountBalance, SkyBlue)
        else -> CategoryStyle(Icons.Rounded.Category, Violet)
    }

    val all = listOf(
        "Food & Drinks", "Transport", "Shopping", "Entertainment",
        "Groceries", "Bills", "Health", "Travel"
    )
}
