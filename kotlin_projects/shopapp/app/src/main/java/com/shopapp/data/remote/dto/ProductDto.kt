package com.shopapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.shopapp.data.remote.resolveMediaUrl
import com.shopapp.domain.model.Product
import com.shopapp.domain.model.ProductPayload

data class CategorySummaryDto(
    val id: Int,
    val name: String,
    val slug: String? = null,
)

data class ProductDto(
    val id: Int,
    val name: String,
    val description: String? = null,
    val price: Double,
    @SerializedName("price_with_tax")
    val priceWithTax: Double? = null,
    val stock: Int = 0,
    @SerializedName("in_stock")
    val inStock: Boolean? = null,
    @SerializedName("is_active")
    val isActive: Boolean = true,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    val category: CategorySummaryDto? = null,
    @SerializedName("category_id")
    val categoryId: Int? = null,
    @SerializedName("category_name")
    val categoryName: String? = null,
    @SerializedName("created_at")
    val createdAt: String = "",
    @SerializedName("updated_at")
    val updatedAt: String = "",
)

data class ProductRequestDto(
    val name: String,
    val description: String,
    val price: Double,
    val stock: Int,
    @SerializedName("is_active")
    val isActive: Boolean,
    val category: Int,
)

data class ProductStatsDto(
    @SerializedName("total_products")
    val totalProducts: Int = 0,
    @SerializedName("active_products")
    val activeProducts: Int = 0,
    @SerializedName("out_of_stock")
    val outOfStock: Int = 0,
    @SerializedName("low_stock")
    val lowStock: Int = 0,
)

data class RestockRequestDto(
    val quantity: Int,
)

data class RestockResponseDto(
    val id: Int,
    val name: String,
    val stock: Int,
)

fun ProductDto.toDomain(): Product = Product(
    id = id,
    name = name,
    description = description.orEmpty(),
    price = price,
    priceWithTax = priceWithTax ?: (price * 1.15),
    stock = stock,
    inStock = inStock ?: (stock > 0),
    isActive = isActive,
    imageUrl = resolveMediaUrl(imageUrl),
    categoryId = category?.id ?: categoryId,
    categoryName = category?.name ?: categoryName,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ProductPayload.toRequest(): ProductRequestDto = ProductRequestDto(
    name = name,
    description = description,
    price = price,
    stock = stock,
    isActive = isActive,
    category = categoryId,
)
