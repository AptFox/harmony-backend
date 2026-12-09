package iterative.harmony.backend.controller.responses

data class PlayerEligibilityResponse(
    val playerId: Long,
    val playerName: String,
    val eligibleThrough: String?,
)
