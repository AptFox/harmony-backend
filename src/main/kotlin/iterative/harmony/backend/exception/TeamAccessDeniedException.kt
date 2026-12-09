package iterative.harmony.backend.exception

class TeamAccessDeniedException(teamId: Long, userId: String) :
    RuntimeException("User: $userId is not on the same franchise as teamId: $teamId")
