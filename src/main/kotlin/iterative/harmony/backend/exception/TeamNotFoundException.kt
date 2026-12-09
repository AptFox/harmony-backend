package iterative.harmony.backend.exception

class TeamNotFoundException(teamId: Long) :
    RuntimeException("Could not find team with teamId: $teamId")
