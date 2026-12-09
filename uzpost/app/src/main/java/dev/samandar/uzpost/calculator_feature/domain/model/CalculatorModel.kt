package dev.samandar.uzpost.calculator_feature.domain.model

data class ParcelCalculationRequest(
    val fromAddress    : String,
    val toAddress      : String,
    val weightGram     : Int,
    val parcelType     : ParcelType = ParcelType.POSILKA,
    // Optional AR dimensions (cm)
    val lengthCm       : Float? = null,
    val widthCm        : Float? = null,
    val heightCm       : Float? = null
)

data class ParcelCalculationResult(
    val estimatedPrice      : Long,         // UZS
    val currency            : String = "UZS",
    val billedWeightGram    : Int,          // The weight actually billed
    val isBilledByVolume    : Boolean,      // true → volumetric weight used
    val volumetricWeightGram: Int?          // null if no AR measurement
)


enum class ParcelType(val label: String, val maxWeightGram: Int) {
    POSILKA("Posilka", 30_000),
    BIR_QADAM_QOPSIZ("Bir Qadam - Qopsiz", 30_000),
    MAYDA_PAKET("Mayda paketlar", 2_000),
    XAT("Xat", 2_000), // Rasmiy qoidaga ko'ra xat 2 kg gacha bo'lishi mumkin
    BANDEROL("Banderol", 5_000),
    POCHTOMAT("Pochtomat", 30_000)
}