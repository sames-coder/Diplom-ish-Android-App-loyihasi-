package dev.samandar.uzpost.smart_safe_drop_feature.domain.model

/**
 * Jo'natmaning barcha mumkin bo'lgan holatlari (Lifecycle).
 * Ushbu statuslar ilovadagi "Kuzatish" (Tracking) ekranida mijozga ko'rsatiladi.
 */
enum class OrderStatus(val label: String, val description: String) {
    CREATED("Yaratildi", "Jo'natma tizimga kiritildi"),
    AT_POST_OFFICE("Pochta bo'limida", "Jo'natma qabul qilindi"),
    IN_TRANSIT("Yo'lda", "Saralash markaziga yuborildi"),
    OUT_FOR_DELIVERY("Kuryerda", "Kuryer manzilga olib boryapti"),

    // Ikkala oxirgi holat ham "Yetkazilgan" hisoblanadi
    DELIVERED("Yetkazildi", "Qo'lga topshirildi"),
    DELIVERED_SAFE_DROP("Safe Drop", "Xavfsiz joyga qoldirildi")
}