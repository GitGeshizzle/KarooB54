package io.github.gitgeshizzle.karoob54.demo

/**
 * The demo light's states, as the raw protocol messages a real light would stream.
 * Beam ($B) comes before runtime ($S) so the runtime is matched to the active mode.
 */
enum class DemoScenario(val id: String, val messages: List<String>) {
    NORMAL("normal", status(percent = 80, beam = "2", runtimeMin = 300)),
    LOW("low", status(percent = 12, beam = "2", runtimeMin = 45)),
    MAX("max", status(percent = 70, beam = "H", runtimeMin = 210)),
    CHARGING("charging", status(percent = 50, beam = "c", runtimeMin = null)),
    RESERVE("reserve", status(percent = 5, beam = "r", runtimeMin = 150)),
    DISCONNECTED("disconnected", emptyList()),
    ;

    companion object {
        fun byId(id: String?): DemoScenario? = entries.firstOrNull { it.id == id }
    }
}

private fun status(percent: Int, beam: String, runtimeMin: Int?): List<String> = buildList {
    add("\$L%05d".format(percent * 256))
    add("\$B$beam")
    if (runtimeMin != null) add("\$S$beam%08d".format(runtimeMin))
    add("\$Q12100")
    add("\$G+025")
    add("\$Y0012")
}
