package com.shopapp.presentation.ui.uipublic.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import com.shopapp.presentation.components.ShopButton
import com.shopapp.presentation.components.ShopOutlinedButton
import com.shopapp.presentation.components.formatCurrency
import com.shopapp.presentation.viewmodel.CartItem
import com.shopapp.presentation.viewmodel.CartViewModel
import com.shopapp.presentation.viewmodel.CheckoutState
import com.shopapp.theme.Accent
import com.shopapp.theme.Border
import com.shopapp.theme.BorderLight
import com.shopapp.theme.Error
import com.shopapp.theme.Surface
import com.shopapp.theme.Surface2
import com.shopapp.theme.TextFaint
import com.shopapp.theme.TextPrimary
import com.shopapp.theme.TextSecondary
import com.shopapp.theme.Warning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartBottomSheet(
    cartViewModel: CartViewModel,
    isAuthenticated: Boolean,
    onDismiss: () -> Unit,
    onLoginRequired: () -> Unit,
    onOrderSuccess: (orderId: Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val items by cartViewModel.items.collectAsStateWithLifecycle()
    val subtotal by cartViewModel.subtotal.collectAsStateWithLifecycle()
    val totalWithTax by cartViewModel.totalWithTax.collectAsStateWithLifecycle()
    val checkoutState by cartViewModel.checkoutState.collectAsStateWithLifecycle()

    LaunchedEffect(checkoutState) {
        if (checkoutState is CheckoutState.Success) {
            val orderId = (checkoutState as CheckoutState.Success).orderId
            cartViewModel.resetCheckout()
            onOrderSuccess(orderId)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Surface,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tu carrito",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                if (items.isNotEmpty()) {
                    TextButton(
                        onClick = { cartViewModel.clearCart() },
                        enabled = checkoutState !is CheckoutState.Loading,
                    ) {
                        Text(
                            text = "Vaciar",
                            color = Error,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (items.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = TextFaint,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = "Tu carrito está vacío",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Agrega productos desde el catálogo para comenzar tu pedido.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(items, key = { it.product.id }) { item ->
                        CartItemRow(
                            item = item,
                            onIncrement = {
                                cartViewModel.updateQuantity(item.product.id, item.quantity + 1)
                            },
                            onDecrement = {
                                cartViewModel.updateQuantity(item.product.id, item.quantity - 1)
                            },
                            onRemove = {
                                cartViewModel.removeItem(item.product.id)
                            },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = BorderLight)
                Spacer(modifier = Modifier.height(12.dp))

                val tax = totalWithTax - subtotal
                TotalRow(label = "Subtotal", amount = subtotal)
                Spacer(modifier = Modifier.height(6.dp))
                TotalRow(label = "IVA (15%)", amount = tax)
                Spacer(modifier = Modifier.height(8.dp))
                TotalRow(
                    label = "Total",
                    amount = totalWithTax,
                    isTotal = true,
                )

                if (checkoutState is CheckoutState.Error) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Error.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                            .border(1.dp, Error.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                    ) {
                        Text(
                            text = (checkoutState as CheckoutState.Error).message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Error,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!isAuthenticated) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Warning.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                            .border(1.dp, Warning.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                    ) {
                        Text(
                            text = "Inicia sesión para completar tu compra y confirmar el pedido.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Warning,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ShopOutlinedButton(
                        text = "Iniciar sesión para comprar",
                        onClick = onLoginRequired,
                    )
                } else {
                    ShopButton(
                        text = "Confirmar pedido",
                        onClick = { cartViewModel.checkout() },
                        isLoading = checkoutState is CheckoutState.Loading,
                    )
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Surface2)
            .border(1.dp, Border, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Surface),
            contentAlignment = Alignment.Center,
        ) {
            if (!item.product.imageUrl.isNullOrBlank()) {
                SubcomposeAsyncImage(
                    model = item.product.imageUrl,
                    contentDescription = item.product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                    error = {
                        Icon(
                            imageVector = Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = TextFaint,
                        )
                    },
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = TextFaint,
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.product.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${formatCurrency(item.product.price)} c/u",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            Text(
                text = formatCurrency(item.subtotal),
                style = MaterialTheme.typography.labelLarge,
                color = Accent,
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Disminuir",
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = "${item.quantity}",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            IconButton(
                onClick = onIncrement,
                enabled = item.quantity < item.product.stock,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Aumentar",
                    tint = if (item.quantity < item.product.stock) TextPrimary else TextFaint,
                    modifier = Modifier.size(18.dp),
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Eliminar",
                    tint = Error,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun TotalRow(
    label: String,
    amount: Double,
    isTotal: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (isTotal) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
            color = if (isTotal) TextPrimary else TextSecondary,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            text = formatCurrency(amount),
            style = if (isTotal) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
            color = if (isTotal) Accent else TextPrimary,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.SemiBold,
        )
    }
}
