package dev.samandar.uzpost.smart_safe_drop_feature.domain.repository

import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.ParcelOrder
import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.SafeDropInfo
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    suspend fun createParcelOrder(
        trackCode: String,
        receiverPochtaId: String?,
        senderName: String,
        senderPhone: String,
        senderAddress: String, // 🔥 Yangi
        senderLat: Double,     // 🔥 Yangi
        senderLng: Double,     // 🔥 Yangi
        receiverName: String,
        receiverPhone: String,
        receiverAddress: String, // 🔥 Yangi
        receiverLat: Double,     // 🔥 Yangi
        receiverLng: Double,     // 🔥 Yangi
        safeDropInfo: SafeDropInfo
    ): Result<Boolean>

    fun getMyParcels(): Flow<List<ParcelOrder>>
}