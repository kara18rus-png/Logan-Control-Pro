package ru.logancontrol.pro

import java.util.Locale

/**
 * Alpha 9 voice-command parsing. Pure Kotlin so it can be unit tested independently.
 * Execution MUST be routed to existing working button handlers; this parser does not
 * claim that Yandex favourites or weather APIs are available.
 */
object SofiaCommands {
    enum class Action { PLAY, PAUSE, NEXT, PREVIOUS, VOLUME_UP, VOLUME_DOWN,
        VOLUME_SET, FAVOURITE, WEATHER, ENGINE_TEMP, RPM, SPEED, UNKNOWN }
    data class Command(val action: Action, val value: Int? = null, val normalized: String)

    @JvmStatic fun parse(recognized: String?): Command {
        val normalized = (recognized ?: "").lowercase(Locale.forLanguageTag("ru"))
            .replace('ё', 'е')
            .replace(Regex("[^\\p{L}\\p{N}% ]"), " ")
            .replace(Regex("\\s+"), " ").trim()
            .replace(Regex("^(эй )?софия( |$)"), "").trim()
        val action = when {
            normalized.matches(Regex("^(играй|играть|воспроизведи|включи музыку|продолжи)$")) -> Action.PLAY
            normalized.matches(Regex("^(пауза|поставь на паузу|останови музыку|стоп)$")) -> Action.PAUSE
            normalized.matches(Regex("^(далее|следующий|следующая|следующий трек|переключи|вперед)$")) -> Action.NEXT
            normalized.matches(Regex("^(назад|предыдущий|предыдущая|предыдущий трек)$")) -> Action.PREVIOUS
            normalized.matches(Regex("^(громче|увеличь громкость)$")) -> Action.VOLUME_UP
            normalized.matches(Regex("^(тише|уменьши громкость)$")) -> Action.VOLUME_DOWN
            normalized.matches(Regex("^(добавь|добавь в избранное|в избранное|лайк)$")) -> Action.FAVOURITE
            normalized.matches(Regex("^(погода|какая погода|прогноз погоды)$")) -> Action.WEATHER
            normalized.matches(Regex("^(температура двигателя|температура мотора)$")) -> Action.ENGINE_TEMP
            normalized.matches(Regex("^(обороты|обороты двигателя)$")) -> Action.RPM
            normalized.matches(Regex("^(скорость|какая скорость)$")) -> Action.SPEED
            normalized.matches(Regex("^громкость (\\d{1,3})( процент(ов|а)?)?%?$")) -> Action.VOLUME_SET
            else -> Action.UNKNOWN
        }
        val value = if (action == Action.VOLUME_SET)
            Regex("\\d{1,3}").find(normalized)?.value?.toIntOrNull()?.takeIf { it in 0..100 }
            else null
        return if (action == Action.VOLUME_SET && value == null)
            Command(Action.UNKNOWN, null, normalized)
        else Command(action, value, normalized)
    }
}
