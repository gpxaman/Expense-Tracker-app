package com.expensetracker.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cafe
import androidx.compose.material.icons.outlined.CarCrash
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material.icons.outlined.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class Category(
    val label: String,
    val icon: ImageVector,
    val color: Color
) {
    FOOD("Food", Icons.Outlined.Cafe, Color(0xFFE67E22)),
    TRANSPORT("Transport", Icons.Outlined.DirectionsBus, Color(0xFF3498DB)),
    SHOPPING("Shopping", Icons.Outlined.ShoppingCart, Color(0xFF9B59B6)),
    BILLS("Bills", Icons.Outlined.Home, Color(0xFFE74C3C)),
    HEALTH("Health", Icons.Outlined.FavoriteBorder, Color(0xFF1ABC9C)),
    ENTERTAINMENT("Entertainment", Icons.Outlined.MonitorHeart, Color(0xFFF39C12)),
    CAR("Car", Icons.Outlined.CarCrash, Color(0xFF95A5A6)),
    SALARY("Salary", Icons.Outlined.Work, Color(0xFF2ECC71)),
    OTHER("Other", Icons.Outlined.Wallet, Color(0xFF7F8C8D));

    companion object {
        fun expenseCategories(): List<Category> = entries - SALARY
        fun incomeCategories(): List<Category> = listOf(SALARY, OTHER)
    }
}
