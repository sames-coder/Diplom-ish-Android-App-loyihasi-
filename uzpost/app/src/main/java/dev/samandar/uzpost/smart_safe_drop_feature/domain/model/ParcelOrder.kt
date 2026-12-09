package dev.samandar.uzpost.smart_safe_drop_feature.domain.model

data class ParcelOrder(
    val trackCode: String,
    val status: String,
    val createdAt: Long,
    val isDelivered: Boolean,

    val receiverPochtaId: String? = null,

    val senderName: String = "",
    val senderPhone: String = "",
    val senderAddress: String = "",
    val senderLat: Double? = null,
    val senderLng: Double? = null,

    val receiverName: String = "",
    val receiverPhone: String = "",
    val receiverAddress: String = "",
    val receiverLat: Double? = null,
    val receiverLng: Double? = null,

    val imageUrl: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val instruction: String? = null
)