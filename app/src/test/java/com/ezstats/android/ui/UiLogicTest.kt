package com.ezstats.android.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import com.ezstats.android.data.DayPhase
import com.ezstats.android.data.Device
import com.ezstats.android.data.dayPhaseOf
import com.ezstats.android.data.ForecastDay
import com.ezstats.android.data.Run
import com.ezstats.android.data.Station
import com.ezstats.android.data.Wind
import com.ezstats.android.ui.common.UnitFmt
import com.ezstats.android.ui.common.deviceWhere
import com.ezstats.android.ui.common.ovenFood
import com.ezstats.android.ui.common.ovenLine
import com.ezstats.android.ui.common.ovenStepF
import com.ezstats.android.ui.common.purifierLine
import com.ezstats.android.ui.common.purifierNoReading
import com.ezstats.android.ui.common.typeName
import com.ezstats.android.ui.dashboard.deviceStatus
import com.ezstats.android.ui.dashboard.deviceTone
import com.ezstats.android.ui.dashboard.remoteLeftText
import com.ezstats.android.ui.detail.targetRange
import com.ezstats.android.ui.theme.Tone
import com.ezstats.android.ui.common.Cell
import com.ezstats.android.ui.common.WidthClass
import com.ezstats.android.ui.common.deviceGridColumns
import com.ezstats.android.ui.common.gridSpans
import com.ezstats.android.ui.common.phoneGridColumns
import com.ezstats.android.ui.common.sidePaddingDp
import com.ezstats.android.ui.common.stationListColumns
import com.ezstats.android.ui.common.widthClassOf
import com.ezstats.android.ui.common.clockText
import com.ezstats.android.ui.common.modeLine
import com.ezstats.android.ui.common.runText
import com.ezstats.android.ui.common.skyIcon
import com.ezstats.android.ui.common.skyName
import com.ezstats.android.ui.common.spanText
import com.ezstats.android.ui.common.rubberBand
import com.ezstats.android.ui.weather.Sky
import com.ezstats.android.ui.weather.compassDegrees
import com.ezstats.android.ui.weather.forecastRange
import com.ezstats.android.ui.weather.orderStations
import com.ezstats.android.ui.weather.skyOf
import com.ezstats.android.ui.weather.todaySentence
import com.ezstats.android.ui.weather.weatherPages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** The logic behind the screens that doesn't need a screen: ordering, scales, sentences, springs. */
class UiLogicTest {

    private fun station(key: String, world: String = "world", working: Boolean = true, sky: String = "clear", label: String = key) = Station(
        key = key, label = label, world = world, x = 0, y = 64, z = 0,
        enabled = true, intact = true, working = working, lightning = 0,
        outdoorF = 60.0, wind = Wind(4.0, "breezy", "NW"), air = null,
        forecast = if (working) listOf(
            ForecastDay(0, 70.0, 50.0, sky, 0.6, 0.0, "Fog early", 30, null),
            ForecastDay(1, 80.0, 55.0, "rain", 0.8, 0.0, "", 30, null),
        ) else emptyList(),
    )

    @Test
    fun stationsNearYourThermostatsComeFirstAndIdleOnesLast() {
        val all = listOf(
            station("idle", working = false),
            station("b", world = "zeta"),
            station("a", world = "alpha"),
            station("mine", world = "zeta"),
        )
        val order = orderStations(all, mapOf("mine" to listOf("Living room")))
        assertEquals(listOf("mine", "a", "b", "idle"), order.map { it.key })
    }

    @Test
    fun weatherShowsEveryStationUntilYouStarSome() {
        val all = listOf(station("a"), station("b"), station("c"))
        assertEquals(listOf("a", "b", "c"), weatherPages(all, emptySet(), null, loaded = true).map { it.key })
        // Browsing means nothing while there are no favorites: you already see everything.
        assertEquals(listOf("a", "b", "c"), weatherPages(all, emptySet(), "b", loaded = true).map { it.key })
    }

