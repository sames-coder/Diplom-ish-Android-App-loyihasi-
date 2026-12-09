package dev.samandar.uzpost.calculator_feature.data

import dev.samandar.uzpost.calculator_feature.domain.model.ParcelCalculationRequest
import dev.samandar.uzpost.calculator_feature.domain.model.ParcelCalculationResult
import dev.samandar.uzpost.calculator_feature.domain.model.ParcelType
import dev.samandar.uzpost.calculator_feature.domain.repository.ParcelRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

// ─── Parcel Calculation ───────────────────────────────────────────────────────

class ParcelRepositoryImpl @Inject constructor() : ParcelRepository {

    override suspend fun calculatePrice(request: ParcelCalculationRequest): Result<ParcelCalculationResult> {
        delay(600) // Tarmoqni simulyatsiya qilish (Loading animatsiyasi ko'rinishi uchun)

        // 1. Hajmiy vaznni hisoblash (Agar AR ishlatilgan bo'lsa)
        val volumetricWeightGram = if (request.lengthCm != null && request.widthCm != null && request.heightCm != null) {
            ((request.lengthCm * request.widthCm * request.heightCm) / 5f).toInt()
        } else {
            0
        }

        // 2. Qaysi vazn kattaligini aniqlab olamiz (Mijoz uchun eng asosiysi)
        val billedWeight = maxOf(request.weightGram, volumetricWeightGram)

        // 3. Asosiy narxni jo'natma turiga qarab hisoblaymiz
        val price = calculateDomesticPrice(billedWeight, request.parcelType)

        // Natijani UI qatlamiga jo'natamiz
        return Result.success(
            ParcelCalculationResult(
                estimatedPrice       = price,
                billedWeightGram     = billedWeight,
                isBilledByVolume     = volumetricWeightGram > request.weightGram,
                volumetricWeightGram = if (volumetricWeightGram > 0) volumetricWeightGram else null
            )
        )
    }

    /**
     * Jo'natma turiga qarab tariflarni hisoblash (Optimal yondashuv)
     */
    private fun calculateDomesticPrice(weightGram: Int, type: ParcelType): Long {

        // Universal hisoblash formulasi (DRY qoidasi):
        // 1 kg gacha asosiy narx, undan oshgan har 1 kg (hatto 1 gr oshsa ham) uchun qo'shimcha narx
        fun calc(basePrice: Long, extraPricePerKg: Long): Long {
            if (weightGram <= 1000) return basePrice

            val extraWeight = weightGram - 1000
            val extraKg = (extraWeight + 999) / 1000 // Yuqoriga yaxlitlash formulasi

            return basePrice + (extraKg * extraPricePerKg)
        }

        // Turlar bo'yicha narxlarni taqsimlaymiz
        return when (type) {
            ParcelType.POSILKA          -> calc(basePrice = 24_000L, extraPricePerKg = 9_000L)
            ParcelType.BIR_QADAM_QOPSIZ -> calc(basePrice = 15_000L, extraPricePerKg = 3_000L)
            ParcelType.MAYDA_PAKET      -> calc(basePrice = 32_300L, extraPricePerKg = 14_300L)
            ParcelType.XAT              -> calc(basePrice = 32_300L, extraPricePerKg = 14_300L)
            ParcelType.POCHTOMAT        -> calc(basePrice = 15_000L, extraPricePerKg = 3_000L)

            // Banderol tarifi ochiq manbalarda mayda paket bilan bir xil yuritiladi.
            // Agar aniq raqam topsangiz, shu yerni tahrirlaysiz:
            ParcelType.BANDEROL         -> calc(basePrice = 32_300L, extraPricePerKg = 14_300L)
        }
    }
}