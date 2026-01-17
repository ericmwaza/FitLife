package com.fitlife.feature.meal_prep.presentation.shopping_list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

data class ShoppingListItem(
    val id: Long,
    val name: String,
    val quantity: String,
    val category: String,
    var isChecked: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    onBack: () -> Unit
) {
    val items = remember {
        mutableStateListOf(
            ShoppingListItem(1, "Chicken Breast", "300g", "MEAT"),
            ShoppingListItem(2, "Salmon Fillet", "150g", "SEAFOOD"),
            ShoppingListItem(3, "Mixed Greens", "200g", "PRODUCE"),
            ShoppingListItem(4, "Cherry Tomatoes", "100g", "PRODUCE"),
            ShoppingListItem(5, "Quinoa", "160g", "GRAINS"),
            ShoppingListItem(6, "Rolled Oats", "100g", "GRAINS"),
            ShoppingListItem(7, "Greek Yogurt", "200g", "DAIRY"),
            ShoppingListItem(8, "Milk", "360ml", "DAIRY"),
            ShoppingListItem(9, "Olive Oil", "40ml", "CONDIMENTS"),
            ShoppingListItem(10, "Honey", "30ml", "CONDIMENTS"),
            ShoppingListItem(11, "Blueberries", "100g", "PRODUCE"),
            ShoppingListItem(12, "Broccoli", "100g", "PRODUCE")
        )
    }

    val checkedCount = items.count { it.isChecked }
    val totalCount = items.size
    val progress = if (totalCount > 0) checkedCount.toFloat() / totalCount else 0f

    val groupedItems = items.groupBy { it.category }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shopping List") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        items.forEachIndexed { index, item ->
                            items[index] = item.copy(isChecked = false)
                        }
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Progress
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Progress",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "$checkedCount / $totalCount items",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Grouped items by category
            groupedItems.forEach { (category, categoryItems) ->
                item {
                    Text(
                        text = category.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                items(categoryItems) { item ->
                    val itemIndex = items.indexOfFirst { it.id == item.id }
                    ShoppingItemRow(
                        item = item,
                        onCheckedChange = { checked ->
                            if (itemIndex >= 0) {
                                items[itemIndex] = items[itemIndex].copy(isChecked = checked)
                            }
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ShoppingItemRow(
    item: ShoppingListItem,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!item.isChecked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isChecked,
            onCheckedChange = onCheckedChange
        )
        Text(
            text = item.name,
            style = MaterialTheme.typography.bodyMedium,
            textDecoration = if (item.isChecked) TextDecoration.LineThrough else null,
            color = if (item.isChecked) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.weight(1f)
        )
        Text(
            text = item.quantity,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
