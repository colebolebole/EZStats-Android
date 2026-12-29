package com.ezstats.android.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.HeatPump
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Microwave
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector
import com.ezstats.android.data.DayPhase
import com.ezstats.android.data.Device
import kotlin.math.abs
import kotlin.math.roundToInt

/** The server stores every temperature in °F; this shows them in the server's units. */
class UnitFmt(val celsius: Boolean) {
    val symbol get() = if (celsius) "C" else "F"

    fun show(f: Double) = if (celsius) (f - 32) * 5 / 9 else f

    fun whole(f: Double?) = if (f == null) "–" else "${show(f).roundToInt()}°"

    fun one(f: Double?) = if (f == null) "–" else "%.1f".format(show(f))

    /** A thermostat target: whole degrees in °F, a decimal in °C. */
    fun target(f: Double): String {
        val v = show(f)
        return if (celsius) "%.1f".format(v) else if (abs(v - v.roundToInt()) < 0.05) "${v.roundToInt()}" else "%.1f".format(v)
    }

    fun speed(ms: Double?) = when {
        ms == null -> "–"
        celsius -> "${(ms * 3.6).roundToInt()} km/h"
        else -> "${(ms * 2.236936).roundToInt()} mph"
    }

    /** Just the number of [speed], and its unit, for layouts that set them in different sizes. */
    fun speedValue(ms: Double?) = when {
        ms == null -> "–"
        celsius -> "${(ms * 3.6).roundToInt()}"
        else -> "${(ms * 2.236936).roundToInt()}"
    }

    val speedUnit get() = if (celsius) "km/h" else "mph"

    /** A stored whole °F moved by one shown degree. */
    fun stepF(f: Int, direction: Int): Int =
        if (!celsius) f + direction else (((show(f.toDouble()).roundToInt() + direction) * 9.0 / 5 + 32).roundToInt())

    /** A whole-°F value as shown. */
    fun wholeF(f: Int) = "${show(f.toDouble()).roundToInt()}°$symbol"
}

val LocalUnits = compositionLocalOf { UnitFmt(false) }

/**
 * A screen with little height to spare: a phone on its side, or a small window. Big headers, heroes and the dial
 * shrink there so the content still fits.
 */
@androidx.compose.runtime.Composable
@androidx.compose.runtime.ReadOnlyComposable
fun isShortScreen(): Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 520
val LocalWritable = compositionLocalOf { false }

fun cap(s: String) = s.replace('_', ' ').replaceFirstChar { it.uppercase() }

fun plural(n: Int, one: String, many: String = one + "s") = "$n ${if (n == 1) one else many}"

val TYPE_NAME = mapOf(
    "room" to "Thermostat",
    "pool" to "Pool thermostat",
    "heat_pump" to "Heat pump",
    "air_conditioner" to "Air conditioner",
    "furnace" to "Furnace",
    "boiler" to "Boiler",
    "pool_heat_pump" to "Pool heat pump",
    "dehumidifier" to "Dehumidifier",
    "humidifier" to "Humidifier",
    "air_purifier" to "Air purifier",
    "fridge" to "Fridge",
    "deep_freezer" to "Deep freezer",
    "refrigerator" to "Refrigerator",
    "mini_fridge" to "Mini fridge",
    "oven" to "Oven",
    "convection_oven" to "Convection oven",
    "air" to "Air vent",
    "water" to "Water vent",
    "thermometer" to "Thermometer",
    "hygrometer" to "Hygrometer",
    "thermo_hygrometer" to "Thermo-hygrometer",
    "temperature_sensor" to "Temperature sensor",
    "humidity_sensor" to "Humidity sensor",
    "temperature_humidity_sensor" to "Temperature and humidity sensor",
    "weather_sensor" to "Weather sensor",
    "sensor_hub" to "Sensor hub",
    "rpm_monitor" to "RPM monitor",
    "settings_panel" to "Settings panel",
    "air_monitor" to "Air monitor",
    "air_sensor" to "Air sensor",
    "wind_sensor" to "Wind sensor",
    "car_climate" to "Vehicle climate",
)

/** A vehicle's climate modes (EZStats with MTVehicles), as the buttons say them. */
val CAR_MODES = listOf("auto", "cool", "heat")
val CAR_MODE_NAME = mapOf("auto" to "Auto", "cool" to "A/C", "heat" to "Heater")
val CAR_FANS = listOf("auto", "1", "2", "3")

fun carModeName(mode: String) = CAR_MODE_NAME[mode] ?: cap(mode)

val ATTENTION = mapOf(
    "no_units" to "No equipment linked",
    "no_vents" to "No vents linked",
    "units_off" to "Equipment switched off",
    "cant_keep_up" to "Can't keep up",
    "undersized" to "Undersized",
)