    @Test
    fun onceYouHaveFavoritesTheWeatherPageShowsOnlyThose() {
        val all = listOf(station("a"), station("b"), station("c"))
        assertEquals(listOf("b", "c"), weatherPages(all, setOf("b", "c"), null, loaded = true).map { it.key })
    }

    @Test
    fun aStationYouBrowseIsAnExtraPageAndAFavoriteIsNotDuplicated() {
        val all = listOf(station("a"), station("b"), station("c"))
        assertEquals(listOf("b", "a"), weatherPages(all, setOf("b"), "a", loaded = true).map { it.key })
        assertEquals(listOf("b"), weatherPages(all, setOf("b"), "b", loaded = true).map { it.key })
        // A station that isn't on the server can't be browsed.
        assertEquals(listOf("b"), weatherPages(all, setOf("b"), "zzz", loaded = true).map { it.key })
    }

    @Test
    fun favoritesThatNoLongerExistFallBackToEverythingOnceLoaded() {
        val all = listOf(station("a"), station("b"))
        assertEquals(listOf("a", "b"), weatherPages(all, setOf("gone"), null, loaded = true).map { it.key })
        // Still loading: show nothing rather than flash the wrong stations, then switch.
        assertTrue(weatherPages(all, setOf("gone"), null, loaded = false).isEmpty())
    }

    @Test
    fun theWeekIsDrawnOnOneScaleOfTheForecastAlone() {
        val s = station("s")
        assertEquals(50.0 to 80.0, forecastRange(s.forecast))
        assertNull(forecastRange(emptyList()))
        // A flat week still gets a bar to draw on.
        val flat = listOf(ForecastDay(0, 60.0, 60.0, "clear", 0.0, 0.0, "", null, null))
        assertEquals(59.0 to 61.0, forecastRange(flat))
    }

    @Test
    fun windowWidthClassesFollowMaterial() {
        assertEquals(WidthClass.COMPACT, widthClassOf(360))
        assertEquals(WidthClass.COMPACT, widthClassOf(599))
        assertEquals(WidthClass.MEDIUM, widthClassOf(600))
        assertEquals(WidthClass.MEDIUM, widthClassOf(839))
        assertEquals(WidthClass.EXPANDED, widthClassOf(840))
        assertEquals(WidthClass.EXPANDED, widthClassOf(1280))
        assertEquals(1, stationListColumns(412))
        assertEquals(2, stationListColumns(800))
        assertEquals(3, stationListColumns(1280))
    }

    @Test
    fun contentCentresOnAWideScreenAndKeepsItsMarginOnAPhone() {
        assertEquals(16, sidePaddingDp(360, 680)) // a phone: the usual margin
        assertEquals(16, sidePaddingDp(680, 680))
        assertEquals(300, sidePaddingDp(1280, 680)) // a tablet: the rest is shared between the two sides
        assertEquals(24, sidePaddingDp(700, 680, minDp = 24))
    }

    @Test
    fun anArrangedOrderNeverLeavesAHoleInTheGrid() {
        val (full, wide, small) = Triple(Cell.FULL, Cell.WIDE, Cell.SMALL)
        // A phone with two columns: a small tile before a wide one stretches to fill its row.
        assertEquals(listOf(2, 2), gridSpans(listOf(small, wide), 2).toList())
        assertEquals(listOf(1, 1, 2), gridSpans(listOf(small, small, wide), 2).toList())
        // One column: everything is one wide.
        assertEquals(listOf(1, 1, 1), gridSpans(listOf(full, wide, small), 1).toList())
        // Three columns: a wide tile takes the whole row (as it always did), so a small one before it stretches.
        assertEquals(listOf(3, 3, 1), gridSpans(listOf(small, wide, small), 3).toList())
        // A tablet with four columns: three small tiles, then two wide ones.
        assertEquals(listOf(4, 1, 1, 2, 2, 2), gridSpans(listOf(full, small, small, small, wide, wide), 4).toList())
        // A heading after a short row stretches the row's last tile too.
        assertEquals(listOf(4, 4), gridSpans(listOf(small, full), 4).toList())
        assertEquals(emptyList<Int>(), gridSpans(emptyList(), 4).toList())
        // Whatever the order and the width, every finished row adds up to exactly the number of columns.
        val random = java.util.Random(7)
        for (columns in 1..9) repeat(200) {
            val cells = List(random.nextInt(30)) { Cell.entries[random.nextInt(3)] }
            val spans = gridSpans(cells, columns)
            var used = 0
            spans.forEachIndexed { i, s ->
                assertTrue("span $s of ${cells[i]} in $columns columns", s in 1..columns)
                used += s
                assertTrue("a row of $columns ran over ($cells)", used <= columns)
                if (used == columns) used = 0
                // The only partial row allowed is the last one: a heading always starts a fresh row.
                if (cells.getOrNull(i + 1) == Cell.FULL) assertEquals("a heading follows a partial row", 0, used)
            }
        }
        assertEquals(1, phoneGridColumns(328)) // a narrow phone
        assertEquals(2, phoneGridColumns(380)) // a normal one
        assertEquals(5, phoneGridColumns(868)) // a phone on its side
    }

