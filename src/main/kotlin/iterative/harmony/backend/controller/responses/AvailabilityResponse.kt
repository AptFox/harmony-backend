package iterative.harmony.backend.controller.responses

import java.time.Instant

data class AvailabilityResponse(
    var weeklyAvailabilitySlots: List<WeeklyAvailabilitySlotResponse>,
    var timeOffs: List<TimeOffResponse>,
    var confirmedAt: Instant? = null,
)
