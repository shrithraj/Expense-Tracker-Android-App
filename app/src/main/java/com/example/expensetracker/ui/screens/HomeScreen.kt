package com.example.expensetracker.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.expensetracker.ui.ExpenseViewModel
import com.example.expensetracker.ui.components.ActionButton
import com.example.expensetracker.ui.components.StatCard
import com.example.expensetracker.ui.navigation.Routes
import com.example.expensetracker.ui.theme.ExpenseRed
import com.example.expensetracker.ui.theme.IncomeGreen

@Composable
fun HomeScreen(nav: NavController) {
    val vm: ExpenseViewModel = viewModel()

    val totalExpense by vm.totalExpense.collectAsState(initial = 0.0)
    val totalIncome by vm.totalIncome.collectAsState(initial = 0.0)
    val balance = totalIncome - totalExpense

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // ---------------- TOP HEADER ----------------
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column {
                    Text(
                        text = "Expense Tracker",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (vm.isUserLoggedIn()) "Synced to cloud" else "Local only",
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                if (vm.isUserLoggedIn()) {
                    Row {
                        IconButton(onClick = { vm.syncToFirebase() }) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync to cloud",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = {
                            vm.logout()
                            nav.navigate(Routes.LOGIN) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Logout",
                                tint = Color.White
                            )
                        }
                    }
                } else {
                    IconButton(onClick = { nav.navigate(Routes.LOGIN) }) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = "Login to sync",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // ---------------- MAIN CONTENT ----------------
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            BalanceCard(balance)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Income",
                    amount = totalIncome,
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    color = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Expense",
                    amount = totalExpense,
                    icon = Icons.AutoMirrored.Filled.TrendingDown,
                    color = ExpenseRed,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionButton(
                    text = "Add Expense",
                    icon = Icons.Default.Add,
                    onClick = { nav.navigate(Routes.ADD_EXPENSE) },
                    modifier = Modifier.weight(1f),
                    isPrimary = true
                )
                ActionButton(
                    text = "History",
                    icon = Icons.Default.History,
                    onClick = { nav.navigate(Routes.HISTORY) },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionButton(
                    text = "Statistics",
                    icon = Icons.Default.BarChart,
                    onClick = { nav.navigate(Routes.STATS) },
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    text = "Dashboard",
                    icon = Icons.Default.Dashboard,
                    onClick = { nav.navigate(Routes.DASHBOARD) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun BalanceCard(balance: Double) {
    val animated by animateFloatAsState(
        targetValue = balance.toFloat(),
        animationSpec = tween(900),
        label = ""
    )

    val color = if (balance >= 0) IncomeGreen else ExpenseRed

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text("Total Balance", color = Color.Gray)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "₹${String.format("%.2f", animated)}",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
