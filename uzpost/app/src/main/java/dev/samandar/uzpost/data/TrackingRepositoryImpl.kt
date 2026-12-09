package dev.samandar.uzpost.data

import dev.samandar.uzpost.domain.CardInfo
import dev.samandar.uzpost.domain.FinanceRepository
import dev.samandar.uzpost.domain.TrackingRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import dev.samandar.uzpost.domain.TrackingInfo
import dev.samandar.uzpost.domain.TrackingStatus

// ─── Tracking ─────────────────────────────────────────────────────────────────

class TrackingRepositoryImpl @Inject constructor() : TrackingRepository {
    override suspend fun track(code: String): Result<TrackingInfo> {
        delay(800) // simulate network
        return Result.success(
            TrackingInfo(
                trackCode    = code,
                status       = TrackingStatus.IN_TRANSIT,
                description  = "Jo'natma yo'lda",
                lastLocation = "Toshkent pochta markazi",
                updatedAt    = "2025-01-15 14:30"
            )
        )
    }
}


// ─── Finance ─────────────────────────────────────────────────────────────────

class FinanceRepositoryImpl @Inject constructor() : FinanceRepository {
    override suspend fun getCards(): Result<List<CardInfo>> {
        delay(400)
        return Result.success(
            listOf(
                CardInfo("1", "**** 4321", "ALISHER KARIMOV", 2_500_000L),
                CardInfo("2", "**** 8765", "ALISHER KARIMOV", 850_000L)
            )
        )
    }
}