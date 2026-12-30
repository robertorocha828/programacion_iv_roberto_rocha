package com.rocha.shopapp_mp.domain.repository

import com.rocha.shopapp_mp.data.remote.dto.PaginatedDto
import com.rocha.shopapp_mp.data.remote.dto.ProductStatsDto
import com.rocha.shopapp_mp.data.remote.dto.RestockResponseDto
import com.rocha.shopapp_mp.domain.model.Product
import com.rocha.shopapp_mp.domain.model.ProductFilters
import com.rocha.shopapp_mp.domain.model.ProductPayload

interface ProductRepository {
    suspend fun getProducts(filters: ProductFilters): Result<Pair<List<Product>, Int>>
    suspend fun getProduct(id: Int): Result<Product>
    suspend fun createProduct(payload: ProductPayload): Result<Product>
    suspend fun updateProduct(id: Int, payload: ProductPayload): Result<Product>
    suspend fun deleteProduct(id: Int): Result<Unit>
    suspend fun restock(id: Int, quantity: Int): Result<Int>
    suspend fun getStats(): Result<Map<String, Any>>
}