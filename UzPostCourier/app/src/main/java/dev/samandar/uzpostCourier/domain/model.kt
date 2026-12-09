package dev.samandar.uzpostCourier.domain

data class CourierParcel(
    val trackCode: String,
    val receiverName: String,
    val receiverPhone: String,
    val address: String,
    val receiverAddress: String, // 'address' nomi to'g'rilandi
    val receiverLat: Double? = null,
    val receiverLng: Double? = null,
    val phone: String,
    val status: ParcelStatus,
    val isSafeDropAllowed: Boolean, // Kuryer uchun eng muhim signal!
    val safeDropInstruction: String? = null
)

// 🔥 Barcha statuslar ro'yxati (Firebase'dagi bilan bir xil bo'lishi shart)
enum class ParcelStatus {
    CREATED,              // Yaratildi
    AT_POST_OFFICE,       // Pochta bo'limida
    IN_TRANSIT,           // Yo'lda (Saralash markazidan kuryerga tarqatilyapti)
    OUT_FOR_DELIVERY,     // Kuryerda (Yetkazilmoqda)
    DELIVERED,            // Oddiy topshirildi
    DELIVERED_SAFE_DROP   // Xavfsiz joyga qoldirildi
}