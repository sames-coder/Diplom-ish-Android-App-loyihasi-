package dev.samandar.uzpost.smart_safe_drop_feature.presentation.state


data class SafeDropState(
    val receiverPochtaId: String? = null, // Mijozning QR kodi ichidagi UID

    val isAllowed: Boolean = false,
    val instruction: String = "",
    val instructionError: String? = null, // Agar mijoz 50 ta harfdan ko'p yozsa xato beramiz
    val maxCharCount: Int = 50,

    val senderName: String = "",
    val senderPhone: String = "",
    val senderAddress: String = "", // Matnli manzil (masalan: "Chilonzor 3-kvartal")
    val senderLat: Double? = null,  // Xarita koordinatasi (Latitude)
    val senderLng: Double? = null,  // Xarita koordinatasi (Longitude)

    val receiverName: String = "",
    val receiverPhone: String = "",
    val receiverAddress: String = "",
    val receiverLat: Double? = null,
    val receiverLng: Double? = null,

    // 🔥 YANGI: Qo'shniga yoki mas'ul shaxsga qoldirish uchun
    val isLeaveWithPerson: Boolean = false,
    val contactName: String = "",
    val contactPhone: String = ""
)