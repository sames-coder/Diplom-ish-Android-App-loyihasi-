package dev.samandar.uzpostCourier.domain

import android.net.Uri
import kotlinx.coroutines.flow.Flow

/**
 * 🚀 ZAMONAVIY VA XAVFSIZ YONDASHUV (Sealed Interface/Class)
 * Kompayler endi bizni barcha holatlarni yozishga majbur qiladi.
 */
sealed interface DeliveryType {
    // 1. Mijozning o'ziga topshirish
    data object Standard : DeliveryType

    // 2. Aqlli yetkazish (Rasm va GPS majburiy)
    data class SafeDrop(
        val photoUri: Uri,
        val lat: Double,
        val lng: Double
    ) : DeliveryType
}

/**
 * Kuryer ilovasining Data Layer uchun qat'iy shartnomasi (Contract).
 */
interface CourierRepository {

    /**
     * Kuryerga biriktirilgan posilkalarni real-time (jonli) o'qish.
     * @return Eng yangi posilkalar birinchi bo'lib keladigan Flow.
     */
    fun getAssignedParcels(): Flow<List<CourierParcel>>

    /**
     * Bitta posilkaning to'liq tafsilotlarini o'qib olish.
     */
    suspend fun getParcelDetails(trackCode: String): Result<CourierParcel>

    /**
     * Posilkani yetkazilgan qilib belgilash.
     */
    suspend fun completeDelivery(
        trackCode: String,
        deliveryType: DeliveryType
    ): Result<Boolean>

    suspend fun verifyAndCompleteDelivery(
        trackCode: String,
        scannedPochtaId: String
    ): Result<Boolean>
}