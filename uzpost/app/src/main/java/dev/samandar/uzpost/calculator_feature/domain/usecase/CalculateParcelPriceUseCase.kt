package dev.samandar.uzpost.calculator_feature.domain.usecase

import dev.samandar.uzpost.calculator_feature.domain.model.ParcelCalculationRequest
import dev.samandar.uzpost.calculator_feature.domain.model.ParcelCalculationResult
import dev.samandar.uzpost.calculator_feature.domain.repository.ParcelRepository
import javax.inject.Inject

// ─── Calculate Parcel Price ───────────────────────────────────────────────────

class CalculateParcelPriceUseCase @Inject constructor(
    private val repository: ParcelRepository
) {
    /**
     * Hajmiy vazn (Volumetric weight) formulasi:
     * L(cm) × W(cm) × H(cm) / 5000 = (kg). Buni grammga o'tkazish uchun 1000 ga ko'paytiramiz.
     * Qisqartirilgan, optimal formula: (L × W × H) / 5
     */
    suspend operator fun invoke(request: ParcelCalculationRequest): Result<ParcelCalculationResult> {

        // 1. Hajmiy vaznni GRAMMDA hisoblaymiz (Xato shu yerda to'g'rilandi!)
        val volumetricWeightGram = if (request.lengthCm != null && request.widthCm != null && request.heightCm != null) {
            ((request.lengthCm * request.widthCm * request.heightCm) / 5f).toInt()
        } else {
            null
        }

        // 2. Asosiy vaznni tanlaymiz (Tarozidagi yoki Hajmiy)
        val isBilledByVol = volumetricWeightGram != null && volumetricWeightGram > request.weightGram
        val billedWeight = if (isBilledByVol) volumetricWeightGram!! else request.weightGram

        // 3. Narxni hisoblash uchun Repository'ga faqat so'rovni yuboramiz
        return repository.calculatePrice(request).map { result ->
            // 4. Repository qaytargan narxga o'zimiz topgan to'g'ri vaznlarni qo'shib UI'ga qaytaramiz
            result.copy(
                billedWeightGram     = billedWeight,
                isBilledByVolume     = isBilledByVol,
                volumetricWeightGram = volumetricWeightGram
            )
        }
    }
}