    @Test
    fun theDevicesGridFillsEveryRowOnATablet() {
        assertNull(deviceGridColumns(412)) // a phone keeps its adaptive grid
        assertNull(deviceGridColumns(599))
        // Always an even number, because a thermostat's tile takes two columns.
        for (w in 600..2000 step 7) {
            val c = deviceGridColumns(w)!!
            assertTrue("$w dp gave $c columns", c % 2 == 0 && c in 4..8)
            // Every wide tile gets at least 300 dp even on the narrowest.
            if (w >= 700) assertTrue("$w dp: wide tile too narrow", (w - 16.0 * (c - 1)) / (c / 2) >= 300)
        }
        assertEquals(4, deviceGridColumns(800)) // a portrait tablet
        assertEquals(6, deviceGridColumns(1280)) // a landscape tablet
        assertEquals(8, deviceGridColumns(1400)) // the widest the content gets
    }

    @Test
    fun theGameDayHasASunriseADaySunsetAndANight() {
        assertEquals(DayPhase.SUNRISE, dayPhaseOf(23000))
        assertEquals(DayPhase.SUNRISE, dayPhaseOf(0))
        assertEquals(DayPhase.SUNRISE, dayPhaseOf(999))
        assertEquals(DayPhase.DAY, dayPhaseOf(1000))
        assertEquals(DayPhase.DAY, dayPhaseOf(6000)) // noon
        assertEquals(DayPhase.DAY, dayPhaseOf(11499))
        assertEquals(DayPhase.SUNSET, dayPhaseOf(12000))
        assertEquals(DayPhase.SUNSET, dayPhaseOf(13499))
        assertEquals(DayPhase.NIGHT, dayPhaseOf(13500))
        assertEquals(DayPhase.NIGHT, dayPhaseOf(18000)) // midnight
        assertEquals(DayPhase.NIGHT, dayPhaseOf(22499))
        // Times past a day, or negative, wrap round.
        assertEquals(DayPhase.DAY, dayPhaseOf(24000 + 6000))
        assertEquals(DayPhase.NIGHT, dayPhaseOf(-6000))
    }

    @Test
    fun aClearSkyFollowsTheTimeOfDayAndOtherSkiesDoNot() {
        val clear = station("s")
        assertEquals(Sky.CLEAR, skyOf(clear)) // no time known: a daytime sky, as before
        assertEquals(Sky.CLEAR, skyOf(clear.copy(phase = DayPhase.DAY)))
        assertEquals(Sky.SUNRISE, skyOf(clear.copy(phase = DayPhase.SUNRISE)))
        assertEquals(Sky.SUNSET, skyOf(clear.copy(phase = DayPhase.SUNSET)))
        assertEquals(Sky.NIGHT, skyOf(clear.copy(phase = DayPhase.NIGHT)))
        // Rain stays rain whatever the hour, and an idle station stays grey.
        assertEquals(Sky.RAIN, skyOf(station("s", sky = "rain").copy(phase = DayPhase.NIGHT)))
        assertEquals(Sky.OFFLINE, skyOf(station("s", working = false).copy(phase = DayPhase.NIGHT)))
    }

