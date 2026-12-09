package dev.samandar.uzpost.smart_safe_drop_feature.domain.model


/**
 * Smart Safe Drop (Aqlli xavfsiz qoldirish) funksiyasi uchun asosiy Domain Model.
 * Bu model mijoz ilovasida ham, kuryer ilovasida ham markaziy o'rin tutadi.
 */
data class SafeDropInfo(
    val isAllowed: Boolean = false,              // Mijoz ruxsat berganmi? (Default: false)
    val instruction: String? = null,             // Mijoz ko'rsatmasi (Masalan: "Darvoza yoniga")

    // Quyidagi maydonlar kuryer jo'natmani qoldirgandan so'ng to'ldiriladi:
    val proofImageUrl: String? = null,           // Kuryer olgan rasm URL manzili
    val dropLatitude: Double? = null,            // Qoldirilgan joy koordinatasi (Kenglik)
    val dropLongitude: Double? = null,           // Qoldirilgan joy koordinatasi (Uzunlik)
    val droppedAtTimestamp: Long? = null         // Qoldirilgan aniq vaqt (Millisekundlarda saqlash tavsiya etiladi)
)