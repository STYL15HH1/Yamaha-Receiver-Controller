package com.styl15hh1.rn301controller.data.model

import java.math.BigDecimal

/** Local presentation key; receiver identifiers and wire metadata are never renamed. */
data class PresetStation(val number: Int, val band: TunerBand, val hz: Long) {
    init { require(number in 1..40 && hz > 0) }
    companion object {
        fun frequency(band: TunerBand, frequency: ReceiverFrequency?): Long? { return try {
            val f = frequency ?: return null
            val multiplier = when (f.unit) { "MHz" -> 6; "kHz" -> 3; "Hz" -> 0; else -> return null }
            BigDecimal.valueOf(f.value.toLong(), f.exponent).movePointRight(multiplier).longValueExact()
                .takeIf { if (band == TunerBand.FM) it in 1_000_000L..200_000_000L else it in 1_000L..3_000_000L }
        } catch (_: ArithmeticException) { null } }
        fun current(info: TunerStatus?): PresetStation? {
            val number = info?.preset?.takeIf { it in 1..40 } ?: return null
            val band = TunerBand.entries.firstOrNull { it.name == info.band } ?: return null
            return frequency(band, info.frequency)?.let { PresetStation(number, band, it) }
        }
        fun stored(preset: TunerPreset): PresetStation? {
            if (preset.number !in 1..40) return null
            // Reuse the existing receiver-title interpretation, without parsing XML here.
            val text = preset.presentation(null).frequency ?: return null
            val band = if (text.endsWith(" MHz")) TunerBand.FM else if (text.endsWith(" kHz")) TunerBand.AM else return null
            val hz = try { BigDecimal(text.substringBefore(' ')).movePointRight(if (band == TunerBand.FM) 6 else 3).longValueExact() }
                catch (_: NumberFormatException) { return null } catch (_: ArithmeticException) { return null }
            return hz.takeIf { it > 0 }?.let { PresetStation(preset.number, band, it) }
        }
    }
}

object StationName {
    const val MAX_CODE_POINTS = 40
    /** Null is invalid; empty means remove. Validate controls before trimming. */
    fun normalized(raw: String): String? {
        if (raw.codePoints().anyMatch { Character.isISOControl(it) || it in 0xD800..0xDFFF }) return null
        val text = raw.trim()
        return text.takeIf { it.codePointCount(0, it.length) <= MAX_CODE_POINTS }
    }
}

data class ConfirmedRds(val station: PresetStation, val name: String)

/** Observes existing reads only; quarantine unchanged PS carried over from a different station. */
class RdsConfirmation {
    private var previous: ConfirmedRds? = null
    private var blockedName: String? = null
    private var lastStation: PresetStation? = null
    private var lastName: String? = null
    fun reset() { previous = null; blockedName = null; lastStation = null; lastName = null }
    fun invalidate() { previous = null }
    fun observe(info: TunerStatus): ConfirmedRds? {
        val key = PresetStation.current(info)
        val name = info.nowPlaying.station?.let(StationName::normalized)?.takeIf { it.isNotBlank() && it !in setOf("-", "--") }
        if (key != null && lastStation != null && lastStation != key) blockedName = lastName
        if (key != null) lastStation = key
        if (name != null) lastName = name
        if (key == null || key.band != TunerBand.FM || info.availability != "Ready" || info.tuned != true || info.tuningState != null || name == null) {
            previous = null
            // Empty RDS is evidence that the receiver has cleared its prior station text.
            if (name == null) blockedName = null
            return null
        }
        val current = ConfirmedRds(key, name)
        val confirmed = current == previous && name != blockedName
        if (name != blockedName) blockedName = null
        previous = current
        return current.takeIf { confirmed }
    }
}

fun rdsSuggestion(receiver: ReceiverStatus, tuner: TunerState, target: PresetStation, confirmed: ConfirmedRds?): String? =
    confirmed?.takeIf {
        receiver.connectionState == ConnectionState.CONNECTED && !receiver.stale && receiver.powerState == PowerState.ON &&
            receiver.currentSource?.id == "TUNER" && tuner.error == null && tuner.status?.availability == "Ready" &&
            target == it.station && PresetStation.current(tuner.status) == target && tuner.status.nowPlaying.station?.trim() == it.name
    }?.name