    @Test
    fun aClearSkyIsSunnyByDayAndClearOtherwise() {
        assertEquals("Sunny", skyName("clear", DayPhase.DAY))
        assertEquals("Clear", skyName("clear", DayPhase.SUNRISE))
        assertEquals("Clear", skyName("clear", DayPhase.SUNSET))
        assertEquals("Clear", skyName("clear", DayPhase.NIGHT))
        assertEquals("Clear", skyName("clear")) // an older server doesn't send the time
        assertEquals("Rain", skyName("rain", DayPhase.DAY)) // only a clear sky is renamed
        assertEquals("Cloudy", skyName("cloudy", DayPhase.NIGHT))
        assertEquals(Icons.Rounded.NightsStay, skyIcon("clear", DayPhase.NIGHT))
        assertEquals(Icons.Rounded.WbSunny, skyIcon("clear", DayPhase.DAY))
        // The sentence about today uses the same name.
        assertTrue(todaySentence(station("s").copy(phase = DayPhase.DAY), UnitFmt(false))!!.startsWith("Sunny today"))
        assertTrue(todaySentence(station("s").copy(phase = DayPhase.NIGHT), UnitFmt(false))!!.startsWith("Clear today"))
    }

    @Test
    fun spansReadLikeTheWebsite() {
        assertEquals("under a minute", spanText(0))
        assertEquals("12 min", spanText(12))
        assertEquals("2 h 5 min", spanText(125))
        assertEquals("1 d 3 h", spanText(27 * 60 + 40))
    }

    @Test
    fun aThermostatSaysHowLongItHasBeenRunningAndLogsItsRuns() {
        val zone = java.time.ZoneId.of("UTC")
        val at = { h: Int, m: Int -> java.time.LocalDateTime.of(2026, 11, 16, h, m).toInstant(java.time.ZoneOffset.UTC).toEpochMilli() }
        val now = java.time.Instant.ofEpochMilli(at(15, 0))
        val base = Device(key = "t", world = "w", x = 0, y = 0, z = 0, kind = "thermostat", type = "room", label = "", nickname = null, home = "", system = null)
        // Nothing from an older EZvac: no line at all.
        assertNull(modeLine(base))
        val running = base.copy(enabled = true, mode = "cooling", modeMinutes = 12)
        assertEquals("Cooling for 12 min", modeLine(running))
        assertNull(modeLine(running.copy(enabled = false))) // switched off: nothing is counting
        assertEquals("Heating for under a minute", modeLine(base.copy(enabled = true, mode = "heating", modeMinutes = 0)))
        // A log line says how long the run was and when it stopped, with the date when that wasn't today.
        val tz = java.time.format.DateTimeFormatter.ofLocalizedTime(java.time.format.FormatStyle.SHORT)
        fun time(ms: Long) = java.time.Instant.ofEpochMilli(ms).atZone(zone).format(tz)
        assertEquals("Heated for 3 min · ${time(at(14, 20))}", runText(Run("heating", at(14, 17), at(14, 20)), now, zone))
        assertEquals("Cooled for 1 h 5 min · ${time(at(13, 5))}", runText(Run("cooling", at(12, 0), at(13, 5)), now, zone))
        assertTrue(runText(Run("cooling", at(9, 0) - 86_400_000L, at(9, 30) - 86_400_000L), now, zone).endsWith("Nov 15 ${time(at(9, 30) - 86_400_000L)}"))
        assertTrue(clockText(at(9, 5) - 24 * 3_600_000L, now, zone).startsWith("Nov 15"))
    }

    @Test
    fun compassPointsBecomeDegrees() {
        assertEquals(0f, compassDegrees("N"))
        assertEquals(315f, compassDegrees("nw"))
        assertEquals(22.5f, compassDegrees("NNE"))
        assertNull(compassDegrees("sideways"))
        assertNull(compassDegrees(null))
    }

