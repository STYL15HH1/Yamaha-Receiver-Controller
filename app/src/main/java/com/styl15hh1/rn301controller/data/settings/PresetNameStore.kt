package com.styl15hh1.rn301controller.data.settings

import com.styl15hh1.rn301controller.data.model.*
import java.util.UUID
import java.util.Base64
import java.security.MessageDigest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LocalReceiverProfile(val id: String, val name: String, val udnHash: String? = null)
data class StationLabelKey(val receiver: String, val station: PresetStation)
data class PresetNamesState(val profiles: List<LocalReceiverProfile> = emptyList(), val labels: Map<StationLabelKey, String> = emptyMap()) {
    fun name(receiver: String?, station: PresetStation?): String? =
        if (receiver == null || station == null) null else labels[StationLabelKey(receiver, station)]
    fun activeName(receiver: String?, tuner: TunerState): String? {
        val key = PresetStation.current(tuner.status) ?: return null
        // A successful authoritative list can contradict cached live station metadata.
        val stored = tuner.presets.firstOrNull { it.number == key.number }?.let(PresetStation::stored)
        if (tuner.presetsLoaded && stored != null && stored != key) return null
        return name(receiver, key)
    }
}

/** Uses the existing private SettingsStore. Retains mismatched keys; never deletes on refresh. */
class PresetNameStore(private val store: SettingsStore) {
    private fun encode(value: String) = Base64.getEncoder().encodeToString(value.toByteArray(Charsets.UTF_8))
    private fun decode(value: String) = String(Base64.getDecoder().decode(value), Charsets.UTF_8)
    private val mutable = MutableStateFlow(read())
    val state = mutable.asStateFlow()
    private fun read(): PresetNamesState {
        val profiles = store.read("preset_profiles_v1").orEmpty().lineSequence().mapNotNull { line ->
            runCatching {
                val parts = line.split('|'); require(parts.size == 3)
                val id = UUID.fromString(parts[0]).toString()
                val name = StationName.normalized(decode(parts[2]))?.takeIf(String::isNotBlank) ?: error("Invalid name")
                LocalReceiverProfile(id, name, parts[1].takeIf { it.matches(Regex("[0-9a-f]{64}")) })
            }.getOrNull()
        }.distinctBy { it.id }.toList()
        val labels = store.read("preset_names_v1").orEmpty().lineSequence().mapNotNull { line ->
            runCatching {
                val parts = line.split('|'); require(parts.size == 5 && profiles.any { it.id == parts[0] })
                val key = PresetStation(parts[1].toInt(), TunerBand.valueOf(parts[2]), parts[3].toLong())
                val name = StationName.normalized(decode(parts[4]))?.takeIf(String::isNotBlank) ?: error("Invalid name")
                StationLabelKey(parts[0], key) to name
            }.getOrNull()
        }.toMap()
        return PresetNamesState(profiles, labels)
    }
    fun createProfile(name: String, udn: String? = null): String? {
        val clean = StationName.normalized(name)?.takeIf(String::isNotBlank) ?: return null
        val hash = udnHash(udn)
        if (hash != null) mutable.value.profiles.firstOrNull { it.udnHash == hash }?.let { return it.id }
        val profile = LocalReceiverProfile(UUID.randomUUID().toString(), clean, hash)
        val next = mutable.value.copy(profiles = mutable.value.profiles + profile)
        try { store.write("preset_profiles_v1", next.profiles.joinToString("\n") { "${it.id}|${it.udnHash.orEmpty()}|${encode(it.name)}" }) } catch (_: Exception) { return null }
        mutable.value = next
        return profile.id
    }
    fun bindIdentity(id: String, udn: String?): Boolean {
        val hash = udnHash(udn) ?: return mutable.value.profiles.any { it.id == id }
        val profile = mutable.value.profiles.firstOrNull { it.id == id } ?: return false
        if (profile.udnHash != null && profile.udnHash != hash) return false
        if (mutable.value.profiles.any { it.id != id && it.udnHash == hash }) return false
        val next = mutable.value.copy(profiles=mutable.value.profiles.map { if(it.id==id) it.copy(udnHash=hash) else it })
        try { store.write("preset_profiles_v1", next.profiles.joinToString("\n") { "${it.id}|${it.udnHash.orEmpty()}|${encode(it.name)}" }) } catch (_: Exception) { return false }
        mutable.value=next
        return true
    }
    fun identifiedProfile(udn: String?): String? = udnHash(udn)?.let { hash -> mutable.value.profiles.firstOrNull { it.udnHash == hash }?.id }
    fun save(receiver: String, station: PresetStation, raw: String): Boolean {
        val name = StationName.normalized(raw) ?: return false
        if (mutable.value.profiles.none { it.id == receiver }) return false
        val key = StationLabelKey(receiver, station)
        val labels = mutable.value.labels.toMutableMap().apply { if (name.isEmpty()) remove(key) else put(key, name) }
        try { store.write("preset_names_v1", labels.entries.joinToString("\n") { (k, v) -> "${k.receiver}|${k.station.number}|${k.station.band}|${k.station.hz}|${encode(v)}" }) } catch (_: Exception) { return false }
        mutable.value = mutable.value.copy(labels = labels)
        return true
    }
    companion object {
        fun udnHash(udn: String?): String? {
            val value = udn?.trim()?.lowercase(java.util.Locale.ROOT)?.takeIf { it.startsWith("uuid:") && it.length in 10..256 } ?: return null
            return MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
        }
    }
}
