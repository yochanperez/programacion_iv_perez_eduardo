package com.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopapp.domain.model.Product
import com.shopapp.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartItem(
    val product: Product,
    val quantity: Int,
) {
    val subtotal: Double get() = product.price * quantity
}

sealed interface CheckoutState {
    data object Idle : CheckoutState
    data object Loading : CheckoutState
    data class Success(val orderId: Int) : CheckoutState
    data class Error(val message: String) : CheckoutState
}

@HiltViewModel
class CartViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    val totalItems: StateFlow<Int> = _items
        .map { list -> list.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val subtotal: StateFlow<Double> = _items
        .map { list -> list.sumOf { it.subtotal } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    val totalWithTax: StateFlow<Double> = subtotal
        .map { it * 1.15 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    private val _checkoutState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState.asStateFlow()

    fun addItem(product: Product, quantity: Int = 1) {
        if (!product.inStock || product.stock <= 0 || quantity <= 0) return
        _items.update { current ->
            val existing = current.firstOrNull { it.product.id == product.id }
            if (existing != null) {
                val newQty = (existing.quantity + quantity).coerceAtMost(product.stock)
                current.map {
                    if (it.product.id == product.id) it.copy(product = product, quantity = newQty)
                    else it
                }
            } else {
                current + CartItem(product = product, quantity = quantity.coerceAtMost(product.stock))
            }
        }
    }

    fun updateQuantity(productId: Int, quantity: Int) {
        if (quantity <= 0) {
            removeItem(productId)
            return
        }
        _items.update { current ->
            current.map { item ->
                if (item.product.id == productId) {
                    item.copy(quantity = quantity.coerceIn(1, item.product.stock.coerceAtLeast(1)))
                } else {
                    item
                }
            }
        }
    }

    fun removeItem(productId: Int) {
        _items.update { current -> current.filterNot { it.product.id == productId } }
    }

    fun clearCart() {
        _items.value = emptyList()
    }

    fun resetCheckout() {
        _checkoutState.value = CheckoutState.Idle
    }

    fun checkout() {
        val currentItems = _items.value
        if (currentItems.isEmpty()) return

        viewModelScope.launch {
            _checkoutState.value = CheckoutState.Loading

            val createdOrderResult = orderRepository.createOrder()
            val createdOrder = createdOrderResult.getOrElse { error ->
                _checkoutState.value = CheckoutState.Error(
                    error.message ?: "No se pudo crear el pedido",
                )
                return@launch
            }

            for (cartItem in currentItems) {
                val addResult = orderRepository.addItem(
                    orderId = createdOrder.id,
                    productId = cartItem.product.id,
                    quantity = cartItem.quantity,
                )
                if (addResult.isFailure) {
                    _checkoutState.value = CheckoutState.Error(
                        addResult.exceptionOrNull()?.message
                            ?: "No se pudo agregar ${cartItem.product.name} al pedido",
                    )
                    return@launch
                }
            }

            val confirmResult = orderRepository.confirmOrder(createdOrder.id)
            confirmResult
                .onSuccess { confirmed ->
                    clearCart()
                    _checkoutState.value = CheckoutState.Success(confirmed.id)
                }
                .onFailure { error ->
                    _checkoutState.value = CheckoutState.Error(
                        error.message ?: "No se pudo confirmar el pedido",
                    )
                }
        }
    }
}
