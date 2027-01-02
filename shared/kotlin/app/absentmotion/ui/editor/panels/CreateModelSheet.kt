package app.absentmotion.ui.editor.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.absentmotion.R
import app.absentmotion.editor.EditorState
import app.absentmotion.media.*
import app.absentmotion.ui.theme.Am
import app.absentmotion.ui.editor.*
import kotlinx.coroutines.launch

@Composable
internal fun CreateModelSheet(state: EditorState, onClose: () -> Unit) {
    var shape by remember { mutableStateOf("Cube") }
    var size by remember { mutableStateOf(1f) }
    var segments by remember { mutableStateOf(16) }
    var height by remember { mutableStateOf(1f) }
    var radius by remember { mutableStateOf(0.5f) }
    var subdivisions by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val primitives = listOf("Cube", "Sphere", "Cylinder", "Plane", "Torus")
    Column(Modifier.fillMaxSize().background(Am.Panel).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Buat Model 3D", color = Am.OnDark, fontSize = 17.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            primitives.forEach { s ->
                Box(Modifier.weight(1f).height(36.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(6.dp)).background(if (shape == s) Am.Accent else Am.Button).clickable { shape = s }, Alignment.Center) {
                    Text(s, color = if (shape == s) Am.OnAccent else Am.OnDark, fontSize = 11.sp, maxLines = 1)
                }
            }
        }
        when (shape) {
            "Cube" -> {
                Text(stringResource(R.string.shape_param_size), color = Am.OnDarkDim, fontSize = 12.sp)
                SliderRow(size, 0.1f..5f) { size = it }
                Text("Subdivisi", color = Am.OnDarkDim, fontSize = 12.sp)
                SliderRow(subdivisions.toFloat(), 0f..3f) { subdivisions = it.toInt() }
            }
            "Sphere" -> {
                Text("Radius", color = Am.OnDarkDim, fontSize = 12.sp)
                SliderRow(radius, 0.1f..2f) { radius = it }
                Text(stringResource(R.string.shape_param_segments), color = Am.OnDarkDim, fontSize = 12.sp)
                SliderRow(segments.toFloat(), 4f..64f) { segments = it.toInt() }
            }
            "Cylinder" -> {
                Text("Radius", color = Am.OnDarkDim, fontSize = 12.sp)
                SliderRow(radius, 0.1f..2f) { radius = it }
                Text(stringResource(R.string.create_model_height), color = Am.OnDarkDim, fontSize = 12.sp)
                SliderRow(height, 0.1f..5f) { height = it }
            }
            "Plane" -> {
                Text("Subdivisi", color = Am.OnDarkDim, fontSize = 12.sp)
                SliderRow(subdivisions.toFloat(), 0f..4f) { subdivisions = it.toInt() }
            }
            "Torus" -> {
                Text(stringResource(R.string.create_model_major_radius), color = Am.OnDarkDim, fontSize = 12.sp)
                SliderRow(radius, 0.2f..2f) { radius = it }
                Text(stringResource(R.string.create_model_minor_radius), color = Am.OnDarkDim, fontSize = 12.sp)
                SliderRow(0.15f, 0.05f..0.5f) { }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f).height(40.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).background(Am.Button).clickable { onClose() }, Alignment.Center) {
                Text(stringResource(R.string.cancel), color = Am.OnDark, fontSize = 13.sp)
            }
            Box(Modifier.weight(1f).height(40.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).background(Am.Accent).clickable {
                scope.launch {
                    val mesh = when (shape) {
                        "Cube" -> cubeMesh(size, subdivisions)
                        "Sphere" -> sphereMesh(radius, segments, segments / 2)
                        "Cylinder" -> cylinderMesh(radius, height, segments)
                        "Plane" -> planeMesh(1f, 1f, subdivisions)
                        "Torus" -> torusMesh(radius, minorRadius, 16, 8)
                        else -> cubeMesh(size, subdivisions)
                    }
                    val uri = state.addGeneratedModel(mesh, shape.lowercase())
                    state.addModel(uri, "$shape.glb")
                    onClose()
                }
            }, Alignment.Center) {
                Text(stringResource(R.string.community_add), color = Am.OnAccent, fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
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
