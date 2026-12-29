package iterative.harmony.backend.model

import iterative.harmony.backend.model.base.LongEntity
import jakarta.persistence.*
import java.time.Instant

/** When a user last confirmed their weekly availability; each user has at most one. */
@Entity
@Table(name = "weekly_availability_confirmations")
data class WeeklyAvailabilityConfirmation(
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id") val user: User,
    var confirmedAt: Instant,
) : LongEntity()
