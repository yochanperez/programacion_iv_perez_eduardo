package com.shopapp.presentation.ui.uipublic.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shopapp.presentation.components.ErrorScreen
import com.shopapp.presentation.components.LoadingScreen
import com.shopapp.presentation.components.ProductCard
import com.shopapp.presentation.components.ShopButton
import com.shopapp.presentation.viewmodel.CatalogViewModel
import com.shopapp.theme.Accent
import com.shopapp.theme.Background
import com.shopapp.theme.Border
import com.shopapp.theme.Surface
import com.shopapp.theme.Surface2
import com.shopapp.theme.TextPrimary
import com.shopapp.theme.TextSecondary

@Composable
fun HomeScreen(
    catalogViewModel: CatalogViewModel,
    onNavigateToCatalog: (categoryId: Int?) -> Unit,
    onProductClick: (productId: Int) -> Unit,
) {
    val state by catalogViewModel.uiState.collectAsStateWithLifecycle()

    if (state.isLoading && state.products.isEmpty()) {
        LoadingScreen(message = "Cargando tienda...")
        return
    }

    if (state.error != null && state.products.isEmpty()) {
        ErrorScreen(
            message = state.error ?: "No se pudo cargar el inicio",
            onRetry = { catalogViewModel.refresh() },
        )
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            HeroBanner(
                onExploreClick = { onNavigateToCatalog(null) },
            )
        }

        if (state.categories.isNotEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Categorías",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.categories, key = { it.id }) { category ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Surface2)
                                    .border(1.dp, Border, RoundedCornerShape(12.dp))
                                    .clickable { onNavigateToCatalog(category.id) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Novedades",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                TextButton(onClick = { onNavigateToCatalog(null) }) {
                    Text(
                        text = "Ver todo",
                        color = Accent,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        items(state.products.take(6), key = { it.id }) { product ->
            ProductCard(
                product = product,
                onClick = { onProductClick(product.id) },
            )
        }
    }
}

@Composable
private fun HeroBanner(
    onExploreClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Surface2, Surface),
                ),
            )
            .border(1.dp, Accent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(20.dp),
    ) {
        Text(
            text = "NUEVA COLECCIÓN",
            style = MaterialTheme.typography.labelSmall,
            color = Accent,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Descubre lo mejor en ShopApp",
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Productos seleccionados con envío rápido y compra segura.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        ShopButton(
            text = "Explorar catálogo",
            onClick = onExploreClick,
        )
    }
}
