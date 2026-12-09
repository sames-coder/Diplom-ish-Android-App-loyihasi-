package dev.samandar.uzpost.calculator_feature.domain.repository

import dev.samandar.uzpost.calculator_feature.domain.model.ParcelCalculationRequest
import dev.samandar.uzpost.calculator_feature.domain.model.ParcelCalculationResult


interface ParcelRepository {
    suspend fun calculatePrice(request: ParcelCalculationRequest): Result<ParcelCalculationResult>
}