package dev.samandar.uzpost.domain.model

/**
 * Mijozning profil ma'lumotlari modeli.
 */
data class ClientUser(
    val uid: String,         // Firebase Authentication dan olingan UID
    val phoneNumber: String, // Ro'yxatdan o'tgan telefon raqami
    val fullName: String,    // Foydalanuvchi ismi
    val pochtaId: String     // Bazadagi unikal Pochta-ID (odatda UID bilan bir xil)
) {
    /**
     * 🔥 DINAMIK TOKEN: Bu QR-kod skanerlanganda kuryerga ko'rinadigan matn.
     * Xavfsizlik uchun UID va joriy vaqtni (Timestamp) birlashtiramiz.
     */
    val dynamicToken: String
        get() = "${pochtaId}_${System.currentTimeMillis()}"
}