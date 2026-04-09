package com.campuslostandfound.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray

@Serializable
data class Item(
    val id: String = "",
    val type: String? = "Lost",           // "Lost" | "Found"
    val title: String? = "",
    val description: String? = "",
    val category: String? = "",
    val location: String? = "",
    val date: String? = "",
    val images: List<String>? = emptyList(),
    val status: String? = "Lost",         // "Lost" | "Found" | "Claimed" | "Returned"
    @SerialName("user_id") val userId: String? = "",
    @SerialName("created_at") val createdAt: String? = ""
)

// Insert payload (no id/created_at — Supabase auto-generates those)
@Serializable
data class ItemInsert(
    val type: String,
    val title: String,
    val description: String,
    val category: String,
    val location: String,
    val date: String,
    val images: List<String>,
    val status: String,
    @SerialName("user_id") val userId: String
)

val CAMPUS_LOCATIONS = listOf(
    "Admin Block", "Admin Cafe", "Main Block", "PG Block", "PG Cafe",
    "Humanities Block", "Humanities Cafe", "Utility Block",
    "Green Park", "Chavara Square", "Turff", "Basketball Court"
)

val ITEM_CATEGORIES = listOf(
    "Electronics", "Clothing", "Accessories", "Books",
    "ID Cards", "Keys", "Bags", "Sports", "Other"
)