    @Test
    fun todayIsSummedUpInASentence() {
        val s = todaySentence(station("s"), UnitFmt(false))!!
        assertTrue(s, s.startsWith("Clear today. Fog early."))
        assertTrue(s, s.contains("wind NW at 9 mph, breezy", ignoreCase = true))
        assertFalse("no rain talk on a clear day", s.contains("rain"))
        assertNull(todaySentence(station("idle", working = false), UnitFmt(false)))
    }

    @Test
    fun theSkyFollowsTodaysForecast() {
        assertEquals(Sky.CLEAR, skyOf(station("s")))
        assertEquals(Sky.THUNDER, skyOf(station("s", sky = "thunder")))
        assertEquals(Sky.OFFLINE, skyOf(station("s", working = false)))
        assertEquals(Sky.CLOUDY, skyOf("overcast"))
    }

    @Test
    fun pullingGivesLessAndLessAndNeverPastTheLimit() {
        val limit = 50f
        assertEquals(0f, rubberBand(0f, limit))
        val small = rubberBand(10f, limit)
        val big = rubberBand(1000f, limit)
        assertTrue("it follows the finger, with resistance", small > 0f && small < 10f)
        assertTrue("it never passes the limit", big < limit)
        assertEquals("both ways alike", -small, rubberBand(-10f, limit), 0.0001f)
        assertTrue("more pull is always more stretch", rubberBand(200f, limit) > rubberBand(100f, limit))
    }

    @Test
    fun celsiusStepsMoveOneShownDegree() {
        val c = UnitFmt(true)
        // 50°F is 10°C; one step up is 11°C, stored as the nearest whole °F (52).
        assertEquals(52, c.stepF(50, 1))
        assertEquals("10°C", c.wholeF(50))
        assertTrue(abs(c.show(212.0) - 100.0) < 1e-9)
    }

    private val carState = """
        {"player":"Steve","weatherTab":false,"state":{"generatedAt":1800000000000,"units":"F","writable":true,
         "devices":[
          {"key":"car:AB-12-C","kind":"car","type":"car_climate","label":"Daily driver","vehicleName":"Audi A4","license":"AB-12-C",
           "loaded":true,"world":"world","x":10,"y":64,"z":-20,"occupied":false,"enabled":true,"running":true,"mode":"cooling",
           "climateMode":"cool","fan":"2","targetF":68,"minTargetF":62,"maxTargetF":80,"cabinF":74.5,"ambientF":88,
           "remote":true,"remoteSecondsLeft":121,"remoteStartMinutes":10,"home":"","nickname":"Our car"},
          {"key":"car:ZZ-99-Z","kind":"car","type":"car_climate","label":"Boat","vehicleName":"Boat","license":"ZZ-99-Z",
           "loaded":false,"world":"","x":0,"y":0,"z":0,"occupied":false,"enabled":false,"running":false,"mode":"idle",
           "climateMode":"auto","fan":"auto","targetF":72,"remote":false,"home":""}
         ]}}
    """

    @Test
    fun aCarsClimateControlIsReadLikeAThermostat() {
        val (car, parked) = com.ezstats.android.data.parseState(carState).devices
        assertTrue(car.isCar)
        assertTrue(car.opensDetail)
        assertFalse(car.isThermostat)
        assertEquals(74.5, car.roomF!!, 0.0) // the cabin is its room
        assertEquals("2", car.fanMode)
        assertTrue(car.isCooling)
        assertFalse(car.isHeating)
        car.car!!.let {
            assertEquals("AB-12-C", it.license)
            assertEquals("Audi A4", it.vehicleName)
            assertEquals("cool", it.climateMode)
            assertEquals(88.0, it.ambientF!!, 0.0)
            assertTrue(it.remote)
            assertEquals(121, it.remoteSecondsLeft)
            assertEquals(10, it.remoteStartMinutes)
            assertTrue(it.loaded)
        }
        // A car that isn't in a loaded chunk has no cabin reading and no place.
        assertNull(parked.roomF)
        assertFalse(parked.car!!.loaded)
        assertNull(parked.car!!.remoteSecondsLeft)
        assertNull(parked.car!!.ambientF)
        assertFalse(parked.isCooling)
    }

