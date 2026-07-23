package api

/**
 * The one place programs are registered with the system. Each program registered here shows up
 * in the "Program" dropdown and can be launched with "Run Program". See [LineFollowerProgram],
 * [HeatSeekerProgram], and [BallFinderProgram] for the programs themselves.
 */
object StudentPrograms {
    fun registerAll(registry: ProgramRegistry) {
        registry.register(LineFollowerProgram())
        registry.register(HeatSeekerProgram())
        registry.register(BallFinderProgram())
    }
}
