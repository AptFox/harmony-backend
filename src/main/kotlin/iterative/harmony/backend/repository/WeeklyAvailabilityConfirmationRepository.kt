package iterative.harmony.backend.repository

import iterative.harmony.backend.model.User
import iterative.harmony.backend.model.WeeklyAvailabilityConfirmation
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface WeeklyAvailabilityConfirmationRepository :
    JpaRepository<WeeklyAvailabilityConfirmation, Long> {
    fun findByUser(user: User): WeeklyAvailabilityConfirmation?
}