    @Test
    fun aCarSaysWhatItIsDoingAndWhereItIs() {
        val (car, parked) = com.ezstats.android.data.parseState(carState).devices
        assertEquals("Cooling", deviceStatus(car))
        assertEquals(Tone.COOL, deviceTone(car))
        assertEquals("Off", deviceStatus(parked))
        assertEquals(Tone.NEUTRAL, deviceTone(parked))
        // On but not running (the cabin is where it should be) is "On", not "Idle".
        val waiting = car.copy(running = false, mode = "idle")
        assertEquals("On", deviceStatus(waiting))
        // Its own name, with the plate, then where it is; or that it is not loaded.
        assertEquals("Audi A4 (AB-12-C) · world 10, 64, -20", deviceWhere(car.copy(nickname = null)))
        assertEquals("Daily driver · Audi A4 (AB-12-C) · world 10, 64, -20", deviceWhere(car)) // nicknamed: its own name first
        assertEquals("ZZ-99-Z · not loaded", deviceWhere(parked)) // the vehicle's name is the label already: just the plate
        assertEquals("Vehicle climate", typeName(car))
        assertEquals("1 min left", remoteLeftText(1))
        assertEquals("3 min left", remoteLeftText(121)) // a started minute counts
        assertEquals("2 min left", remoteLeftText(120))
    }

    @Test
    fun aCarsTargetRangeIsItsOwnWhenItMakesSense() {
        val (car, parked) = com.ezstats.android.data.parseState(carState).devices
        assertEquals(62.0 to 80.0, targetRange(car))
        assertEquals(60.0 to 85.0, targetRange(parked)) // none sent: the usual one
        val odd = car.copy(car = car.car!!.copy(minTargetF = 70.0, maxTargetF = 70.0))
        assertEquals(60.0 to 85.0, targetRange(odd))
    }

    private val ovenState = """
        {"player":"Steve","weatherTab":false,"state":{"generatedAt":1800000000000,"units":"F","writable":true,
         "devices":[
          {"key":"o1","kind":"unit","type":"oven","label":"","world":"world","x":1,"y":64,"z":2,"home":"","powered":true,
           "state":"idle","setpoint":425,"tank":0,"insideF":421.5,"oven":{"baking":true,"progress":0.625,"doorOpen":false}},
          {"key":"o2","kind":"unit","type":"convection_oven","label":"","world":"world","x":1,"y":64,"z":4,"home":"","powered":false,
           "state":"off","setpoint":350,"tank":0,"insideF":70,"oven":{"baking":false,"doorOpen":false}}
         ]}}
    """

    @Test
    fun anOvenIsReadAndOpensFullScreen() {
        val (oven, convection) = com.ezstats.android.data.parseState(ovenState).devices
        assertTrue(oven.isOven && convection.isOven)
        assertTrue(oven.opensDetail && convection.opensDetail)
        assertFalse(oven.isFridge)
        assertEquals("Oven", typeName(oven))
        assertEquals("Convection oven", typeName(convection))
        assertEquals(425, oven.setpoint)
        assertEquals(421.5, oven.insideF!!, 0.0)
        assertEquals(0.625, oven.oven!!.progress, 0.0)
        assertEquals("no progress sent is none", 0.0, convection.oven!!.progress, 0.0)
    }

