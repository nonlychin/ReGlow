package app.absentmotion.ui.editor.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.absentmotion.R
import app.absentmotion.editor.EditorState
import app.absentmotion.model.Layer
import app.absentmotion.ui.theme.Am

@Composable
internal fun PhysicsPanel(state: EditorState, layer: Layer, modifier: Modifier = Modifier) {
    var enabled by remember(layer.id) { mutableStateOf(layer.propText("model.physics")?.trim()?.toFloatOrNull() ?: 0f > 0.5f) }
    var gravity by remember(layer.id) { mutableStateOf(layer.propText("model.physics.gravity")?.trim()?.toFloatOrNull() ?: -9.8f) }
    var windX by remember(layer.id) { mutableStateOf(layer.propText("model.physics.windX")?.trim()?.toFloatOrNull() ?: 0f) }
    var windY by remember(layer.id) { mutableStateOf(layer.propText("model.physics.windY")?.trim()?.toFloatOrNull() ?: 0f) }
    var windZ by remember(layer.id) { mutableStateOf(layer.propText("model.physics.windZ")?.trim()?.toFloatOrNull() ?: 0f) }
    Column(modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Physics", color = Am.OnDark, fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Enabled", color = Am.OnDarkDim, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Box(Modifier.size(40.dp, 24.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(if (enabled) Am.Accent else Am.Button).clickable {
                enabled = !enabled
                state.editSelected { it.withProp("model.physics", "float", if (enabled) "1" else "0") }
            }, Alignment.Center) {
                Text(if (enabled) "On" else "Off", color = if (enabled) Am.OnAccent else Am.OnDark, fontSize = 10.sp)
            }
        }
        if (enabled) {
            Text("Gravity", color = Am.OnDarkDim, fontSize = 12.sp)
            SliderRow(gravity, -50f..0f) { gravity = it; state.editSelected { it.withProp("model.physics.gravity", "float", it.toString()) } }
            Text("Wind X", color = Am.OnDarkDim, fontSize = 12.sp)
            SliderRow(windX, -20f..20f) { windX = it; state.editSelected { it.withProp("model.physics.windX", "float", it.toString()) } }
            Text("Wind Y", color = Am.OnDarkDim, fontSize = 12.sp)
            SliderRow(windY, -20f..20f) { windY = it; state.editSelected { it.withProp("model.physics.windY", "float", it.toString()) } }
            Text("Wind Z", color = Am.OnDarkDim, fontSize = 12.sp)
            SliderRow(windZ, -20f..20f) { windZ = it; state.editSelected { it.withProp("model.physics.windZ", "float", it.toString()) } }
        }
    }
}

@Composable
private fun SliderRow(value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.Slider(value = value, onValueChange = onChange, valueRange = range, modifier = Modifier.weight(1f))
        Text(value.toString().take(5), color = Am.OnDarkDim, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp))
    }
}
