package dev.samandar.uzpost.domain


// ─── Tracking ────────────────────────────────────────────────────────────────

data class TrackingInfo(
    val trackCode    : String,
    val status       : TrackingStatus,
    val description  : String,
    val lastLocation : String,
    val updatedAt    : String
)

enum class TrackingStatus { IN_TRANSIT, DELIVERED, WAITING, RETURNED }

// ─── Finance ─────────────────────────────────────────────────────────────────

data class CardInfo(
    val id         : String,
    val maskedPan  : String,   // e.g. "**** 1234"
    val holderName : String,
    val balance    : Long,     // UZS
    val currency   : String = "UZS"
)