    @Test
    fun anOvenSaysWhatItsSignInGameSays() {
        val f = UnitFmt(false)
        val (oven, off) = com.ezstats.android.data.parseState(ovenState).devices
        fun check(d: Device, status: String, tone: Tone, line: String) {
            assertEquals(status, deviceStatus(d))
            assertEquals(tone, deviceTone(d))
            assertEquals(line, ovenLine(d, f))
        }
        check(oven, "Baking", Tone.HEAT, "Baking · 62%") // though its element is off just now
        check(off, "Off", Tone.NEUTRAL, "Off")
        check(oven.copy(oven = oven.oven!!.copy(doorOpen = true)), "Door open", Tone.WARN, "Door open")
        // Preheating is more than 25 °F below the target with the element on; half-baked food keeps its progress.
        val cool = oven.copy(state = "running", insideF = 399.0, oven = oven.oven!!.copy(baking = false))
        check(cool, "Preheating", Tone.HEAT, "Preheating to 425°F")
        assertEquals("Baking paused", ovenFood(cool))
        assertEquals("Ready", deviceStatus(cool.copy(insideF = 400.0)))
        val empty = oven.copy(oven = oven.oven!!.copy(baking = false, progress = 0.0))
        check(empty, "Ready", Tone.GOOD, "Ready · 425°F")
        assertNull(ovenFood(empty))
    }

    @Test
    fun anOvensTargetMovesInItsOwnStepsWithinItsRange() {
        val f = UnitFmt(false)
        assertEquals(450, ovenStepF(425, 1, f))
        assertEquals(400, ovenStepF(425, -1, f))
        assertEquals(450, ovenStepF(430, 1, f)) // to the next step, not 25 on
        assertEquals(425, ovenStepF(430, -1, f))
        assertEquals(500, ovenStepF(500, 1, f))
        assertEquals(200, ovenStepF(200, -1, f))
        val c = UnitFmt(true)
        assertEquals("190°C", c.wholeF(ovenStepF(356, 1, c))) // 180 °C
        assertEquals("170°C", c.wholeF(ovenStepF(356, -1, c)))
        assertEquals(500, ovenStepF(500, 1, c))
        assertEquals(200, ovenStepF(212, -1, c))
        // Every 10 °C step up from the bottom moves, and lands on a round number, until the top.
        var t = 200
        while (t < 500) { val n = ovenStepF(t, 1, c); assertTrue(n > t); assertEquals(0, c.show(n.toDouble()).let { Math.round(it) % 10 }.toInt()); t = n }
    }

    @Test
    fun aPurifierShowsItsAqiWithNobodyNear() {
        fun purifier(extra: String) = com.ezstats.android.data.parseState(
            """{"player":"Steve","state":{"generatedAt":1800000000000,"units":"F","writable":true,"devices":[
              {"key":"p1","kind":"unit","type":"air_purifier","label":"","world":"world","x":1,"y":64,"z":2,"home":"",
               "powered":true,"state":"running","fanMode":"auto"$extra}]}}""",
        ).devices.single()
        // EZVac-NEXT 1.1.1+ sends the reading for an unloaded chunk too.
        val away = purifier(""","loaded":false,"air":{"aqi":38,"band":"good"}""")
        assertFalse(away.loaded)
        assertEquals(38, away.air!!.aqi)
        assertEquals("Good · fan auto", purifierLine(away))
        assertNull(purifierNoReading(away))
        // Older ones don't: say why there is none.
        val old = purifier(""","loaded":false""")
        assertEquals("No reading · fan auto", purifierLine(old))
        assertTrue(purifierNoReading(old)!!.contains("EZVac-NEXT 1.1.1"))
        // Loaded but not measured yet, or a server that doesn't say whether it is loaded: no reason to give.
        assertNull(purifierNoReading(purifier(""","loaded":true""")))
        assertNull(purifierNoReading(purifier("")))
    }

    @Test
    fun onlyDevicesWithMoreToShowOpenFullScreen() {
        fun dev(kind: String, type: String) = Device(key = type, world = "w", x = 0, y = 0, z = 0, kind = kind, type = type, label = "", nickname = null, home = "", system = null)
        assertTrue(dev("thermostat", "room").opensDetail)
        assertTrue(dev("unit", "refrigerator").opensDetail)
        assertTrue(dev("unit", "air_purifier").opensDetail)
        assertTrue(dev("unit", "dehumidifier").opensDetail)
        assertFalse(dev("equipment", "furnace").opensDetail)
        assertFalse(dev("instrument", "thermometer").opensDetail)
    }
}
