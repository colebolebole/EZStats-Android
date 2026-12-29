package com.ezstats.android.ui.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ezstats.android.EzViewModel
import com.ezstats.android.data.Device
import com.ezstats.android.data.StateData
import com.ezstats.android.ui.common.Fact
import com.ezstats.android.ui.common.LocalUnits
import com.ezstats.android.ui.common.LocalWritable
import com.ezstats.android.ui.common.Meter
import com.ezstats.android.ui.common.RollingText
import com.ezstats.android.ui.common.StatusPill
import com.ezstats.android.ui.common.Stepper
import com.ezstats.android.ui.common.deviceName
import com.ezstats.android.ui.common.deviceWhere
import com.ezstats.android.ui.common.ovenFood
import com.ezstats.android.ui.common.ovenStepF
import com.ezstats.android.ui.dashboard.DeviceMenuButton
import com.ezstats.android.ui.dashboard.deviceStatus
import com.ezstats.android.ui.dashboard.deviceTone
import com.ezstats.android.ui.theme.HeatColor
import com.ezstats.android.ui.theme.HeroNumber
import com.ezstats.android.ui.theme.Motion
import com.ezstats.android.ui.theme.SunColor
import kotlin.math.roundToInt

/** An oven or convection oven (EZVac-NEXT) filling the screen: its inside, target, food, door and power. */
@Composable
fun OvenScreen(vm: EzViewModel, d: Device, state: StateData, snackbar: SnackbarHostState, onClose: () -> Unit) {
    val units = LocalUnits.current
    val writable = LocalWritable.current
    val doorOpen = d.oven?.doorOpen == true
    val food = ovenFood(d)
    val tint = when {
        !d.powered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        doorOpen -> SunColor.copy(alpha = 0.26f)
        else -> HeatColor.copy(alpha = 0.26f)
    }

    DetailScaffold(
        tint = tint,
        title = deviceName(d),
        subtitle = deviceWhere(d),
        snackbar = snackbar,
        onClose = onClose,
        actions = { DeviceMenuButton(vm, d, state.homes) },
    ) {
        StatusPill(deviceStatus(d), deviceTone(d))

        AnimatedVisibility(
            visible = doorOpen,
            enter = fadeIn() + expandVertically(Motion.size),
            exit = fadeOut() + shrinkVertically(Motion.size),
        ) {
            AssistChip(
                onClick = {},
                label = { Text("The door is open") },
                leadingIcon = { Icon(Icons.Rounded.Warning, null, Modifier.size(AssistChipDefaults.IconSize)) },
            )
        }

        DetailCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Inside", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Row(verticalAlignment = Alignment.Top) {
                    RollingText(d.insideF?.let { units.show(it).roundToInt().toString() } ?: "–", style = HeroNumber)
                    Text("°${units.symbol}", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 14.dp))
                }
                Text("inside now", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (d.setpoint != null) {
                if (writable) {
                    Stepper(
                        name = "target",
                        serverValue = d.setpoint,
                        format = { units.wholeF(it) },
                        step = { v, dir -> ovenStepF(v, dir, units) },
                        onSend = { v -> vm.control(d.key, "setpoint", v) { it.copy(setpoint = v) } },
                        big = true,
                    )
                } else {
                    Fact("Target", units.wholeF(d.setpoint))
                }
            }
        }

        if (food != null) DetailCard("Food") { Meter(food, d.oven?.progress ?: 0.0) }

        if (writable) PowerButton(d.powered, deviceName(d)) { on -> vm.control(d.key, "powered", on) { it.copy(powered = on) } }
    }
}
