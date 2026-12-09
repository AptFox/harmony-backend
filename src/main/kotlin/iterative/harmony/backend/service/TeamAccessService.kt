package iterative.harmony.backend.service

import iterative.harmony.backend.exception.TeamAccessDeniedException
import iterative.harmony.backend.exception.TeamNotFoundException
import iterative.harmony.backend.model.Team
import iterative.harmony.backend.repository.PlayerRepository
import iterative.harmony.backend.repository.TeamRepository
import iterative.harmony.backend.repository.UserRepository
import java.util.UUID
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class TeamAccessService {
    @Autowired private lateinit var teamRepository: TeamRepository
    @Autowired private lateinit var playerRepository: PlayerRepository
    @Autowired private lateinit var userRepository: UserRepository

    /** Returns the team if the user plays on a team in the same franchise, otherwise throws. */
    fun requireFranchiseMember(teamId: Long, userId: String): Team {
        val team = teamRepository.findById(teamId).orElseThrow { TeamNotFoundException(teamId) }
        val user = userRepository.getReferenceById(UUID.fromString(userId))
        val viewer = playerRepository.findByUserAndOrganization(user, team.organization)
        val viewerFranchiseId = viewer.map { it.team?.franchise?.id }.orElse(null)

        if (viewerFranchiseId == null || viewerFranchiseId != team.franchise.id) {
            throw TeamAccessDeniedException(teamId, userId)
        }
        return team
    }
}
