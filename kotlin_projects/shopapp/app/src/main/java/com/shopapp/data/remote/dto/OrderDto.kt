package com.shopapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.shopapp.domain.model.Order
import com.shopapp.domain.model.OrderItem
import com.shopapp.domain.model.OrderStatus

data class ProductInItemDto(
    val id: Int,
    val name: String,
)

data class OrderItemDto(
    val id: Int,
    val product: ProductInItemDto? = null,
    @SerializedName("product_id")
    val productId: Int? = null,
    @SerializedName("product_name")
    val productName: String? = null,
    val quantity: Int,
    @SerializedName("unit_price")
    val unitPrice: Double,
    val subtotal: Double,
)

data class OrderDto(
    val id: Int,
    val username: String? = null,
    val user: String? = null,
    val status: String = OrderStatus.PENDING.value,
    val total: Double = 0.0,
    @SerializedName("num_items")
    val numItems: Int = 0,
    val items: List<OrderItemDto> = emptyList(),
    @SerializedName("created_at")
    val createdAt: String = "",
    @SerializedName("updated_at")
    val updatedAt: String = "",
)

data class AddItemRequestDto(
    @SerializedName("product_id")
    val productId: Int,
    val quantity: Int,
)

data class UpdateStatusRequestDto(
    val status: String,
)

data class OrderStatsDto(
    @SerializedName("total_orders")
    val totalOrders: Int = 0,
    @SerializedName("total_revenue")
    val totalRevenue: Double = 0.0,
    @SerializedName("pending_orders")
    val pendingOrders: Int = 0,
    @SerializedName("confirmed_orders")
    val confirmedOrders: Int = 0,
)

fun OrderItemDto.toDomain(): OrderItem = OrderItem(
    id = id,
    productId = product?.id ?: productId ?: 0,
    productName = product?.name ?: productName.orEmpty(),
    quantity = quantity,
    unitPrice = unitPrice,
    subtotal = subtotal,
)

fun OrderDto.toDomain(): Order = Order(
    id = id,
    username = username ?: user.orEmpty(),
    status = OrderStatus.fromValue(status),
    total = total,
    numItems = if (numItems > 0) numItems else items.sumOf { it.quantity },
    items = items.map { it.toDomain() },
    createdAt = createdAt,
    updatedAt = updatedAt,
)
