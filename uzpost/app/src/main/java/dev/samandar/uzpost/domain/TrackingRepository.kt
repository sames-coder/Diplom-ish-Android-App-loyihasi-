package dev.samandar.uzpost.domain


interface TrackingRepository {
    suspend fun track(code: String): Result<TrackingInfo>
}

interface FinanceRepository {
    suspend fun getCards(): Result<List<CardInfo>>
}