val SKY = mapOf("clear" to "Clear", "rain" to "Rain", "snow" to "Snow", "thunder" to "Thunderstorms")
val WIND = mapOf("calm" to "Calm", "breezy" to "Breezy", "windy" to "Windy", "gale" to "Gale")
val BAND = mapOf(
    "good" to "Good",
    "moderate" to "Moderate",
    "unhealthy_for_sensitive_groups" to "Unhealthy for sensitive groups",
    "unhealthy" to "Unhealthy",
    "very_unhealthy" to "Very unhealthy",
    "hazardous" to "Hazardous",
)
val UNIT_STATE = mapOf(
    "off" to "Off",
    "idle" to "Idle",
    "running" to "Running",
    "emptying" to "Emptying",
    "no_filter" to "No filter",
    "filter_spent" to "Filter spent",
)

/**
 * What the sky is called. A clear sky is "Sunny" in the daytime and "Clear" at sunrise, sunset and night; without a
 * [phase] (an older server doesn't send the time) it is "Clear" as before.
 */
fun skyName(sky: String, phase: DayPhase? = null) =
    if (sky == "clear" && phase == DayPhase.DAY) "Sunny" else SKY[sky] ?: cap(sky.ifBlank { "cloudy" })

fun skyIcon(sky: String, phase: DayPhase? = null): ImageVector = when (sky) {
    "rain" -> Icons.Rounded.WaterDrop
    "snow" -> Icons.Rounded.AcUnit
    "thunder" -> Icons.Rounded.FlashOn
    "clear" -> if (phase == DayPhase.NIGHT) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny
    else -> Icons.Rounded.Cloud
}

fun typeName(d: Device) = TYPE_NAME[d.type] ?: cap(d.type.ifBlank { "device" })

/** What a device is called: its owner's nickname, its own label, or what kind of thing it is. */
fun deviceName(d: Device) = d.nickname ?: d.label.ifBlank { null } ?: typeName(d)

/** Where a device is, as short phrases for the line under its name. */
fun deviceWhere(d: Device): String {
    val parts = mutableListOf<String>()
    if (d.nickname != null && d.label.isNotBlank()) parts += d.label
    if (!d.isThermostat && d.label.isBlank() && d.nickname != null) parts += typeName(d)
    val car = d.car
    if (car != null) {
        // A vehicle: which one it is (and its plate), and where, or that it is parked in a chunk that isn't loaded.
        parts += if (car.vehicleName.isNotBlank() && car.vehicleName != d.label) "${car.vehicleName} (${car.license})" else car.license
        parts += if (car.loaded) "${d.world} ${d.x}, ${d.y}, ${d.z}" else "not loaded"
        return parts.joinToString(" · ")
    }
    parts += "${d.world} ${d.x}, ${d.y}, ${d.z}"
    if (d.pool) parts += "pool"
    if (d.mini) parts += "mini"
    d.system?.let { parts += "system $it" }
    return parts.joinToString(" · ")
}

/** A picture of what a device is. */
fun deviceIcon(d: Device): ImageVector = when (d.type) {
    "room" -> Icons.Rounded.Thermostat
    "pool", "pool_heat_pump" -> Icons.Rounded.Pool
    "heat_pump" -> Icons.Rounded.HeatPump
    "air_conditioner" -> Icons.Rounded.AcUnit
    "furnace" -> Icons.Rounded.LocalFireDepartment
    "boiler" -> Icons.Rounded.Whatshot
    "dehumidifier", "humidifier", "hygrometer", "humidity_sensor" -> Icons.Rounded.WaterDrop
    "air_purifier", "air_monitor", "air_sensor", "air", "wind_sensor" -> Icons.Rounded.Air
    "fridge", "refrigerator", "mini_fridge" -> Icons.Rounded.Kitchen
    "oven", "convection_oven" -> Icons.Rounded.Microwave
    "deep_freezer" -> Icons.Rounded.AcUnit
    "water" -> Icons.Rounded.Waves
    "sensor_hub" -> Icons.Rounded.Hub
    "rpm_monitor" -> Icons.Rounded.Speed
    "car_climate" -> Icons.Rounded.DirectionsCar
    "settings_panel" -> Icons.Rounded.Settings
    "thermometer", "temperature_sensor", "thermo_hygrometer", "temperature_humidity_sensor" -> Icons.Rounded.DeviceThermostat
    else -> if (d.isThermostat) Icons.Rounded.Thermostat else Icons.Rounded.Sensors
}

// --- ovens (EZVac-NEXT) -------------------------------------------------------------------------------------------

// EZVac-NEXT's own numbers: an oven's range, and how far below its target it still counts as preheating.
const val OVEN_MIN_F = 200
const val OVEN_MAX_F = 500
private const val OVEN_PREHEATING_BELOW_F = 25

/** The next oven target up or down, in °F: the next 25 °F, as in game, or the next 10 °C. */
fun ovenStepF(f: Int, direction: Int, units: UnitFmt): Int {
    val size = if (units.celsius) 10 else 25
    val shown = units.show(f.toDouble()).roundToInt()
    val next = (if (direction > 0) Math.floorDiv(shown, size) + 1 else Math.floorDiv(shown - 1, size)) * size
    return (if (units.celsius) (next * 9.0 / 5 + 32).roundToInt() else next).coerceIn(OVEN_MIN_F, OVEN_MAX_F)
}

