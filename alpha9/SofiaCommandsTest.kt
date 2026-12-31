package ru.logancontrol.pro

/** Simple JVM smoke tests; run with Kotlin compiler and SofiaCommands.kt. */
object SofiaCommandsTest {
    @JvmStatic fun main(args: Array<String>) {
        val cases = mapOf(
            "София, далее" to SofiaCommands.Action.NEXT,
            "София, играть" to SofiaCommands.Action.PLAY,
            "София, пауза" to SofiaCommands.Action.PAUSE,
            "София, назад" to SofiaCommands.Action.PREVIOUS,
            "София, громче" to SofiaCommands.Action.VOLUME_UP,
            "София, тише" to SofiaCommands.Action.VOLUME_DOWN,
            "София, добавь в избранное" to SofiaCommands.Action.FAVOURITE,
            "София, погода" to SofiaCommands.Action.WEATHER,
            "София, температура двигателя" to SofiaCommands.Action.ENGINE_TEMP,
            "София, обороты" to SofiaCommands.Action.RPM,
            "София, скорость" to SofiaCommands.Action.SPEED,
            "София, непонятная команда" to SofiaCommands.Action.UNKNOWN
        )
        for ((spoken, expected) in cases) {
            check(SofiaCommands.parse(spoken).action == expected) { "Failed: $spoken" }
        }
        check(SofiaCommands.parse("София, громкость 50 процентов").value == 50)
        check(SofiaCommands.parse("София, громкость 101 процентов").action == SofiaCommands.Action.UNKNOWN)
        println("Sofia command parser tests passed")
    }
}
