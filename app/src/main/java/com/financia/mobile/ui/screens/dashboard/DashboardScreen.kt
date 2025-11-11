package com.financia.mobile.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.util.Locale
import com.financia.mobile.ui.theme.ThemeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    userId: String,
    themeViewModel: ThemeViewModel? = null,
    onLogout: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    viewModel.initializeWithUser(userId)
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("💰 FinancIA - Dashboard") },
                actions = {
                    // ✅ BOTÓN PARA CAMBIAR TEMA
                    IconButton(onClick = {
                        themeViewModel?.toggleTheme()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Cambiar tema"
                        )
                    }

                    // Botón logout
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Salir")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddDialog() },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar gasto")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(8.dp)
        ) {
            // ========== BALANCE TOTAL Y META ==========
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Balance Total",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    formatCLP(state.totalBalance),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Button(
                                onClick = { viewModel.showGoalDialog() },
                                modifier = Modifier.height(50.dp)
                            ) {
                                Text("🎯 Meta")
                            }
                        }

                        // Meta de ahorro
                        if (state.monthlyGoal > 0) {
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                "Meta Mensual: ${formatCLP(state.monthlyGoal)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // Barra de progreso
                            val progress = (state.totalBalance / state.monthlyGoal).coerceIn(0f, 1f)
                            val progressColor = when {
                                state.totalBalance > state.monthlyGoal -> Color.Red
                                progress >= 1f -> Color(0xFF4CAF50)
                                else -> MaterialTheme.colorScheme.primary
                            }

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp),
                                color = progressColor,
                                trackColor = Color.LightGray
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (state.totalBalance > state.monthlyGoal) {
                                    Text(
                                        "Excedido: ${formatCLP(state.totalBalance - state.monthlyGoal)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Red
                                    )
                                } else {
                                    Text(
                                        "Falta: ${formatCLP(viewModel.getRemainingAmount())}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (progress >= 1f) Color(0xFF4CAF50) else Color(0xFFFFA500)
                                    )
                                }
                            }

                            // Estado de la meta
                            Spacer(modifier = Modifier.height(8.dp))
                            if (state.totalBalance > state.monthlyGoal) {
                                Text(
                                    "⚠️ ¡Presupuesto EXCEDIDO! Gastaste más de la meta",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Red
                                )
                            } else if (progress >= 1f) {
                                Text(
                                    "🎉 ¡Meta alcanzada! (Gastaste exactamente lo presupuestado)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF4CAF50)
                                )
                            } else if (progress >= 0.8f) {
                                Text(
                                    "⚠️ Cuidado, estás cerca del límite (${(progress * 100).toInt()}%)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFFFA500)
                                )
                            } else {
                                Text(
                                    "✅ Vas bien, tienes control del presupuesto",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF4CAF50)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // ========== GRÁFICO DE BARRAS - ESTADÍSTICAS ==========
            if (state.categoryChartData.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                "📊 Estadísticas por Categoría",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            val maxCategory = state.categoryChartData.maxByOrNull { it.value }
                            val maxAmount = maxCategory?.value ?: 0f

                            state.categoryChartData.forEach { (category, amount) ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                getCategoryIcon(category),
                                                style = MaterialTheme.typography.headlineSmall
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                category,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        Text(
                                            formatCLP(amount),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(24.dp)
                                            .background(
                                                Color.LightGray,
                                                shape = MaterialTheme.shapes.small
                                            )
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(
                                                    fraction = if (maxAmount > 0) (amount / maxAmount) else 0f
                                                )
                                                .fillMaxHeight()
                                                .background(
                                                    getColorForCategory(category),
                                                    shape = MaterialTheme.shapes.small
                                                )
                                        )

                                        Text(
                                            "${
                                                if (state.totalBalance > 0)
                                                    ((amount / state.totalBalance) * 100).toInt()
                                                else
                                                    0
                                            }%",
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .padding(4.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                            Spacer(modifier = Modifier.height(8.dp))

                            val promedioPorCategoria = if (state.categoryChartData.isNotEmpty())
                                state.totalBalance / state.categoryChartData.size
                            else
                                0f

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatisticCard("Categorías", state.categoryChartData.size.toString())
                                StatisticCard("Promedio", formatCLP(promedioPorCategoria))
                                StatisticCard("Máximo", formatCLP(maxAmount))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // ========== BÚSQUEDA ==========
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        OutlinedTextField(
                            value = state.searchText,
                            onValueChange = { viewModel.onSearchChange(it) },
                            label = { Text("🔍 Buscar categoría") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (state.searchText.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.onSearchChange("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                                    }
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { viewModel.showFilterDialog() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Filtros")
                        }

                        if (state.selectedCategory != null || state.startDate.isNotEmpty() || state.endDate.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                if (state.selectedCategory != null) {
                                    AssistChip(
                                        onClick = { viewModel.onCategoryFilterChange(null) },
                                        label = { Text(state.selectedCategory!!) },
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                }
                                if (state.startDate.isNotEmpty() || state.endDate.isNotEmpty()) {
                                    AssistChip(
                                        onClick = {
                                            viewModel.onStartDateChange("")
                                            viewModel.onEndDateChange("")
                                        },
                                        label = { Text("📅 Limpiar fechas") },
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // ========== ENCABEZADO TRANSACCIONES ==========
            item {
                Text(
                    "📋 Transacciones (${state.filteredTransactions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(8.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            // ========== LISTADO DE TRANSACCIONES FILTRADAS ==========
            if (state.filteredTransactions.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "No hay transacciones",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Intenta cambiar los filtros o agrega una nueva",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
                        }
                    }
                }
            } else {
                items(state.filteredTransactions.sortedByDescending { it.fecha }) { transaction ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clickable { viewModel.showEditDialog(transaction) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        getCategoryIcon(transaction.categoria),
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        transaction.categoria,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    transaction.fecha,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.wrapContentWidth()
                            ) {
                                Text(
                                    formatCLP(transaction.monto),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row {
                                    IconButton(
                                        onClick = { viewModel.showEditDialog(transaction) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Editar",
                                            tint = Color(0xFF4ECDC4),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteTransaction(transaction.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar",
                                            tint = Color.Red,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // ========== DIALOG PARA AGREGAR GASTO ==========
    if (state.showAddDialog) {
        AddTransactionDialog(state, viewModel)
    }

    // ========== DIALOG PARA EDITAR GASTO ==========
    if (state.showEditDialog) {
        EditTransactionDialog(state, viewModel)
    }

    // ========== DIALOG PARA FILTROS ==========
    if (state.showFilterDialog) {
        FilterDialog(state, viewModel)
    }

    // ========== DIALOG PARA META DE AHORRO ==========
    if (state.showGoalDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideGoalDialog() },
            title = { Text("🎯 Establecer Meta Mensual") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Define tu meta de gasto máximo para este mes",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    OutlinedTextField(
                        value = state.goalInput,
                        onValueChange = { viewModel.onGoalInputChange(it) },
                        label = { Text("Monto (CLP)") },
                        placeholder = { Text("Ej: 500000") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (state.monthlyGoal > 0) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Meta actual: ${formatCLP(state.monthlyGoal)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.setMonthlyGoal() },
                    enabled = state.goalInput.isNotEmpty()
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideGoalDialog() }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun AddTransactionDialog(state: DashboardUiState, viewModel: DashboardViewModel) {
    AlertDialog(
        onDismissRequest = { viewModel.hideAddDialog() },
        title = { Text("➕ Agregar Nuevo Gasto") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.newCategory,
                    onValueChange = { viewModel.onCategoryChange(it) },
                    label = { Text("Categoría") },
                    placeholder = { Text("Ej: Comida, Transporte...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.newAmount,
                    onValueChange = { viewModel.onAmountChange(it) },
                    label = { Text("Monto (CLP)") },
                    placeholder = { Text("Ej: 5000") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { viewModel.addTransaction() },
                enabled = state.newCategory.isNotBlank() && state.newAmount.isNotBlank()
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.hideAddDialog() }) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun EditTransactionDialog(state: DashboardUiState, viewModel: DashboardViewModel) {
    AlertDialog(
        onDismissRequest = { viewModel.hideEditDialog() },
        title = { Text("✏️ Editar Gasto") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.newCategory,
                    onValueChange = { viewModel.onCategoryChange(it) },
                    label = { Text("Categoría") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.newAmount,
                    onValueChange = { viewModel.onAmountChange(it) },
                    label = { Text("Monto (CLP)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { viewModel.updateTransaction() },
                enabled = state.newCategory.isNotBlank() && state.newAmount.isNotBlank()
            ) {
                Text("Guardar Cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.hideEditDialog() }) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun FilterDialog(state: DashboardUiState, viewModel: DashboardViewModel) {
    AlertDialog(
        onDismissRequest = { viewModel.hideFilterDialog() },
        title = { Text("🔍 Filtros Avanzados") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Categoría:", style = MaterialTheme.typography.titleSmall)
                LazyColumn(modifier = Modifier.heightIn(max = 150.dp)) {
                    item {
                        FilterChip(
                            selected = state.selectedCategory == null,
                            onClick = { viewModel.onCategoryFilterChange(null) },
                            label = { Text("Todas") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                        )
                    }
                    items(state.allCategories) { category ->
                        FilterChip(
                            selected = state.selectedCategory == category,
                            onClick = { viewModel.onCategoryFilterChange(category) },
                            label = { Text(category) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Fecha inicio (YYYY-MM-DD):", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = state.startDate,
                    onValueChange = { viewModel.onStartDateChange(it) },
                    placeholder = { Text("2025-11-01") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true
                )

                Text("Fecha fin (YYYY-MM-DD):", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = state.endDate,
                    onValueChange = { viewModel.onEndDateChange(it) },
                    placeholder = { Text("2025-11-30") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { viewModel.hideFilterDialog() }) {
                Text("Aplicar")
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.clearFilters() }) {
                Text("Limpiar Todo")
            }
        }
    )
}

@Composable
fun StatisticCard(label: String, value: String) {
    Column(
        modifier = Modifier
            .width(100.dp)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}

// ========== FUNCIONES AUXILIARES ==========

fun formatCLP(amount: Float): String {
    val formatter = NumberFormat.getInstance(Locale("es", "CL"))
    formatter.maximumFractionDigits = 0
    return "$ ${formatter.format(amount.toInt())}"
}

fun getCategoryIcon(category: String): String {
    return when (category.lowercase()) {
        "comida" -> "🍔"
        "transporte" -> "🚌"
        "servicios" -> "🔧"
        "entretenimiento" -> "🎬"
        "salud" -> "🏥"
        "compras" -> "🛍️"
        "restaurante" -> "🍽️"
        "taxi" -> "🚕"
        "uber" -> "🚗"
        "cine" -> "🎭"
        "gym" -> "💪"
        "farmacia" -> "💊"
        "ropa" -> "👕"
        "zapatos" -> "👞"
        "otros" -> "📌"
        else -> "💰"
    }
}

fun getColorForCategory(category: String): Color {
    return when (category.lowercase()) {
        "comida", "restaurante" -> Color(0xFFFF6B6B)
        "transporte", "taxi", "uber" -> Color(0xFF4ECDC4)
        "servicios" -> Color(0xFFFFE66D)
        "entretenimiento", "cine" -> Color(0xFF95E1D3)
        "salud", "gym", "farmacia" -> Color(0xFFC7CEEA)
        "compras", "ropa", "zapatos" -> Color(0xFFFF9E64)
        "otros" -> Color(0xFF74B9FF)
        else -> Color(0xFF7B68EE)
    }
}