/** Its element is on and it is still well below its target. */
fun ovenPreheating(d: Device): Boolean =
    d.powered && d.state == "running" && d.insideF != null && d.setpoint != null && d.insideF < d.setpoint - OVEN_PREHEATING_BELOW_F

/**
 * What an oven is doing, in the words of its sign in game. Its "running" only means the element is on, and a hot oven
 * mostly bakes with it off, so this goes by the food and the temperature instead.
 */
fun ovenStatus(d: Device): String = when {
    !d.powered -> "Off"
    d.oven?.doorOpen == true -> "Door open"
    ovenPreheating(d) -> "Preheating"
    d.oven?.baking == true -> "Baking"
    else -> "Ready"
}

/** Food that is baking, or half-baked food waiting for the oven to be hot again: "Baking", "Baking paused", or null for neither. */
fun ovenFood(d: Device): String? {
    val oven = d.oven ?: return null
    return if (oven.baking) "Baking" else if (oven.progress > 0) "Baking paused" else null
}

/** The line under the temperature on an oven's tile. */
fun ovenLine(d: Device, units: UnitFmt): String {
    val target = d.setpoint?.let { units.wholeF(it) }
    val food = ovenFood(d)
    return when {
        d.oven?.doorOpen == true -> "Door open"
        !d.powered -> "Off"
        ovenPreheating(d) -> "Preheating to $target"
        food != null -> "$food · ${((d.oven?.progress ?: 0.0).coerceIn(0.0, 1.0) * 100).toInt()}%"
        else -> if (target != null) "Ready · $target" else "Ready"
    }
}

/** The line under a purifier's AQI on its tile: how good that is (or that there is none) and its fan. */
fun purifierLine(d: Device): String = listOfNotNull(
    d.air?.let { BAND[it.band] ?: it.band } ?: "No reading",
    d.fanMode?.let { "fan $it" },
).joinToString(" · ")

/**
 * Why a purifier has no AQI, when that is because nobody is near it: EZvac only sends one for an unloaded chunk from
 * EZVac-NEXT 1.1.1 on. Null when it has a reading, or is loaded and just hasn't measured yet.
 */
fun purifierNoReading(d: Device): String? =
    if (d.air == null && !d.loaded) "Nobody is near it. Seeing its AQI from afar needs EZVac-NEXT 1.1.1 or newer on the server." else null

/** "Good evening": the dashboard's greeting. */
fun greeting(hour: Int) = when (hour) {
    in 5..11 -> "Good morning"
    in 12..17 -> "Good afternoon"
    else -> "Good evening"
}

// --- how long a thermostat has been heating or cooling (EZvac Pilot 8+) -------------------------------------------

/** "under a minute", "12 min", "2 h 5 min", "1 d 3 h". */
fun spanText(minutes: Long): String {
    if (minutes < 1) return "under a minute"
    if (minutes < 60) return "$minutes min"
    val hours = minutes / 60
    if (hours < 24) return "$hours h ${minutes % 60} min"
    return "${hours / 24} d ${hours % 24} h"
}

/** A time of day in this phone's time zone, with the date when it wasn't today. */
fun clockText(
    epochMs: Long,
    now: java.time.Instant = java.time.Instant.now(),
    zone: java.time.ZoneId = java.time.ZoneId.systemDefault(),
): String {
    val at = java.time.Instant.ofEpochMilli(epochMs).atZone(zone)
    val time = java.time.format.DateTimeFormatter.ofLocalizedTime(java.time.format.FormatStyle.SHORT)
    return if (at.toLocalDate() == now.atZone(zone).toLocalDate()) at.format(time)
    else at.format(java.time.format.DateTimeFormatter.ofPattern("MMM d")) + " " + at.format(time)
}

/** "Cooling for 12 min": how long it has been in its mode. Null when it is off or EZvac doesn't say (before Pilot 8). */
fun modeLine(d: Device): String? {
    val minutes = d.modeMinutes ?: return null
    if (!d.enabled) return null
    val word = when (d.mode) { "heating" -> "Heating"; "cooling" -> "Cooling"; "idle" -> "Idle"; else -> cap(d.mode) }
    return "$word for ${spanText(minutes)}"
}

/** One line of a thermostat's log: "Heated for 3 min · 11:44 PM", how long it ran and when it stopped. */
fun runText(
    r: com.ezstats.android.data.Run,
    now: java.time.Instant = java.time.Instant.now(),
    zone: java.time.ZoneId = java.time.ZoneId.systemDefault(),
): String {
    val word = if (r.mode == "heating") "Heated" else "Cooled"
    return "$word for ${spanText(maxOf(0L, r.endedAt - r.startedAt) / 60_000)} · ${clockText(r.endedAt, now, zone)}"
}
