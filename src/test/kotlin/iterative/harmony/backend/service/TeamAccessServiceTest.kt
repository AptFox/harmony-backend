package iterative.harmony.backend.service

import iterative.harmony.backend.exception.TeamAccessDeniedException
import iterative.harmony.backend.exception.TeamNotFoundException
import iterative.harmony.backend.model.Franchise
import iterative.harmony.backend.model.Organization
import iterative.harmony.backend.model.Player
import iterative.harmony.backend.model.SkillGroup
import iterative.harmony.backend.model.Team
import iterative.harmony.backend.model.User
import iterative.harmony.backend.model.base.LongEntity
import iterative.harmony.backend.repository.PlayerRepository
import iterative.harmony.backend.repository.TeamRepository
import iterative.harmony.backend.repository.UserRepository
import java.util.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.lenient
import org.mockito.Mockito.`when` as whenever
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class TeamAccessServiceTest {

    @Mock private lateinit var teamRepositoryMock: TeamRepository
    @Mock private lateinit var playerRepositoryMock: PlayerRepository
    @Mock private lateinit var userRepositoryMock: UserRepository

    @InjectMocks private lateinit var teamAccessService: TeamAccessService

    private fun <T : LongEntity> T.withId(id: Long): T {
        val field = LongEntity::class.java.getDeclaredField("id")
        field.isAccessible = true
        field.set(this, id)
        return this
    }

    private val org = Organization("Minor League Esports", "MLE", "America/New_York").withId(1)
    private val academy = SkillGroup(org, "Academy League", "AL", "url", null).withId(10)
    private val champion = SkillGroup(org, "Champion League", "CL", "url", null).withId(11)
    private val sharks = Franchise(org, "Sharks", "SHK", "url").withId(20)
    private val bears = Franchise(org, "Bears", "BRS", "url").withId(21)
    private val sharksAcademy = Team(org, academy, sharks, "AL Sharks").withId(30)
    private val sharksChampion = Team(org, champion, sharks, "CL Sharks").withId(31)
    private val bearsAcademy = Team(org, academy, bears, "AL Bears").withId(32)
    private val user =
        User(
            userId = UUID.randomUUID(),
            username = "someUser",
            displayName = "someUser",
            discordId = "111111111111111111",
            discordAvatarHash = null,
            timeZoneId = null,
            roles = emptySet(),
        )
    private val userId = user.userId.toString()

    @BeforeEach
    fun stubUserReference() {
        lenient().`when`(userRepositoryMock.getReferenceById(user.userId!!)).thenReturn(user)
    }

    private fun stubTeam(team: Team) {
        whenever(teamRepositoryMock.findById(team.id!!)).thenReturn(Optional.of(team))
    }

    private fun stubViewerOnTeam(team: Team?) {
        val viewer = Player("someUser", org, academy, team, user, teamRole = null).withId(100)
        whenever(playerRepositoryMock.findByUserAndOrganization(user, org))
            .thenReturn(Optional.of(viewer))
    }

    @Test
    fun `allows a viewer on the same team`() {
        stubTeam(sharksAcademy)
        stubViewerOnTeam(sharksAcademy)

        assertEquals(sharksAcademy, teamAccessService.requireFranchiseMember(30, userId))
    }

    @Test
    fun `allows a viewer on another team in the same franchise`() {
        stubTeam(sharksChampion)
        stubViewerOnTeam(sharksAcademy)

        assertEquals(sharksChampion, teamAccessService.requireFranchiseMember(31, userId))
    }

    @Test
    fun `denies a viewer from another franchise`() {
        stubTeam(bearsAcademy)
        stubViewerOnTeam(sharksAcademy)

        assertThrows<TeamAccessDeniedException> {
            teamAccessService.requireFranchiseMember(32, userId)
        }
    }

    @Test
    fun `denies a viewer with no team`() {
        stubTeam(sharksAcademy)
        stubViewerOnTeam(null)

        assertThrows<TeamAccessDeniedException> {
            teamAccessService.requireFranchiseMember(30, userId)
        }
    }

    @Test
    fun `denies a viewer with no player in the team's org`() {
        stubTeam(sharksAcademy)
        whenever(playerRepositoryMock.findByUserAndOrganization(user, org))
            .thenReturn(Optional.empty())

        assertThrows<TeamAccessDeniedException> {
            teamAccessService.requireFranchiseMember(30, userId)
        }
    }

    @Test
    fun `throws when the team does not exist`() {
        whenever(teamRepositoryMock.findById(99)).thenReturn(Optional.empty())

        assertThrows<TeamNotFoundException> { teamAccessService.requireFranchiseMember(99, userId) }
    }
}
