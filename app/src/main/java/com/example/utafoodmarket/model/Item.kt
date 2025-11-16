package com.example.utafoodmarket.model

/**
 * Data model for marketplace items
 */
data class Item(
    val id: Long,
    val sellerEmail: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val expirationDate: String?,
    val createdAt: Long, // Timestamp in milliseconds
    val status: String, // 'available', 'sold', 'expired'
    val imagePath: String? = null, // Path to item image
    val buyerEmail: String? = null // Email of the buyer (if sold)
) {
    companion object {
        const val STATUS_AVAILABLE = "available"
        const val STATUS_SOLD = "sold"
        const val STATUS_EXPIRED = "expired"
        
        // Categories
        const val CATEGORY_FOOD = "Food"
        const val CATEGORY_DRINKS = "Drinks"
        const val CATEGORY_SNACKS = "Snacks"
        const val CATEGORY_OTHER = "Other"
    }
}

